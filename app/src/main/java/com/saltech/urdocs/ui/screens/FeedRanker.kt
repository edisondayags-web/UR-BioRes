package com.saltech.urdocs.ui.screens

import android.content.Context
import android.content.SharedPreferences
import kotlin.math.ln
import kotlin.math.min

internal object FeedRanker {
    const val BATCH = 15
    const val PAGE = 5

    private const val W_FRESH = 40.0
    private const val W_ENGAGE = 25.0
    private const val W_NEAR = 20.0
    private const val W_AFFINITY = 15.0
    private const val DIVERSITY_PENALTY = 12.0

    var homeKeywords: List<String> = listOf("pangantucan", "bukidnon", "valencia", "malaybalay")

    private var prefs: SharedPreferences? = null
    private val affinity = HashMap<String, Int>()

    fun init(ctx: Context) {
        if (prefs != null) return
        val p = ctx.getSharedPreferences("feed_affinity", Context.MODE_PRIVATE)
        prefs = p
        for ((k, v) in p.all) if (v is Int) affinity[k] = v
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
        return W_FRESH * fresh + W_ENGAGE * engage + W_NEAR * near + W_AFFINITY * aff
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
