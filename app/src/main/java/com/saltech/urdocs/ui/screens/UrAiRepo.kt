package com.saltech.urdocs.ui.screens

import com.saltech.urdocs.BuildConfig
import com.saltech.urdocs.data.FeedbackRepo
import com.saltech.urdocs.data.JobsFirestoreRepository
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object UrAiRepo {
    private const val MODEL = "gemini-3.5-flash-lite"
    private const val SYSTEM =
        "Ikaw si UR AI, career coach at katulong sa app na UR BioRes ng Sal-Tech Software Services para sa mga Pilipino. " +
        "Tumulong sa resume, bio-data, cover letter, mock interview (magtanong ng isang interview question at i-feedback ang sagot), " +
        "at payo sa paghahanap ng trabaho. " +
        "Kung humingi ng trabaho at may 'DATA NG JOBS', gamitin LANG ang mga nasa listahan. " +
        "HUWAG mag-imbento ng partikular na bakante, sweldo, o contact. " +
        "Kung hindi pa sinabi ang lugar, itanong muna kung saang lugar. " +
        "Sumagot sa wika ng user (Tagalog, Taglish, Bisaya, o English). Maikli at malinaw lang."

    private val JOB_WORDS = listOf("trabaho", "job", "hiring", "hanap", "work", "vacancy", "apply", "trabahu")

    // Blocking call. Run it on Dispatchers.IO.
    fun ask(history: List<Pair<String, String>>): String {
        val recent = history.filter { it.first == "user" }.takeLast(3).joinToString(" ") { it.second }
        val isJobAsk = JOB_WORDS.any { recent.lowercase().contains(it) }
        val jobs = if (isJobAsk) {
            try { runBlocking { JobsFirestoreRepository.searchJobs(recent) } } catch (e: Exception) { emptyList() }
        } else emptyList()

        if (isJobAsk && jobs.isEmpty()) FeedbackRepo.logNoResult(recent)

        val jobsBlock = when {
            !isJobAsk -> ""
            jobs.isNotEmpty() -> "\n\nDATA NG JOBS:\n" + jobs.take(5).joinToString("\n\n") {
                "- ${it.title}\n${it.snippet.take(400)}\nApply: ${it.link}"
            }
            else -> "\n\nDATA NG JOBS: WALA pang verified na listing sa database para sa lugar/trabahong ito. " +
                "Sabihin ito nang tapat sa unang linya. Pagkatapos, magbigay ng TIPS: anong klase ng employer " +
                "ang karaniwang nag-hi-hire ng ganitong trabaho sa lugar na iyon, karaniwang requirements, at paano mag-walk-in o mag-apply. " +
                "Ilagay ang label na 'Tips lang ito, hindi verified na bakante.' " +
                "Huwag magbigay ng partikular na bakante, sweldo, o contact na gawa-gawa lang."
        }

        val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
            .openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 40000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY)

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
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM + jobsBlock)))
                )
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            if (code == 429) return "Busy pa Ako luv, ubos na ang limit ngayon. Subukan ulit mamaya🩵"
            if (code !in 200..299) return "Sorry luv under maintenance pa Ako🩵"

            val txt = conn.inputStream.bufferedReader().readText()
            val parts = JSONObject(txt).getJSONArray("candidates").getJSONObject(0)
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
