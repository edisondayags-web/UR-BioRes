package com.saltech.urdocs.ui.screens

import android.content.Context
import android.content.SharedPreferences
import kotlin.math.ln
import kotlin.math.min

internal object FeedRanker {
    const val BATCH = 5
    const val PAGE = 5

    private const val W_FRESH = 40.0
    private const val W_ENGAGE = 25.0
    private const val W_NEAR = 20.0
    private const val W_AFFINITY = 15.0
    private const val W_PREF = 30.0
    private const val DIVERSITY_PENALTY = 12.0

    var homeKeywords: List<String> = listOf("pangantucan", "bukidnon", "valencia", "malaybalay")

    var prefRoles: List<String> = emptyList()

    private var prefs: SharedPreferences? = null
    private var app: Context? = null
    private val affinity = HashMap<String, Int>()

    fun init(ctx: Context) {
        app = ctx.applicationContext
        if (prefs != null) return
        val p = ctx.getSharedPreferences("feed_affinity", Context.MODE_PRIVATE)
        prefs = p
        for ((k, v) in p.all) if (v is Int) affinity[k] = v
        prefRoles = (ctx.getSharedPreferences("ur_prefs", Context.MODE_PRIVATE).getString("job_pref_roles", "") ?: "")
            .split("\n").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    }

    fun ageOk(min: Long, max: Long, ownerUid: String): Boolean {
        if (min <= 18L && max >= 65L) return true
        val c = app ?: return true
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return true
        if (uid == ownerUid) return true
        val age = c.getSharedPreferences("ur_prefs", Context.MODE_PRIVATE).getInt("user_age_$uid", 0)
        return age == 0 || (age >= min && (max >= 65L || age <= max))
    }

    fun setPref(ctx: Context, roles: List<String>) {
        val clean = roles.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct().take(10)
        prefRoles = clean
        ctx.getSharedPreferences("ur_prefs", Context.MODE_PRIVATE).edit().putString("job_pref_roles", clean.joinToString("\n")).apply()
    }

    fun bump(posterUid: String, by: Int) {
        if (posterUid.isBlank()) return
        val n = (affinity[posterUid] ?: 0) + by
        affinity[posterUid] = n
        prefs?.edit()?.putInt(posterUid, n)?.apply()
    }

    private fun score(p: JobPost, now: Long): Double {
        val ageH = (now - p.postedMs).coerceAtLeast(0L) / 3_600_000.0
        val fresh = 1.0 / (1.0 + ageH / 24.0)
        val raw = p.likeCount + 2 * p.commentCount + 3 * p.shareCount
        val engage = min(1.0, ln(1.0 + raw) / ln(51.0))
        val loc = p.loc.lowercase()
        val near = if (homeKeywords.any { loc.contains(it) }) 1.0 else 0.0
        val aff = min(1.0, (affinity[p.ownerUid] ?: 0) / 6.0)
        val t = p.title.lowercase()
        val pref = if (prefRoles.isNotEmpty() && prefRoles.any { t.contains(it) }) 1.0 else 0.0
        val target = if (p.targetTags.any { tag -> prefRoles.any { " $tag ".contains(" $it ") || " $it ".contains(" $tag ") } }) 1.0 else 0.0
        return W_PREF * target + W_FRESH * fresh + W_ENGAGE * engage + W_NEAR * near + W_AFFINITY * aff + W_PREF * pref
    }

    fun pick(pool: MutableList<JobPost>, shown: List<JobPost>, n: Int): List<JobPost> {
        val now = System.currentTimeMillis()
        val out = ArrayList<JobPost>()
        val recent = ArrayList<String>()
        shown.takeLast(3).forEach { if (it.ownerUid.isNotBlank()) recent.add(it.ownerUid) }
        while (out.size < n && pool.isNotEmpty()) {
            var best: JobPost? = null
            var bestS = -1e9
            for (p in pool) {
                var s = score(p, now)
                if (p.ownerUid.isNotBlank()) s -= DIVERSITY_PENALTY * recent.count { it == p.ownerUid }
                if (s > bestS) { bestS = s; best = p }
            }
            val b = best ?: break
            pool.remove(b)
            out.add(b)
            if (b.ownerUid.isNotBlank()) recent.add(b.ownerUid)
        }
        return out
    }
}
