package com.saltech.urdocs.ui.screens

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object UrAiRepo {
    private const val MODEL = "gemini-3.5-flash-lite"
    private const val SYSTEM =
        "Ikaw si UR AI, katulong sa app na UR BioRes ng Sal-Tech Software Services. " +
        "Tumulong sa resume, bio-data, at sulat para sa mga Pilipino. " +
        "Kung humingi ng trabaho, sabihin na i-type ang probinsya (hal. Bukidnon o Cebu) " +
        "para maghanap ng job posts, at huwag mag-imbento ng job posts. " +
        "Sumagot sa wika ng user (Tagalog, Taglish, o English). Maikli at malinaw lang."

    // Blocking call. Run it on Dispatchers.IO.
    // history: list of (role, text) where role is "user" or "model"
    fun ask(history: List<Pair<String, String>>): String {
        val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
            .openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("x-goog-api-key", UrAiKey.KEY)

            val contents = JSONArray()
            history.takeLast(10).forEach { (role, text) ->
                contents.put(
                    JSONObject()
                        .put("role", role)
                        .put("parts", JSONArray().put(JSONObject().put("text", text)))
                )
            }
            val body = JSONObject()
                .put("contents", contents)
                .put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM)))
                )
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            if (code == 429) return "Ubos na ang libreng limit ngayon. Subukan ulit mamaya."
            if (code !in 200..299) return "Sorry luv, may problema ($code). Subukan ulit."

            val txt = conn.inputStream.bufferedReader().readText()
            val parts = JSONObject(txt)
                .getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            sb.toString().ifBlank { "..." }
        } catch (e: Exception) {
            "Walang internet o may problema sa connection."
        } finally {
            conn.disconnect()
        }
    }
}
