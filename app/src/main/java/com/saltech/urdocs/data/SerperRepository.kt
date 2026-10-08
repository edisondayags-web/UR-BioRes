package com.saltech.urdocs.data

import com.saltech.urdocs.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class JobResult(val title: String, val link: String, val snippet: String)

object SerperRepository {
    private val cache = mutableMapOf<String, Pair<Long, List<JobResult>>>()
    private const val CACHE_MS = 6 * 60 * 60 * 1000L

    suspend fun searchJobs(place: String): List<JobResult> = withContext(Dispatchers.IO) {
        val key = place.trim().lowercase()
        val hit = cache[key]
        if (hit != null && System.currentTimeMillis() - hit.first < CACHE_MS) {
            return@withContext hit.second
        }
        val body = JSONObject().put("q", "hiring $place").put("gl", "ph").put("num", 10).toString()
        val conn = URL("https://google.serper.dev/search").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("X-API-KEY", BuildConfig.SERPER_KEY)
            conn.setRequestProperty("Content-Type", "application/json")
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.doOutput = true
            conn.outputStream.use { it.write(body.toByteArray()) }
            if (conn.responseCode != 200) return@withContext emptyList()
            val text = conn.inputStream.bufferedReader().readText()
            val arr = JSONObject(text).optJSONArray("organic") ?: return@withContext emptyList()
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                JobResult(o.optString("title"), o.optString("link"), o.optString("snippet"))
            }
            cache[key] = System.currentTimeMillis() to list
            list
        } catch (e: Exception) {
            emptyList()
        } finally {
            conn.disconnect()
        }
    }
}
