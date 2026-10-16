package com.saltech.urdocs.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

object FeedbackRepo {
    private fun db() = FirebaseFirestore.getInstance()

    fun logNoResult(query: String) {
        db().collection("no_result_searches")
            .add(mapOf<String, Any>("query" to query.take(200), "ts" to Timestamp.now()))
            .addOnFailureListener { }
    }

    fun rateReply(question: String, answer: String, up: Boolean) {
        db().collection("ai_ratings")
            .add(mapOf<String, Any>("q" to question.take(300), "a" to answer.take(600), "up" to up, "ts" to Timestamp.now()))
            .addOnFailureListener { }
    }

    fun sendFeedback(stars: Int, text: String) {
        db().collection("app_feedback")
            .add(mapOf<String, Any>("stars" to stars, "text" to text.take(500), "ts" to Timestamp.now()))
            .addOnFailureListener { }
    }
}
