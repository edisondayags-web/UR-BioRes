package com.saltech.urdocs.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun VerifiedCounts(uid: String) {
    var txt by remember(uid) { mutableStateOf("Checking real counts...") }
    LaunchedEffect(uid) {
        val db = FirebaseFirestore.getInstance()
        db.collection("invites").whereEqualTo("inviterUid", uid).get().addOnSuccessListener { sn ->
            val ids = sn.documents.map { it.id }
            if (ids.isEmpty()) { txt = "REAL: 0 invited, 0 badge, 0 jobs"; return@addOnSuccessListener }
            var left = ids.size
            var inv = 0
            var b = 0
            var j = 0
            fun fin() { left--; if (left == 0) txt = "REAL: $inv invited, $b badge, $j jobs" }
            ids.forEach { f ->
                db.collection("devices").whereEqualTo("uid", f).limit(1).get().addOnSuccessListener { dv ->
                    if (dv.isEmpty) { fin(); return@addOnSuccessListener }
                    inv++
                    db.collection("users").document(f).get().addOnSuccessListener { u ->
                        if (BadgeUtil.on(u)) b++
                        db.collection("jobs").whereEqualTo("ownerUid", f).limit(1).get()
                            .addOnSuccessListener { js -> if (!js.isEmpty) j++; fin() }
                            .addOnFailureListener { fin() }
                    }.addOnFailureListener { fin() }
                }.addOnFailureListener { fin() }
            }
        }.addOnFailureListener { txt = "Check failed" }
    }
    Text(txt, color = Color(0xFF4ADE80), fontSize = 13.sp)
}
