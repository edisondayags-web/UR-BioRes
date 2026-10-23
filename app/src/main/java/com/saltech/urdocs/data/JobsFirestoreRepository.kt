package com.saltech.urdocs.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

object JobsFirestoreRepository {
    private val SKIP = setOf(
        "city", "ciudad", "brgy", "barangay", "purok", "sitio", "street", "province",
        "municipality", "poblacion", "pob", "the", "del", "and"
    )

    private fun tokens(s: String): List<String> =
        s.lowercase().split(Regex("[^a-z0-9ñ]+")).filter { it.length >= 3 && it !in SKIP }

    suspend fun searchJobs(place: String): List<JobResult> = suspendCoroutine { cont ->
        val q = place.trim().lowercase()
        val qTokens = tokens(q).toSet()
        FirebaseFirestore.getInstance().collection("jobs")
            .whereEqualTo("active", true)
            .get()
            .addOnSuccessListener { snap ->
                val now = Timestamp.now()
                val scored = snap.documents.mapNotNull { d ->
                    val locRaw = (d.getString("location") ?: "").trim().lowercase()
                    val exp = d.getTimestamp("expiresAt")
                    if (q.isEmpty() || locRaw.isEmpty()) return@mapNotNull null
                    if (exp != null && exp <= now) return@mapNotNull null
                    val whole = q.contains(locRaw) || locRaw.contains(q)
                    val hit = tokens(locRaw).count { it in qTokens }
                    val town = locRaw.split(",").firstOrNull().orEmpty()
                    val townHit = tokens(town).any { it in qTokens }
                    val score = if (whole) 100 else hit + (if (townHit) 10 else 0)
                    if (score <= 0) null else Pair(score, d)
                }
                val list = scored
                    .sortedWith(
                        compareByDescending<Pair<Int, DocumentSnapshot>> { it.first }
                            .thenByDescending { it.second.getTimestamp("expiresAt")?.seconds ?: 0L }
                    )
                    .map { it.second }
                    .map { d ->
                        val title = d.getString("title") ?: ""
                        val company = d.getString("company") ?: ""
                        val details = buildString {
                            if (d.getBoolean("verified") == false) append("Ito luv Bago Kong Nakita, agahan mo pag punta at check mo dun baka limited slots lang pero base sa research ko Wala Namang dineclare na slots pero much better if Mauna ka\n\n")
                            val locName = (d.getString("location") ?: "").split(",").firstOrNull().orEmpty().trim().split(" ").joinToString(" ") { w -> w.replaceFirstChar { c -> c.uppercase() } }
                            if (locName.isNotBlank()) append("Lugar: " + locName + "\n")
                            val salary = d.getString("salary") ?: ""
                            val desc = d.getString("description") ?: ""
                            val req = d.getString("requirements") ?: ""
                            val contact = d.getString("contact") ?: ""
                            if (salary.isNotBlank()) append("Sweldo: $salary\n")
                            if (desc.isNotBlank()) append("\n$desc\n")
                            if (req.isNotBlank()) append("\nRequirements: $req\n")
                            if (contact.isNotBlank()) append("\nContact: $contact")
                            if (d.getString("source") == "user-post") append("\n(Post ng user, walang link, contact lang)")
                        }.trim()
                        JobResult(
                            title = if (company.isNotBlank()) "$title - $company" else title,
                            link = d.getString("applyUrl") ?: "",
                            snippet = details
                        )
                    }
                cont.resume(list)
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }
}
