package com.saltech.urdocs.ui.screens

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

internal fun purgeExpiredBadgeProofs() {
    FirebaseFirestore.getInstance().collection("badgeRequests")
        .whereLessThan("proofDeleteAt", Timestamp.now())
        .get()
        .addOnSuccessListener { sn ->
            for (doc in sn.documents) {
                if (doc.getString("proofDoc").isNullOrEmpty() && doc.getString("proofId").isNullOrEmpty()) continue
                doc.reference.update(mapOf<String, Any>("proofDoc" to "", "proofId" to "", "proofPurged" to true))
            }
        }
}
