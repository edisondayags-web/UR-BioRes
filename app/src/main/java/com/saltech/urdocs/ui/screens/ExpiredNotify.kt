package com.saltech.urdocs.ui.screens

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object ExpiredNotify {
    private var started = false

    fun checkOnce() {
        if (started) return
        val me = FirebaseAuth.getInstance().currentUser ?: return
        if (me.isAnonymous) return
        started = true
        val ctx: Context = FirebaseApp.getInstance().applicationContext
        val prefs = ctx.getSharedPreferences("ur_prefs", Context.MODE_PRIVATE)
        val done = (prefs.getStringSet("exp_notified", emptySet()) ?: emptySet()).toMutableSet()
        val db = FirebaseFirestore.getInstance()
        db.collection("jobs").whereEqualTo("ownerUid", me.uid).get()
            .addOnSuccessListener { snap ->
                val now = System.currentTimeMillis()
                var changed = false
                snap.documents.forEach { d ->
                    val exp = d.getTimestamp("expiresAt")?.toDate()?.time ?: return@forEach
                    val del = d.getTimestamp("deleteAt")?.toDate()?.time ?: return@forEach
                    if (exp >= now || del <= now || d.id in done) return@forEach
                    val t = (d.getString("title") ?: "your post").take(24)
                    val doc = hashMapOf<String, Any>(
                        "toUid" to me.uid, "fromUid" to me.uid, "fromName" to "Sal-Tech",
                        "type" to "expired", "jobId" to d.id,
                        "text" to ("Your post '" + t + "' expired. Tap to repost within 24h or it will be deleted permanently.").take(120),
                        "read" to false, "createdAt" to FieldValue.serverTimestamp()
                    )
                    done.add(d.id)
                    changed = true
                    db.collection("notifications").document("exp_" + d.id).set(doc)
                }
                if (changed) prefs.edit().putStringSet("exp_notified", done).apply()
            }
            .addOnFailureListener { started = false }
    }
}
