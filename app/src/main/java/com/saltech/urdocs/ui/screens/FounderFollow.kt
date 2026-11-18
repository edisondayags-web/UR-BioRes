package com.saltech.urdocs.ui.screens

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object FounderFollow {
    const val FOUNDER_UID = "oTBWEVqdMbhidn1GpWUe4r1Z1rz2"
    private val db get() = FirebaseFirestore.getInstance()
    private var running = false

    fun run() {
        val u = FirebaseAuth.getInstance().currentUser ?: return
        if (u.isAnonymous || running) return
        val me = u.uid
        if (me == FOUNDER_UID) return
        running = true
        val meRef = db.collection("users").document(me)
        meRef.get().addOnSuccessListener { d ->
            if (d.getBoolean("founderFollowed") == true) { running = false; return@addOnSuccessListener }
            db.collection("users").document(FOUNDER_UID).collection("followers").document(me)
                .set(mapOf("at" to System.currentTimeMillis()))
                .addOnSuccessListener {
                    UserActivity.add("following", FOUNDER_UID, "")
                    FollowMirror.set(FOUNDER_UID, true)
                    meRef.set(hashMapOf<String, Any>("founderFollowed" to true), SetOptions.merge())
                    db.collection("notifications").document("ff_" + me).set(hashMapOf<String, Any>(
                        "toUid" to me, "fromUid" to me, "fromName" to "Sal-Tech",
                        "type" to "founder_follow", "jobId" to FOUNDER_UID,
                        "text" to "You now follow Sal-Tech for app updates, like new versions and features. You can unfollow anytime.",
                        "read" to false, "createdAt" to FieldValue.serverTimestamp()
                    ))
                    running = false
                }
                .addOnFailureListener { running = false }
        }.addOnFailureListener { running = false }
    }

    fun unfollow() {
        val me = FirebaseAuth.getInstance().currentUser?.uid ?: return
        db.collection("users").document(FOUNDER_UID).collection("followers").document(me).delete()
        UserActivity.remove("following", FOUNDER_UID)
        FollowMirror.set(FOUNDER_UID, false)
    }
}
