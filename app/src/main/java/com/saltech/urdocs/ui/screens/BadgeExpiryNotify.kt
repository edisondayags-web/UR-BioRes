package com.saltech.urdocs.ui.screens

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object BadgeExpiryNotify {
    private var started = false

    fun checkOnce() {
        if (started) return
        val me = FirebaseAuth.getInstance().currentUser ?: return
        if (me.isAnonymous) return
        started = true
        val ctx: Context = FirebaseApp.getInstance().applicationContext
        val prefs = ctx.getSharedPreferences("ur_prefs", Context.MODE_PRIVATE)
        val done = (prefs.getStringSet("badge_notified", emptySet()) ?: emptySet()).toMutableSet()
        FirebaseFirestore.getInstance().collection("users").document(me.uid).get()
            .addOnSuccessListener { d ->
                if (d.getBoolean("badge") != true) return@addOnSuccessListener
                val exp = d.getTimestamp("badgeExpiresAt")?.seconds ?: return@addOnSuccessListener
                val left = exp - System.currentTimeMillis() / 1000
                val expired = left <= 0
                if (!expired && left > 14L * 24 * 3600) return@addOnSuccessListener
                val id = (if (expired) "be_" else "bw_") + me.uid + "_" + exp
                if (id in done) return@addOnSuccessListener
                val days = (left / 86400).toInt() + 1
                val text = if (expired) "Your blue badge expired. Update your papers to get it back."
                    else "Your blue badge expires in " + days + " day(s). Update your papers or renew."
                val doc = hashMapOf<String, Any>(
                    "toUid" to me.uid, "fromUid" to me.uid, "fromName" to "Sal-Tech",
                    "type" to (if (expired) "badge_expired" else "badge_warning"), "jobId" to "",
                    "text" to text.take(120),
                    "read" to false, "createdAt" to FieldValue.serverTimestamp()
                )
                FirebaseFirestore.getInstance().collection("notifications").document(id).set(doc)
                done.add(id)
                prefs.edit().putStringSet("badge_notified", done).apply()
            }
            .addOnFailureListener { started = false }
    }
}
