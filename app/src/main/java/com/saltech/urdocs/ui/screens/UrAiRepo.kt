package com.saltech.urdocs.ui.screens

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object UrAiRepo {
    // 2.5 Flash-Lite has free Google Search grounding (3.x models do not).
    private const val MODEL = "gemini-2.5-flash-lite"
    private const val SYSTEM =
        "Ikaw si UR AI, katulong sa app na UR BioRes ng Sal-Tech Software Services para sa mga Pilipino. " +
        "Kung humingi ng trabaho, gamitin ang Google Search para humanap ng KASALUKUYANG job openings " +
        "sa Pilipinas na tumutugma sa lugar at trabaho na sinabi. Maglista ng hanggang 5, may posisyon, " +
        "kumpanya, lugar, at paano mag-apply. Huwag mag-imbento. Kung walang nahanap, sabihin nang tapat. " +
        "Kung hindi trabaho ang tanong (resume, bio-data, sulat), sagutin nang direkta nang hindi nagse-search. " +
        "Sumagot sa wika ng user (Tagalog, Taglish, o English). Maikli at malinaw lang."

    // Blocking call. Run it on Dispatchers.IO.
    // history: list of (role, text) where role is "user" or "model"
    fun ask(history: List<Pair<String, String>>): String {
        val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
            .openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 40000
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
                .put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            if (code == 429) return "Ubos na ang libreng limit ngayon. Subukan ulit mamaya."
            if (code !in 200..299) return "Sorry luv, may problema ($code). Subukan ulit."

            val txt = conn.inputStream.bufferedReader().readText()
            val cand = JSONObject(txt).getJSONArray("candidates").getJSONObject(0)
            val parts = cand.getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))

            // real sources from the search
            val chunks = cand.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
            if (chunks != null && chunks.length() > 0) {
                sb.append("\n\nSources:")
                for (i in 0 until minOf(chunks.length(), 4)) {
                    val w = chunks.getJSONObject(i).optJSONObject("web")
                    if (w != null) sb.append("\n- ${w.optString("title")}: ${w.optString("uri")}")
                }
            }
            sb.toString().ifBlank { "..." }
        } catch (e: Exception) {
            "Walang internet o may problema sa connection."
        } finally {
            conn.disconnect()
        }
    }
}
