package com.saltech.urdocs.ui.screens

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

data class ActRow(val id: String, val title: String, val sub: String)

object UserActivity {
    private fun col(c: String) = JobSocial.uid()?.let { FirebaseFirestore.getInstance().collection("users").document(it).collection(c) }

    fun add(c: String, id: String, title: String, sub: String = "") {
        col(c)?.document(id)?.set(hashMapOf<String, Any>("title" to title, "sub" to sub, "at" to System.currentTimeMillis()))
    }

    fun remove(c: String, id: String) { col(c)?.document(id)?.delete() }

    fun has(c: String, id: String, onDone: (Boolean) -> Unit) {
        val r = col(c)
        if (r == null) { onDone(false); return }
        r.document(id).get().addOnSuccessListener { onDone(it.exists()) }.addOnFailureListener { onDone(false) }
    }

    fun list(c: String, onDone: (List<ActRow>) -> Unit) {
        val r = col(c)
        if (r == null) { onDone(emptyList()); return }
        r.orderBy("at", Query.Direction.DESCENDING).limit(100).get()
            .addOnSuccessListener { sn -> onDone(sn.documents.map { ActRow(it.id, it.getString("title") ?: "", it.getString("sub") ?: "") }) }
            .addOnFailureListener { onDone(emptyList()) }
    }
}
