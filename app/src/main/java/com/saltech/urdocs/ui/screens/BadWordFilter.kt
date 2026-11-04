package com.saltech.urdocs.ui.screens

object BadWordFilter {
    private val leet = mapOf('@' to 'a', '4' to 'a', '0' to 'o', '1' to 'i', '3' to 'e', '5' to 's', '$' to 's', '7' to 't')

    private val exact = setOf(
        "puki", "pekpek", "titi", "tite", "burat", "jakol", "tamod", "puta", "gago", "ulol", "tarantado",
        "bobo", "tanga", "pwet", "pukinangina", "kantutan", "libog", "hubad", "iyot", "yawa", "pisti",
        "ukinam", "ukininam", "bayag", "shit", "dick", "cock", "cunt", "slut", "whore", "porn", "nude",
        "xxx", "sex", "pornhub"
    )
    private val partial = listOf(
        "putangina", "tangina", "fuck", "nigger", "nigga", "pussy", "asshole", "bitch", "kantot", "pekpek"
    )
    private val phrases = listOf("putang ina", "tang ina", "mukhang pwet", "mukha kang pwet")

    private fun collapse(s: String): String {
        val sb = StringBuilder()
        for (ch in s) if (sb.isEmpty() || sb.last() != ch) sb.append(ch)
        return sb.toString()
    }

    private val exactC = exact.map { collapse(it) }.toSet()
    private val partialC = partial.map { collapse(it) }

    private fun bad(text: String): Boolean {
        val low = text.lowercase()
        if (phrases.any { low.contains(it) }) return true
        val parts = mutableListOf<String>()
        for (w in low.split(Regex("\\s+"))) {
            if (w.isEmpty()) continue
            val m = if (w.any { it.isLetter() }) w.map { leet[it] ?: it }.joinToString("") else w
            for (p in m.split(Regex("[^a-z*]+"))) if (p.isNotEmpty()) parts.add(p)
        }
        val cands = mutableListOf<String>()
        val buf = StringBuilder()
        for (p in parts) {
            if (p.length == 1) buf.append(p)
            else {
                if (buf.length >= 3) cands.add(buf.toString())
                buf.clear()
                cands.add(p)
            }
        }
        if (buf.length >= 3) cands.add(buf.toString())
        for (c in cands) {
            val cc = collapse(c)
            if (cc in exactC) return true
            if (partialC.any { cc.contains(it) }) return true
            if (c.contains('*') && c.length >= 4) {
                val re = Regex(c.replace("*", "."))
                if (exact.any { re.matches(it) }) return true
            }
        }
        return false
    }

    fun hasBadWords(vararg texts: String): Boolean = texts.any { bad(it) }

    private val chatInsults = listOf(
        "bahog", "bilat", "walang kwenta ka", "wala kang kwenta", "walang kuwenta ka", "wala kang kuwenta",
        "basura ka", "inutil", "engot", "shunga", "bwisit ka", "pakyu", "pakshet", "lintik", "stupid", "idiot",
        "useless ka", "moron", "fuck you", "hayop ka", "animal ka"
    )

    fun hasChatInsult(text: String): Boolean {
        val low = text.lowercase()
        if (chatInsults.any { low.contains(it) }) return true
        return bad(Regex("\\bsex\\b", RegexOption.IGNORE_CASE).replace(text, " "))
    }
}
