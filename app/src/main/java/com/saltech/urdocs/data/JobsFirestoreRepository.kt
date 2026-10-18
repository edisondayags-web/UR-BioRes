package com.saltech.urdocs.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

object JobsFirestoreRepository {
    suspend fun searchJobs(place: String): List<JobResult> = suspendCoroutine { cont ->
        val q = place.trim().lowercase()
        FirebaseFirestore.getInstance().collection("jobs")
            .whereEqualTo("active", true)
            .get()
            .addOnSuccessListener { snap ->
                val now = Timestamp.now()
                val list = snap.documents.filter { d ->
                    val loc = (d.getString("location") ?: "").trim().lowercase()
                    val exp = d.getTimestamp("expiresAt")
                    q.isNotEmpty() && loc.isNotEmpty() &&
                        (q.contains(loc) || loc.contains(q)) &&
                        (exp == null || exp > now)
                }.map { d ->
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
