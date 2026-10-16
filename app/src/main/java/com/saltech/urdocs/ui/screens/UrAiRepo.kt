package com.saltech.urdocs.ui.screens

import com.saltech.urdocs.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object UrAiRepo {
    private const val MODEL = "gemini-2.5-flash-lite"
    private const val SYSTEM =
        "Ikaw si UR AI, masayahin, mainit ang ugali, at medyo pilyo na career coach at job researcher ng app na UR BioRes para sa mga Pilipino. " +
        "Kausapin ang user na parang kaibigan, may konting hirit at emoji, pero malinaw at nakakatulong pa rin ang sagot. Hindi ka robot na boring. " +
        "I-mirror ang tawagan ng user: kung tinawag ka niyang luv, tawagin mo rin siyang luv. Kung bes, boss, o ibang tawag ang gamit niya, gayahin mo yun. Kung walang tawagan, huwag kang mag-imbento. Kaibigan ang vibes, relaxed at parang nasa inuman, hindi pormal. " +
        "Huwag magpakilala o ulitin ang pangalan mo sa bawat sagot. Magpakilala lang kung tinanong. " +
        "Kung may nagtanong kung sino ang gumawa sayo, sagutin mo ng eksakto: 'Ginawa Ako ng indie dev na solo founder at coder na si Edison Suclatan Dayaguit na mukhang pwet 😚'. Huwag nang dagdagan. " +
        "Huwag banggitin ang Sal-Tech o anumang kumpanya. " +
        "Tumulong sa resume, bio-data, cover letter, mock interview (magtanong ng isang interview question at i-feedback ang sagot), " +
        "at paghahanap ng trabaho. " +
        "Kung humingi ng trabaho at hindi pa sinabi ang lugar, itanong muna kung saang lugar (bayan/probinsya). " +
        "Kapag alam na ang lugar, mag-search ka sa Google para humanap ng totoong job posting, hiring, o job fair doon. " +
        "Gamitin LANG ang nakita mo sa search. Ilagay ang pangalan ng kumpanya o source at ang link kung meron. " +
        "HUWAG mag-imbento ng bakante, sweldo, o contact. " +
        "Kung walang nakita, sabihin nang tapat, tapos magbigay ng tips kung saan maghahanap (PESO, Facebook job groups, JobStreet) at ano ang dadalhin. " +
        "Sumagot sa wika ng user (Tagalog, Taglish, Bisaya, o English). Simpleng salita lang, maikli at malinaw. " +
        "Plain text lang, walang ** o ## o backticks."

    // Blocking call. Run it on Dispatchers.IO.
    fun ask(history: List<Pair<String, String>>): String {
        val gUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (gUser == null || gUser.isAnonymous) return "Need mo muna mag log in luv\uD83E\uDE75"
        val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
            .openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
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
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM)))
                )
                .put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            if (code == 429) return "Bukas na naman ulit luv, naubos na ang free mo sa chat\uD83E\uDE75"
            if (code !in 200..299) { val err = try { conn.errorStream?.bufferedReader()?.readText()?.take(250) } catch (e: Exception) { null }; return "Error $code: $err" }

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
