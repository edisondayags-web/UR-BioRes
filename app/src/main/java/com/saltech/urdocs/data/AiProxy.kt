package com.saltech.urdocs.data

import org.json.JSONObject

object AiProxy {
    private const val ENDPOINT = "https://urai-proxy.edisondayags.workers.dev"

    // Blocking. Run on Dispatchers.IO. Returns Pair(httpCode, geminiResponseText).
    fun gemini(model: String, body: JSONObject, search: Boolean = false): Pair<Int, String> {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            ?: return Pair(401, "Login required.")
        val token: String? = try {
            com.google.android.gms.tasks.Tasks.await(
                user.getIdToken(false), 30, java.util.concurrent.TimeUnit.SECONDS
            ).token
        } catch (e: Exception) { null }
        if (token.isNullOrEmpty()) return Pair(401, "Login required.")
        val req = JSONObject().put("model", model).put("body", body).put("search", search)
        val conn = java.net.URL(ENDPOINT).openConnection() as java.net.HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20000
            conn.readTimeout = 60000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.outputStream.use { it.write(req.toString().toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val txt = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (txt.isEmpty()) return Pair(code, "")
            val m = JSONObject(txt)
            if (!m.has("code")) Pair(code, txt) else Pair(m.getInt("code"), m.getString("text"))
        } catch (e: Exception) {
            Pair(0, e.message ?: "network error")
        } finally {
            conn.disconnect()
        }
    }
}
