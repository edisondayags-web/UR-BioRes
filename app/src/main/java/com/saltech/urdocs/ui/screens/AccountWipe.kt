package com.saltech.urdocs.ui.screens

import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

object AccountWipe {
    fun wipe(uid: String, onDone: (List<String>) -> Unit) {
        Thread {
            val failed = mutableListOf<String>()
            try {
                val db = FirebaseFirestore.getInstance()
                val refs = mutableListOf<DocumentReference>()
                fun addQ(q: Query) { refs.addAll(Tasks.await(q.get()).documents.map { it.reference }) }
                fun addIfExists(r: DocumentReference) {
                    try { if (Tasks.await(r.get()).exists()) refs.add(r) } catch (e: Exception) { refs.add(r) }
                }
                val jobs = Tasks.await(db.collection("jobs").whereEqualTo("ownerUid", uid).get()).documents
                for (j in jobs) {
                    for (s in listOf("likes", "shares", "comments", "views", "applications")) {
                        val cs = Tasks.await(j.reference.collection(s).get()).documents
                        if (s == "comments") {
                            for (c in cs) addQ(c.reference.collection("likes"))
                        }
                        refs.addAll(cs.map { it.reference })
                    }
                    refs.add(j.reference)
                }
                val u = db.collection("users").document(uid)
                for (s in listOf("followers", "following", "blocked", "viewed")) addQ(u.collection(s))
                for (c in listOf("user_photos", "badgeRequests", "invite_claims", "invites")) addIfExists(db.collection(c).document(uid))
                addQ(db.collection("devices").whereEqualTo("uid", uid))
                addQ(db.collection("notifications").whereEqualTo("toUid", uid))
                addQ(db.collection("notifications").whereEqualTo("fromUid", uid))
                try { addQ(db.collectionGroup("comments").whereEqualTo("uid", uid)) } catch (e: Exception) { }
                refs.add(u)
                val seen = HashSet<String>()
                val uniq = refs.filter { seen.add(it.path) }
                val groups = uniq.groupBy { it.parent.id }
                for ((name, list) in groups.entries.sortedBy { if (it.key == "users") 1 else 0 }) {
                    if (name == "users" && failed.isNotEmpty()) continue
                    for (chunk in list.chunked(400)) {
                        try {
                            val b = db.batch()
                            chunk.forEach { b.delete(it) }
                            Tasks.await(b.commit())
                        } catch (e: Exception) {
                            if (!failed.contains(name)) failed.add(name)
                        }
                    }
                }
            } catch (e: Exception) {
                failed.add("server")
            }
            android.os.Handler(android.os.Looper.getMainLooper()).post { onDone(failed) }
        }.start()
    }
}
