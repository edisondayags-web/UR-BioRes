package com.saltech.urdocs.ui.screens

import java.text.Normalizer

internal object ContentFilter {
    enum class Level { OK, FLAG, BLOCK }
    class Result(val level: Level, val hit: String)

    private val leet = mapOf('@' to 'a', '4' to 'a', '0' to 'o', '1' to 'i', '3' to 'e', '5' to 's', '$' to 's', '7' to 't')

    private fun sq(s: String): String {
        val sb = StringBuilder()
        for (c in s) if (sb.isEmpty() || sb[sb.length - 1] != c) sb.append(c)
        return sb.toString()
    }

    private fun w(vararg x: String): Set<String> = x.map { sq(it) }.toSet()

    private fun clean(raw: String): String {
        val d = Normalizer.normalize(raw.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
        val sb = StringBuilder()
        for (c in d) {
            val m = leet[c] ?: c
            sb.append(if (m.isLetterOrDigit()) m else ' ')
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun joinSingles(t: String): List<String> {
        val res = mutableListOf<String>()
        val buf = StringBuilder()
        for (tok in t.split(' ')) {
            if (tok.length == 1) buf.append(tok)
            else {
                if (buf.isNotEmpty()) { res.add(buf.toString()); buf.setLength(0) }
                if (tok.isNotEmpty()) res.add(tok)
            }
        }
        if (buf.isNotEmpty()) res.add(buf.toString())
        return res
    }

    private val blockTokens = w(
        "puta", "pota", "potang", "putang", "tangina", "tanginamo", "tarantado", "tarantada", "hinayupak", "punyeta",
        "yawa", "piste", "pisti", "pisteng", "kupal", "gago", "gaga", "gagu", "ulol", "bobo", "tanga", "buang",
        "engot", "gunggong", "inutil", "siraulo", "ungas", "shunga",
        "fck", "fuk", "fuck", "fucker", "shit", "bitch", "cunt", "dick", "pussy", "whore", "slut", "retard", "retarded",
        "nigger", "nigga", "faggot", "porn", "porno", "pornhub", "nudes", "hubad",
        "puki", "pukinang", "pekpek", "titi", "etits", "bayag", "tamod", "burat", "iyot", "iyutan", "pokpok",
        "kantot", "jakol", "salsal",
        "bilat", "oten", "otin", "bigaon", "amaw", "pisot",
        "bwisit", "buwisit", "lintik", "leche", "walanghiya", "bastos", "tae"
    )

    private val blockSubs = listOf(
        "tangina", "putangina", "pakyu", "pakshet", "pakshit", "pakingshet", "punyeta", "hinayupak",
        "kantot", "kantutan", "hindot", "motherfucker", "fuck", "asshole", "bitch", "pistengyawa", "pukingina", "jakol"
    ).map { sq(it) }

    private val blockPhrases = listOf(
        " mamatay ka ", " patayin kita ", " ipapatay kita ", " ipapapatay ", " hayop ka ", " animal ka ",
        " walang kwenta ka ", " pangit ka ", " putang ina ", " puking ina ", " pisteng yawa ", " walang kwenta ", " walang modo ", " walang mudo ", " walang hiya ", " walay modo ", " walay ulaw "
    )

    private val flagTokens = w("bwisit", "buwisit", "lintik", "leche", "walanghiya", "bastos", "shet", "tae", "hudas")

    private val scam = listOf(
        "send\\s+load", "padala\\s+(ng\\s+)?load",
        "(registration|reg|processing|training|placement|medical|application)\\s+fee",
        "(pay|bayad|bayaran|magbayad)\\s+muna", "deposit\\s+muna", "easy\\s+(money|income|cash)",
        "(earn|kumita|kita)\\s*(ng|of)?\\s*(php|₱|p)?\\s*\\d[\\d,]*\\s*(daily|a\\s*day|per\\s*day|every\\s*day|kada\\s*araw|isang\\s*araw)",
        "(work\\s*from\\s*home|wfh).{0,60}(earn|kumita|kita|income)",
        "\\b(invest|investment|crypto|forex|bitcoin|trading\\s+signal)\\b",
        "\\b(telegram|whatsapp|viber)\\b",
        "(t\\.me|wa\\.me|bit\\.ly|tinyurl|cutt\\.ly)/?",
        "\\botp\\b", "(gcash|bank|atm).{0,20}(number|account|pin)", "\\b(password|passcode)\\b",
        "\\b(mlm|networking\\s+business|pyramid)\\b",
        "(guaranteed|100%).{0,15}(income|hired|legit|job)", "no\\s+interview",
        "(inbox|pm|dm|message)\\s+me.{0,30}(earn|kita|money|load|pera)"
    ).map { Regex(it, RegexOption.IGNORE_CASE) }

    fun check(text: String): Result {
        if (text.isBlank()) return Result(Level.OK, "")
        val spaced = clean(text)
        val toks = joinSingles(spaced).map { sq(it) }
        val squashed = sq(spaced.replace(" ", ""))
        for (t in toks) {
            for (c in listOf(t, t.removeSuffix("ng"))) if (c in blockTokens) return Result(Level.BLOCK, c)
        }
        for (s in blockSubs) if (squashed.contains(s)) return Result(Level.BLOCK, s)
        val padded = " $spaced "
        for (p in blockPhrases) if (padded.contains(p)) return Result(Level.BLOCK, p.trim())
        for (t in toks) if (t in flagTokens) return Result(Level.FLAG, t)
        val low = text.lowercase().replace(Regex("\\s+"), " ")
        for (r in scam) {
            val m = r.find(low)
            if (m != null) return Result(Level.FLAG, m.value.take(40))
        }
        return Result(Level.OK, "")
    }
}
