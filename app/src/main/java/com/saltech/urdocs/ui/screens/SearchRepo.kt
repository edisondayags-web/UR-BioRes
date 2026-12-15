package com.saltech.urdocs.ui.screens

import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

/** Web search via the urai-proxy Worker (keys live on the server). 6h cache. Blocking, run on Dispatchers.IO. */
object SearchRepo {
    data class Hit(val title: String, val url: String, val snippet: String)

    private const val TAG = "SearchRepo"
    private const val CACHE_MS = 6L * 60L * 60L * 1000L
    private const val ENDPOINT = "https://urai-proxy.edisondayags.workers.dev/search"
    private val cache = HashMap<String, Pair<Long, List<Hit>>>()

    fun search(query: String, preferSerper: Boolean = false): List<Hit> {
        val q = query.trim().take(200)
        if (q.isBlank()) return emptyList()
        val key = q.lowercase()
        synchronized(cache) {
            val c = cache[key]
            if (c != null && System.currentTimeMillis() - c.first < CACHE_MS) return c.second
        }
        val r = try {
            remote(q, preferSerper)
        } catch (e: Exception) {
            Log.e(TAG, "search failed: ${e.message}")
            emptyList()
        }
        if (r.isNotEmpty()) {
            synchronized(cache) {
                if (cache.size > 50) cache.clear()
                cache[key] = Pair(System.currentTimeMillis(), r)
            }
        }
        return r
    }

    private fun remote(q: String, preferSerper: Boolean): List<Hit> {
        val user = FirebaseAuth.getInstance().currentUser ?: return emptyList()
        val token = Tasks.await(user.getIdToken(false), 10, TimeUnit.SECONDS).token ?: return emptyList()
        val body = JSONObject().put("q", q).put("prefer", if (preferSerper) "serper" else "tavily")
        val conn = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 10000
            conn.readTimeout = 20000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = conn.responseCode
            if (code !in 200..299) throw RuntimeException("HTTP $code")
            val txt = conn.inputStream.bufferedReader().readText()
            val arr = JSONObject(txt).optJSONArray("hits") ?: return emptyList()
            val out = mutableListOf<Hit>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val url = o.optString("url")
                if (url.isNotBlank()) out.add(Hit(o.optString("title"), url, o.optString("snippet")))
            }
            return out
        } finally {
            conn.disconnect()
        }
    }
}
