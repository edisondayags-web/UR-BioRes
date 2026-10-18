package com.saltech.urdocs.ui.screens

import com.saltech.urdocs.BuildConfig
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Multi-provider web search: fallback chain + 6h cache. Blocking, run on Dispatchers.IO. */
object SearchRepo {
    data class Hit(val title: String, val url: String, val snippet: String)

    private const val TAG = "SearchRepo"
    private const val CACHE_MS = 6L * 60L * 60L * 1000L
    private val cache = HashMap<String, Pair<Long, List<Hit>>>()

    fun search(query: String, preferSerper: Boolean = false): List<Hit> {
        val q = query.trim().take(200)
        if (q.isBlank()) return emptyList()
        val key = q.lowercase()
        synchronized(cache) {
            val c = cache[key]
            if (c != null && System.currentTimeMillis() - c.first < CACHE_MS) return c.second
        }
        val tav = "tavily" to { s: String -> tavily(s) }
        val ser = "serper" to { s: String -> serper(s) }
        val providers = if (preferSerper) listOf(ser, tav) else listOf(tav, ser)
        for ((name, run) in providers) {
            try {
                val r = run(q)
                if (r.isNotEmpty()) {
                    synchronized(cache) {
                        if (cache.size > 50) cache.clear()
                        cache[key] = Pair(System.currentTimeMillis(), r)
                    }
                    return r
                }
            } catch (e: Exception) {
                Log.e(TAG, "$name failed: ${e.message}")
            }
        }
        return emptyList()
    }

    private fun tavily(q: String): List<Hit> {
        val key = BuildConfig.TAVILY_API_KEY
        if (key.isBlank()) return emptyList()
        val body = JSONObject().put("query", q).put("max_results", 5).put("search_depth", "basic")
        val txt = post("https://api.tavily.com/search", body, mapOf("Authorization" to "Bearer $key"))
        val arr = JSONObject(txt).optJSONArray("results") ?: return emptyList()
        val out = mutableListOf<Hit>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val url = o.optString("url")
            if (url.isNotBlank()) out.add(Hit(o.optString("title"), url, o.optString("content")))
        }
        return out
    }

    private fun serper(q: String): List<Hit> {
        val key = BuildConfig.SERPER_API_KEY
        if (key.isBlank()) return emptyList()
        val body = JSONObject().put("q", q).put("gl", "ph").put("hl", "en").put("num", 5)
        val txt = post("https://google.serper.dev/search", body, mapOf("X-API-KEY" to key))
        val arr = JSONObject(txt).optJSONArray("organic") ?: return emptyList()
        val out = mutableListOf<Hit>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val url = o.optString("link")
            if (url.isNotBlank()) out.add(Hit(o.optString("title"), url, o.optString("snippet")))
        }
        return out
    }

    private fun post(url: String, body: JSONObject, headers: Map<String, String>): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 10000
            conn.readTimeout = 15000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = try { conn.errorStream?.bufferedReader()?.readText()?.take(300) } catch (e: Exception) { null }
                throw RuntimeException("HTTP $code $err")
            }
            return conn.inputStream.bufferedReader().readText()
        } finally {
            conn.disconnect()
        }
    }
}
