package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

private val PuColors = listOf(
    listOf(Color(0xFF0A5CFF), Color(0xFF7A5CFF)),
    listOf(Color(0xFFD50032), Color(0xFFFF4DA6)),
    listOf(Color(0xFF8E24AA), Color(0xFFE040FB)),
    listOf(Color(0xFF0B0B0B), Color(0xFF2A2A2A)),
    listOf(Color(0xFFEF6C00), Color(0xFFFFA000)),
    listOf(Color(0xFF00796B), Color(0xFF00ACC1)),
    listOf(Color(0xFF2E7D32), Color(0xFF7CB342))
)

@Composable
private fun PuField(label: String, value: String, hint: String, maxLen: Int, onChange: (String) -> Unit) {
    Column {
        Text(label, color = Color(0xFF7F8AA3), fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = { if (it.length <= maxLen) onChange(it) },
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
            cursorBrush = SolidColor(Color(0xFF2E8BFF)),
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF08122B))
                .border(1.dp, Color(0xFF1E2A4A), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) Text(hint, color = Color(0xFF55607A), fontSize = 16.sp)
                    inner()
                }
            }
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun PostJobUserScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("ur_prefs", android.content.Context.MODE_PRIVATE) }
    var nick by remember { mutableStateOf(prefs.getString("post_nick", "") ?: "") }
    var title by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var bg by remember { mutableStateOf(0) }
    var sending by remember { mutableStateOf(false) }

    fun submit() {
        if (sending) return
        if (title.isBlank() || loc.isBlank() || contact.isBlank() || body.isBlank()) {
            Toast.makeText(ctx, "Fill in Title, Location, Contact at Details luv", Toast.LENGTH_SHORT).show()
            return
        }
        sending = true
        val nk = nick.trim().ifBlank { "Anonymous" }
        prefs.edit().putString("post_nick", nk).apply()
        puSend(ctx, nk, title.trim(), loc.trim(), contact.trim(), body.trim(), bg) { ok ->
            sending = false
            if (ok) onBack()
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFF030A1E))
            .statusBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ArrowBackIosNew, "Back", tint = Color.White,
                modifier = Modifier.size(24.dp).clickable { onBack() })
            Spacer(Modifier.width(14.dp))
            Text("Create post", color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("POST", color = Color(0xFF2E8BFF), fontSize = 18.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.clickable { submit() }.padding(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        PuField("Your name", nick, "Nickname", 20) { nick = it }
        PuField("Job title", title, "e.g. Cashier, Service Crew", 100) { title = it }
        PuField("Location", loc, "e.g. Pangantucan, Bukidnon", 120) { loc = it }
        PuField("Contact", contact, "Number, FB link or email", 120) { contact = it }
        Box(
            Modifier.fillMaxWidth().heightIn(min = 200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(PuColors[bg]))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = body,
                onValueChange = { if (it.length <= 500) body = it },
                textStyle = TextStyle(color = Color.White, fontSize = 20.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (body.isEmpty()) Text("Ano ang trabaho, requirements at sahod...",
                            color = Color(0xB3FFFFFF), fontSize = 20.sp, textAlign = TextAlign.Center)
                        inner()
                    }
                }
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PuColors.forEachIndexed { i, c ->
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(c))
                        .then(if (i == bg) Modifier.border(3.dp, Color.White, RoundedCornerShape(10.dp)) else Modifier)
                        .clickable { bg = i }
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A62FF)).clickable { submit() },
            contentAlignment = Alignment.Center
        ) {
            Text(if (sending) "Sending..." else "POST", color = Color.White,
                fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun puSend(
    ctx: android.content.Context,
    nick: String, title: String, loc: String, contact: String, body: String, bg: Int,
    onDone: (Boolean) -> Unit
) {
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    fun fail(msg: String) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
        onDone(false)
    }

    fun go(uid: String) {
        val limRef = db.collection("limits").document(uid)
        limRef.get().addOnSuccessListener { snap ->
            val now = System.currentTimeMillis()
            val count = snap.getLong("count") ?: 0L
            val start = snap.getTimestamp("windowStart")?.toDate()?.time ?: 0L
            val expired = snap.exists() && now > start + 24L * 3600 * 1000

            if (snap.exists() && !expired && count >= 3) {
                fail("Naabot mo na ang 3 posts ngayong 24 oras luv. Balik ka bukas!")
                return@addOnSuccessListener
            }

            val sub = hashMapOf<String, Any>(
                "jobType" to title.take(100),
                "title" to title.take(100),
                "location" to loc.take(120),
                "contact" to contact.take(120),
                "address" to "",
                "whenToHire" to "",
                "body" to body.take(500),
                "bg" to bg.toLong(),
                "nick" to nick.take(20),
                "status" to "pending",
                "uid" to uid,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            val ts = com.google.firebase.firestore.FieldValue.serverTimestamp()
            val batch = db.batch()
            batch.set(db.collection("job_submissions").document(), sub)
            when {
                !snap.exists() || expired -> batch.set(
                    limRef,
                    hashMapOf<String, Any>("count" to 1L, "windowStart" to ts, "last" to ts)
                )
                else -> batch.update(
                    limRef,
                    mapOf<String, Any>("count" to count + 1, "last" to ts)
                )
            }
            batch.commit()
                .addOnSuccessListener {
                    Toast.makeText(ctx, "Naipadala! Hihintayin ang approval", Toast.LENGTH_LONG).show()
                    onDone(true)
                }
                .addOnFailureListener { fail("Hindi na-send, subukan ulit luv") }
        }.addOnFailureListener { fail("Walang connection luv, subukan ulit") }
    }

    val u = auth.currentUser
    if (u != null) go(u.uid)
    else auth.signInAnonymously()
        .addOnSuccessListener { go(it.user!!.uid) }
        .addOnFailureListener { fail("Hindi maka-connect luv, subukan ulit") }
}
