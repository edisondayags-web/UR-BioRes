package com.saltech.urdocs.ui.screens

import com.saltech.urdocs.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ResumeFillStore {
    @Volatile var pendingData: String? = null
    @Volatile var readyStyle: String? = null
    @Volatile private var modeUntil: Long = 0L

    fun startResumeMode() { modeUntil = System.currentTimeMillis() + 25 * 60 * 1000L }
    fun isResumeMode(): Boolean = System.currentTimeMillis() < modeUntil
    fun stopResumeMode() { modeUntil = 0L }

    fun takePending(): String? {
        val d = pendingData
        pendingData = null
        return d
    }

    fun takeReady(available: Set<String>): String? {
        val s = readyStyle ?: return null
        readyStyle = null
        return pickFile(s, available)
    }

    private fun pickFile(style: String, available: Set<String>): String {
        val s = style.trim().lowercase()
        val base = when (s) {
            "simple" -> "ai_template_02.html"
            "blue" -> "ai_template_03.html"
            else -> null
        }
        if (base != null && base in available) return base
        val hit = available
            .filter { it.startsWith("ai_template_") && it.endsWith(".html") && it.contains("_$s") && !it.contains("_v") }
            .minByOrNull { it.length }
        return hit ?: "ai_template_02.html"
    }
}

object ResumeFill {
    private const val MODEL = "gemini-3.5-flash-lite"

    const val READ_JS = """(function(){var els=document.querySelectorAll('[contenteditable="true"]');var out=[];for(var i=0;i<els.length;i++){var e=els[i];out.push({i:i,c:String(e.className||''),p:e.getAttribute('data-placeholder')||'',t:(e.innerText||'').trim().slice(0,40)});}return JSON.stringify(out);})()"""

    private const val RULES = """Ikaw ang tagapuno ng resume template. Bibigyan kita ng RESUME DATA (JSON) at FIELDS ng template (array ng {i, c (class), p (placeholder), t (sample na text)}). Ibalik MO LANG ang isang JSON object na ang key ay ang index i (bilang string) at ang value ay ang eksaktong text na ilalagay sa field na iyon. Mga patakaran: 1) Gamitin LANG ang laman ng RESUME DATA, huwag mag-imbento ng anumang detalye. 2) Ang sample text (t) ay halimbawa lang ng uri ng laman; palitan ito ng totoong data o gawing "" kung walang data para doon. 3) Ang mga paulit-ulit na field (pareho ang class) ay paulit-ulit na entry (skills, trabaho, bullet, paaralan): punan ayon sa pagkakasunod-sunod, at ang sobrang field ay "". 4) Kung hiwalay na field ang first name at last name, hatiin ang pangalan. 5) Sundin ang format ng sample (hal. petsa tulad ng 'Jan 2022 - Present', mga bullet na may '• ' kung may '• ' ang sample, UPPERCASE ang job title kung uppercase ang sample). 6) Bawat index sa FIELDS ay dapat may key sa sagot."""

    fun fillJs(map: Map<Int, String>): String {
        val o = JSONObject()
        map.forEach { (k, v) -> o.put(k.toString(), v) }
        return """(function(m){var els=document.querySelectorAll('[contenteditable="true"]');for(var i=0;i<els.length;i++){var v=m[i];els[i].innerText=(v&&String(v).trim())?v:'\u00A0';}})($o)"""
    }

    // Blocking. Run on Dispatchers.IO.
    fun askFill(dataJson: String, fieldsJson: String): Map<Int, String>? {
        val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
            .openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY)

            val userText = "RESUME DATA:\n" + dataJson + "\n\nFIELDS:\n" + fieldsJson
            val body = JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", userText)))
                    )
                )
                .put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", RULES)))
                )
                .put("generationConfig", JSONObject().put("responseMimeType", "application/json"))
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            if (conn.responseCode !in 200..299) return null
            val txt = conn.inputStream.bufferedReader().readText()
            val parts = JSONObject(txt).getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            val clean = sb.toString().trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val o = JSONObject(clean)
            val out = HashMap<Int, String>()
            val keys = o.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val idx = k.toIntOrNull() ?: continue
                out[idx] = o.optString(k, "")
            }
            out
        } catch (e: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }
}
