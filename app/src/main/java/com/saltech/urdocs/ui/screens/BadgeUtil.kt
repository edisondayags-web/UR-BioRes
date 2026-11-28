package com.saltech.urdocs.ui.screens

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

object BadgeUtil {
    // badge on = badge true AND (no badgeExpiresAt OR badgeExpiresAt still in the future)
    fun on(d: DocumentSnapshot): Boolean {
        if (d.getBoolean("badge") != true) return false
        val until = d.getTimestamp("badgeExpiresAt") ?: return true
        return until.seconds > Timestamp.now().seconds
    }
}
