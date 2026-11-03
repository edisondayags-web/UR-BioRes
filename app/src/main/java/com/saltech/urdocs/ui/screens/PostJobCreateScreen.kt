package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
private fun CpField(label: String, value: String, hint: String, maxLen: Int, onChange: (String) -> Unit) {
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
fun PostJobCreateScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("ur_prefs", android.content.Context.MODE_PRIVATE) }
    var nick by remember { mutableStateOf(prefs.getString("post_nick", "") ?: "") }
    var title by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var bg by remember { mutableStateOf(0) }
    var myBadge by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val u = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (u != null) com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(u).get()
            .addOnSuccessListener { myBadge = it.getBoolean("badge") == true }
    }
    var sending by remember { mutableStateOf(false) }
    var showBad by remember { mutableStateOf(false) }
    if (showBad) androidx.compose.material3.AlertDialog(
        onDismissRequest = { showBad = false },
        containerColor = Color(0xFF0B1630),
        title = { androidx.compose.material3.Text("Not allowed", color = Color.White) },
        text = { androidx.compose.material3.Text("Sorry, love. Some words in your post aren't allowed in this app. Please edit it and try again. Thank you \uD83E\uDE75", color = Color(0xFFB8C7E8)) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { showBad = false }) { androidx.compose.material3.Text("OK", color = Color(0xFF2E8BFF)) } }
    )

    fun submit() {
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser.let { it == null || it.isAnonymous }) {
            Toast.makeText(ctx, "You need to log in to post.", Toast.LENGTH_LONG).show()
            return
        }
        if (title.isBlank() || loc.isBlank() || contact.isBlank() || body.isBlank()) {
            Toast.makeText(ctx, "Fill in Title, Location, Contact and Details luv", Toast.LENGTH_SHORT).show()
            return
        }
        if (BadWordFilter.hasBadWords(nick, title, loc, contact, body)) { showBad = true; return }
        sending = true
        val nk = nick.trim().ifBlank { "Sal-Tech" }
        prefs.edit().putString("post_nick", nk).apply()
        val c = contact.trim()
        val exp = Timestamp(java.util.Date(System.currentTimeMillis() + 30L * 24 * 3600 * 1000))
        val doc = hashMapOf<String, Any>(
            "title" to title.trim().take(100),
            "location" to loc.trim().lowercase().take(120),
            "locationLabel" to loc.trim().take(120),
            "contact" to c.take(200),
            "body" to body.trim().take(500),
            "description" to body.trim().take(500),
            "bg" to bg.toLong(),
            "nick" to nk.take(35),
            "ownerUid" to (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""),
            "ownerBadge" to (myBadge || com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email.equals("edisondayags@gmail.com", ignoreCase = true)),
            "verified" to true,
            "active" to true,
            "source" to "manual",
            "createdAt" to FieldValue.serverTimestamp(),
            "expiresAt" to exp
        )
        if (c.startsWith("http", true)) doc["applyUrl"] = c
        val db = FirebaseFirestore.getInstance()
        val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val dayAgo = System.currentTimeMillis() - 24L * 3600 * 1000
        db.collection("jobs").whereEqualTo("ownerUid", myUid).get()
            .addOnSuccessListener { snap ->
                val recent = snap.documents.count { (it.getTimestamp("createdAt")?.toDate()?.time ?: 0L) > dayAgo }
                if (recent >= 30) {
                    sending = false
                    Toast.makeText(ctx, "You've reached the daily post limit.", Toast.LENGTH_LONG).show()
                } else {
                    db.collection("jobs").add(doc)
                        .addOnSuccessListener {
                            Toast.makeText(ctx, "Posted luv!", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                        .addOnFailureListener {
                            sending = false
                            Toast.makeText(ctx, "Post failed: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
            .addOnFailureListener {
                sending = false
                Toast.makeText(ctx, "Post failed: ${it.message}", Toast.LENGTH_LONG).show()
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
            Text("Create post", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                if (sending) "POSTING..." else "POST", color = Color(0xFF2E8BFF),
                fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(enabled = !sending) { submit() }.padding(8.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        CpField("Enter your name/company", nick, "e.g. Sal-Tech Jobs", 35) { nick = it }

        Box(
            Modifier.fillMaxWidth().heightIn(min = 220.dp).clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(JobBgColors[bg])).padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = body,
                onValueChange = { if (it.length <= 500) body = it },
                textStyle = TextStyle(color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (body.isEmpty()) Text(
                            "I-type ang detalye ng hiring dito",
                            color = Color(0xAAFFFFFF), fontSize = 18.sp, textAlign = TextAlign.Center
                        )
                        inner()
                    }
                }
            )
        }
        Text("${body.length}/500", color = Color(0xFF55607A), fontSize = 12.sp, modifier = Modifier.align(Alignment.End))
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(JobBgColors) { i, c ->
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(c))
                        .border(if (i == bg) 3.dp else 1.dp, if (i == bg) Color.White else Color(0x33FFFFFF), RoundedCornerShape(10.dp))
                        .clickable { bg = i }
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        CpField("Job title", title, "e.g. Cashier", 100) { title = it }
        CpField("Location", loc, "e.g. Valencia City, Bukidnon", 120) { loc = it }
        CpField("Contact o link", contact, "Phone, email, o link", 200) { contact = it }
        Spacer(Modifier.height(40.dp))
    }
}
