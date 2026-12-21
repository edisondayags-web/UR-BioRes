package com.saltech.urdocs.ui.screens

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object PostStats {
    fun countView(jobId: String) {
        val me = JobSocial.uid() ?: return
        val db = FirebaseFirestore.getInstance()
        val mark = db.collection("users").document(me).collection("viewed").document(jobId)
        mark.get().addOnSuccessListener { m ->
            if (m.exists()) return@addOnSuccessListener
            db.collection("jobs").document(jobId).get().addOnSuccessListener { j ->
                val owner = j.getString("ownerUid") ?: ""
                mark.set(hashMapOf<String, Any>("title" to (j.getString("title") ?: ""), "sub" to (j.getString("nick") ?: ""), "at" to System.currentTimeMillis()))
                if (owner.isNotBlank() && owner != me) {
                    db.collection("users").document(owner).update("views", FieldValue.increment(1))
                    db.collection("jobs").document(jobId).collection("views").document(me).set(hashMapOf<String, Any>("uid" to me, "createdAt" to FieldValue.serverTimestamp()))
                }
            }
        }
    }

    fun keepMine(jobId: String) {
        val me = JobSocial.uid() ?: return
        val db = FirebaseFirestore.getInstance()
        val ref = db.collection("jobs").document(jobId)
        val counts = LongArray(3)
        var left = 3
        listOf("likes", "comments", "shares").forEachIndexed { i, n ->
            ref.collection(n).get().addOnCompleteListener { t ->
                counts[i] = if (t.isSuccessful) (t.result?.size() ?: 0).toLong() else 0L
                left--
                if (left == 0) {
                    db.collection("users").document(me).set(
                        mapOf<String, Any>(
                            "deletedLikes" to FieldValue.increment(counts[0]),
                            "deletedComments" to FieldValue.increment(counts[1]),
                            "deletedShares" to FieldValue.increment(counts[2])
                        ),
                        SetOptions.merge()
                    )
                }
            }
        }
    }
}
