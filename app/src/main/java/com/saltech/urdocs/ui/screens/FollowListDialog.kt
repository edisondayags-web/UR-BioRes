package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.firebase.firestore.FirebaseFirestore

object FollowMirror {
    fun set(target: String, on: Boolean) {
        val me = JobSocial.uid() ?: return
        val ref = FirebaseFirestore.getInstance().collection("users").document(me).collection("following").document(target)
        if (on) ref.set(hashMapOf<String, Any>("at" to com.google.firebase.Timestamp.now())) else ref.delete()
    }
}

@Composable
fun FollowListDialog(title: String, uid: String, sub: String, onClose: () -> Unit) {
    var rows by remember { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(uid, sub) {
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(uid).collection(sub).get()
            .addOnSuccessListener { sn ->
                val ids = sn.documents.map { it.id }.take(50)
                if (ids.isEmpty()) {
                    rows = emptyList()
                } else {
                    val out = mutableListOf<String>()
                    var left = ids.size
                    ids.forEach { id ->
                        db.collection("users").document(id).get().addOnCompleteListener { t ->
                            val d = if (t.isSuccessful) t.result else null
                            out.add(d?.getString("nick") ?: d?.getString("name") ?: d?.getString("displayName") ?: "User")
                            left--
                            if (left == 0) rows = out.toList()
                        }
                    }
                }
            }
            .addOnFailureListener { rows = emptyList() }
    }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = 480.dp)
                .background(Color(0xFF0A1D4A), RoundedCornerShape(16.dp)).padding(16.dp)
        ) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(10.dp))
            val r = rows
            if (r == null) Text("Loading...", color = Color(0xFF8FA3CC), fontSize = 14.sp)
            else if (r.isEmpty()) Text(if (sub == "followers") "No followers yet" else "Not following anyone yet", color = Color(0xFF8FA3CC), fontSize = 14.sp)
            else LazyColumn { items(r) { nm -> Text(nm, color = Color.White, fontSize = 15.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) } }
        }
    }
}
