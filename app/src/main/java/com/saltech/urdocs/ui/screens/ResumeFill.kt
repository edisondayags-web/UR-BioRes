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
    @Volatile private var mode: String = ""
    @Volatile var readyRoute: String? = null

    fun startResumeMode() { mode = "resume"; modeUntil = System.currentTimeMillis() + 25 * 60 * 1000L }
    fun startBiodataMode() { mode = "biodata"; modeUntil = System.currentTimeMillis() + 25 * 60 * 1000L }
    fun isBiodataMode(): Boolean = System.currentTimeMillis() < modeUntil && mode == "biodata"
    fun isResumeMode(): Boolean = System.currentTimeMillis() < modeUntil && mode == "resume"
    fun stopResumeMode() { modeUntil = 0L }

    fun takePending(): String? {
        val d = pendingData
        pendingData = null
        return d
    }

    fun takeReady(available: Set<String>): String? {
        val rt = readyRoute
        if (rt != null) {
            readyRoute = null
            return "route:" + rt
        }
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


object BiodataFillStore {
    @Volatile var ph: BioDataPhFormFields? = null
    @Volatile var tpl: BioDataTemplateFields? = null

    fun takePh(): BioDataPhFormFields? {
        val x = ph
        ph = null
        return x
    }

    fun takeTpl(): BioDataTemplateFields? {
        val x = tpl
        tpl = null
        return x
    }
}

object BiodataMap {
    private fun JSONObject.s(k: String): String = optString(k, "").trim()

    private fun dates(w: JSONObject): String {
        val f = w.s("from")
        val t = w.s("to")
        return when {
            f.isNotEmpty() && t.isNotEmpty() -> "$f - $t"
            f.isNotEmpty() -> f
            else -> t
        }
    }

    fun toTemplate(d: JSONObject): BioDataTemplateFields {
        val edu = d.optJSONArray("education") ?: JSONArray()
        val work = d.optJSONArray("work") ?: JSONArray()
        val skills = d.optJSONArray("skills") ?: JSONArray()
        val refs = d.optJSONArray("references") ?: JSONArray()
        fun e(i: Int): JSONObject = edu.optJSONObject(i) ?: JSONObject()
        fun w(i: Int): JSONObject = work.optJSONObject(i) ?: JSONObject()
        fun sk(i: Int): String = skills.optString(i, "").trim()
        fun r(i: Int): String {
            val o = refs.optJSONObject(i) ?: return ""
            return listOf(o.s("name"), o.s("position"), o.s("company"), o.s("contact"))
                .filter { it.isNotEmpty() }.joinToString(" - ")
        }
        return BioDataTemplateFields(
            fullName = d.s("name"), dob = d.s("dob"), placeOfBirth = d.s("place_of_birth"),
            civilStatus = d.s("civil_status"), nationality = d.s("citizenship"), religion = d.s("religion"),
            contactNo = d.s("contact"), email = d.s("email"), currentAddress = d.s("address"),
            height = d.s("height"), weight = d.s("weight"),
            edu1Level = e(0).s("level"), edu1School = e(0).s("school"), edu1Year = e(0).s("years"),
            edu2Level = e(1).s("level"), edu2School = e(1).s("school"), edu2Year = e(1).s("years"),
            edu3Level = e(2).s("level"), edu3School = e(2).s("school"), edu3Year = e(2).s("years"),
            work1Company = w(0).s("company"), work1Position = w(0).s("position"), work1Dates = dates(w(0)),
            work2Company = w(1).s("company"), work2Position = w(1).s("position"), work2Dates = dates(w(1)),
            work3Company = w(2).s("company"), work3Position = w(2).s("position"), work3Dates = dates(w(2)),
            skill1 = sk(0), skill2 = sk(1), skill3 = sk(2), skill4 = sk(3), skill5 = sk(4), skill6 = sk(5),
            ref1 = r(0), ref2 = r(1), ref3 = r(2)
        )
    }

    fun toPh(d: JSONObject): BioDataPhFormFields {
        val edu = d.optJSONArray("education") ?: JSONArray()
        val work = d.optJSONArray("work") ?: JSONArray()
        val skills = d.optJSONArray("skills") ?: JSONArray()
        val refs = d.optJSONArray("references") ?: JSONArray()
        var elem = ""; var elemY = ""
        var hs = ""; var hsY = ""
        var col = ""; var colY = ""; var degree = ""
        for (i in 0 until edu.length()) {
            val o = edu.optJSONObject(i) ?: continue
            val lv = o.s("level").lowercase()
            when {
                lv.contains("elem") -> { elem = o.s("school"); elemY = o.s("years") }
                lv.contains("high") || lv.contains("senior") || lv.contains("shs") -> { hs = o.s("school"); hsY = o.s("years") }
                else -> { col = o.s("school"); colY = o.s("years"); degree = o.s("course") }
            }
        }
        fun w(i: Int): JSONObject = work.optJSONObject(i) ?: JSONObject()
        fun r(i: Int): JSONObject = refs.optJSONObject(i) ?: JSONObject()
        val skillsText = (0 until skills.length()).map { skills.optString(it, "").trim() }
            .filter { it.isNotEmpty() }.joinToString(", ")
        val today = java.text.SimpleDateFormat("MMMM d, yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
        return BioDataPhFormFields(
            positionDesired = d.s("position_desired"), date = today, name = d.s("name"), gender = d.s("gender"),
            cityAddress = d.s("address"), provincialAddress = d.s("provincial_address"),
            email = d.s("email"), cellphone = d.s("contact"), dob = d.s("dob"),
            placeOfBirth = d.s("place_of_birth"), civilStatus = d.s("civil_status"),
            citizenship = d.s("citizenship"), height = d.s("height"), weight = d.s("weight"),
            religion = d.s("religion"), spouse = d.s("spouse"), spouseOccupation = d.s("spouse_occupation"),
            fathersName = d.s("father"), mothersName = d.s("mother"), language = d.s("language"),
            emergencyContact = d.s("emergency_contact"), emergencyAddress = d.s("emergency_address"),
            elementary = elem, elementaryYear = elemY, highSchool = hs, highSchoolYear = hsY,
            college = col, collegeYear = colY, degreeReceived = degree, specialSkills = skillsText,
            emp1Company = w(0).s("company"), emp1Position = w(0).s("position"), emp1From = w(0).s("from"), emp1To = w(0).s("to"),
            emp2Company = w(1).s("company"), emp2Position = w(1).s("position"), emp2From = w(1).s("from"), emp2To = w(1).s("to"),
            ref1Name = r(0).s("name"), ref1Position = r(0).s("position"), ref1Company = r(0).s("company"), ref1Contact = r(0).s("contact"),
            ref2Name = r(1).s("name"), ref2Position = r(1).s("position"), ref2Company = r(1).s("company"), ref2Contact = r(1).s("contact")
        )
    }
}
