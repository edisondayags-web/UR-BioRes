package com.saltech.urdocs.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private data class CRow(val id: String, val name: String, val invited: Int, val badge: Int, val jobs: Int, val status: String, val gcash: String, val gname: String, val friends: List<String>)

@Composable
fun InviteAdmin(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val rows = remember { mutableStateListOf<CRow>() }
    var loading by remember { mutableStateOf(true) }
    var openId by remember { mutableStateOf("") }
    val names = remember { mutableStateMapOf<String, String>() }
    var paying by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        db.collection("invite_claims").orderBy("createdAt", Query.Direction.DESCENDING).limit(50).get()
            .addOnSuccessListener { sn ->
                rows.clear()
                sn.documents.forEach { d ->
                    rows.add(CRow(d.id, d.getString("name") ?: "User", (d.getLong("invited") ?: 0L).toInt(), (d.getLong("badge") ?: 0L).toInt(), (d.getLong("jobs") ?: 0L).toInt(),
                        d.getString("status") ?: "ready", d.getString("gcash") ?: "", d.getString("gcashName") ?: "",
                        (d.get("friends") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()))
                }
                loading = false
            }
            .addOnFailureListener { loading = false }
    }
    LaunchedEffect(openId) {
        rows.firstOrNull { it.id == openId }?.friends?.forEach { f ->
            if (!names.containsKey(f)) db.collection("users").document(f).get().addOnSuccessListener { names[f] = it.getString("nick") ?: it.getString("name") ?: "User" }
        }
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF141416)).statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row {
                    Icon(Icons.Outlined.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(26.dp).clickable { onClose() })
                    Spacer(Modifier.width(12.dp))
                    Text("Invite rewards", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(14.dp))
                if (loading) Text("Loading...", color = Color(0xFF8A8A94), fontSize = 14.sp)
                else if (rows.isEmpty()) Text("No one has completed the challenge yet.", color = Color(0xFF8A8A94), fontSize = 14.sp)
                rows.toList().forEach { r ->
                    val open = openId == r.id
                    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1E1E22)).padding(14.dp)) {
                        Column(Modifier.fillMaxWidth().clickable { openId = if (open) "" else r.id; paying = false; err = "" }) {
                            Text(r.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text("${r.invited}/10 invited · ${r.badge}/2 badge · ${r.jobs}/5 jobs", color = Color(0xFF8A8A94), fontSize = 12.sp)
                            Text(when (r.status) { "paid" -> "Paid"; "details" -> "Details received"; else -> "Waiting for GCash details" },
                                color = when (r.status) { "paid" -> Color(0xFF4ADE80); "details" -> Color(0xFF4D9BFF); else -> Color(0xFFF5B942) }, fontSize = 13.sp)
                        }
                        if (open) {
                            Spacer(Modifier.height(10.dp))
                            Text("Invited friends (check for fakes)", color = Color(0xFF8A8A94), fontSize = 12.sp)
                            VerifiedCounts(r.id)
                            r.friends.forEach { f -> Text("• " + (names[f] ?: f.take(6)), color = Color.White, fontSize = 14.sp) }
                            Spacer(Modifier.height(10.dp))
                            Text("Payment details", color = Color(0xFF8A8A94), fontSize = 12.sp)
                            if (r.gcash.isBlank()) Text("Waiting for GCash details", color = Color(0xFFF5B942), fontSize = 14.sp)
                            else {
                                Text("GCash ${r.gcash}\n${r.gname}", color = Color.White, fontSize = 14.sp)
                                Text("Copy GCash number", color = Color(0xFF4D9BFF), fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp).clickable {
                                    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("gcash", r.gcash))
                                    Toast.makeText(ctx, "Copied", Toast.LENGTH_SHORT).show()
                                })
                            }
                            if (r.status != "paid") {
                                Spacer(Modifier.height(8.dp))
                                if (paying) {
                                    Text("Message to the user", color = Color(0xFF8A8A94), fontSize = 12.sp)
                                    OutlinedTextField(
                                        value = msg, onValueChange = { msg = it.take(120); err = "" },
                                        modifier = Modifier.fillMaxWidth(),
                                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                            focusedBorderColor = Color(0xFF16A34A), unfocusedBorderColor = Color(0xFF2C2C32), cursorColor = Color(0xFF16A34A)
                                        )
                                    )
                                    Text("${msg.length}/120", color = Color(0xFF8A8A94), fontSize = 11.sp)
                                }
                                if (err.isNotBlank()) Text(err, color = Color(0xFFFF6B6B), fontSize = 12.sp)
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF16A34A)).clickable {
                                        if (r.status != "details") { err = "No GCash details yet. Wait for the user to send them." }
                                        else if (!paying) {
                                            msg = "Your ₱500 reward was sent to your GCash. Thank you for inviting friends to UR JobRes! - Sal-Tech Software Publishing"
                                            paying = true
                                        } else if (msg.isBlank()) { err = "Write a message first" }
                                        else {
                                            val me = JobSocial.uid() ?: return@clickable
                                            db.collection("notifications").add(hashMapOf<String, Any>(
                                                "toUid" to r.id, "fromUid" to me, "fromName" to "Sal-Tech Software Publishing", "type" to "reward",
                                                "jobId" to "", "text" to msg.trim(), "read" to false, "createdAt" to FieldValue.serverTimestamp()
                                            )).addOnSuccessListener {
                                                db.collection("invite_claims").document(r.id).update(mapOf("status" to "paid", "paidAt" to FieldValue.serverTimestamp()))
                                                    .addOnSuccessListener {
                                                        val i = rows.indexOfFirst { x -> x.id == r.id }
                                                        if (i >= 0) rows[i] = r.copy(status = "paid")
                                                        paying = false
                                                        Toast.makeText(ctx, "Marked as paid. Notification sent.", Toast.LENGTH_SHORT).show()
                                                    }
                                                    .addOnFailureListener { err = "Notification sent but couldn't mark as paid" }
                                            }.addOnFailureListener { err = "Couldn't send the notification" }
                                        }
                                    }.padding(horizontal = 22.dp, vertical = 11.dp)
                                ) { Text(if (paying) "Send and mark as paid" else "Mark as paid ₱500", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
                            }
                        }
                    }
                }
            }
        }
    }
}
