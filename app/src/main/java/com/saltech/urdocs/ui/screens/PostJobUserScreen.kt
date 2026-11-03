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
fun PostJobUserScreen(onBack: () -> Unit, onLogin: () -> Unit = {}) {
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

    LaunchedEffect(Unit) { flushPostQueue(ctx) }

    fun submit() {
        if (sending) return
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser.let { it == null || it.isAnonymous }) {
            Toast.makeText(ctx, "Log in with Google to post.", Toast.LENGTH_LONG).show()
            onLogin()
            return
        }
        if (title.isBlank() || loc.isBlank() || contact.isBlank() || body.isBlank()) {
            Toast.makeText(ctx, "Fill in Title, Location, Contact and Details luv", Toast.LENGTH_SHORT).show()
            return
        }
        val nk = nick.trim().ifBlank { "Anonymous" }
        prefs.edit().putString("post_nick", nk).apply()
        if (!puEnqueue(ctx, nk, title.trim(), loc.trim(), contact.trim(), body.trim(), bg)) {
            Toast.makeText(ctx, "You've reached 20 posts in 24 hours luv. Come back later!", Toast.LENGTH_LONG).show()
            return
        }
        Toast.makeText(ctx, "Saved luv! Will send when you're online, then wait for approval", Toast.LENGTH_LONG).show()
        flushPostQueue(ctx)
        onBack()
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
        Box(
            Modifier.fillMaxWidth().height(200.dp)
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
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (body.isEmpty()) Text("Description...",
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
        Spacer(Modifier.height(16.dp))
        PuField("Your name / Company name", nick, "Nickname / Company name", 40) { nick = it }
        PuField("Job title", title, "e.g. Cashier, Service Crew", 100) { title = it }
        PuField("Location", loc, "e.g. Pangantucan, Bukidnon", 120) { loc = it }
        PuField("Contact", contact, "Number, FB link or email", 120) { contact = it }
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

private const val PQ_KEY = "post_queue"
private const val PT_KEY = "post_times"
private const val PQ_MAX = 20
private var puFlushing = false
private var puFlushStart = 0L
private var puCbRegistered = false

private fun puQueue(prefs: android.content.SharedPreferences): org.json.JSONArray =
    try { org.json.JSONArray(prefs.getString(PQ_KEY, "[]")) } catch (_: Exception) { org.json.JSONArray() }

private fun puRecent(prefs: android.content.SharedPreferences): List<Long> {
    val now = System.currentTimeMillis()
    return (prefs.getString(PT_KEY, "") ?: "").split(",").mapNotNull { it.toLongOrNull() }
        .filter { now - it < 24L * 3600 * 1000 }
}

private fun puEnqueue(
    ctx: android.content.Context,
    nick: String, title: String, loc: String, contact: String, body: String, bg: Int
): Boolean {
    val prefs = ctx.applicationContext.getSharedPreferences("ur_prefs", android.content.Context.MODE_PRIVATE)
    val recent = puRecent(prefs)
    if (recent.size >= PQ_MAX) return false
    val now = System.currentTimeMillis()
    val o = org.json.JSONObject()
    o.put("id", java.util.UUID.randomUUID().toString())
    o.put("nick", nick.take(20))
    o.put("title", title.take(100))
    o.put("loc", loc.take(120))
    o.put("contact", contact.take(120))
    o.put("body", body.take(500))
    o.put("bg", bg)
    val q = puQueue(prefs)
    q.put(o)
    prefs.edit()
        .putString(PQ_KEY, q.toString())
        .putString(PT_KEY, (recent + now).joinToString(","))
        .apply()
    return true
}

private fun puOnline(app: android.content.Context): Boolean {
    return try {
        val cm = app.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        caps != null && caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) { true }
}

private fun puRegisterNetCb(app: android.content.Context) {
    if (puCbRegistered) return
    try {
        val cm = app.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        cm.registerDefaultNetworkCallback(object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ flushPostQueue(app) }, 1500)
            }
        })
        puCbRegistered = true
    } catch (_: Exception) {}
}

fun flushPostQueue(ctx: android.content.Context) {
    val app = ctx.applicationContext
    puRegisterNetCb(app)
    val prefs = app.getSharedPreferences("ur_prefs", android.content.Context.MODE_PRIVATE)
    if (puQueue(prefs).length() == 0) return
    val now = System.currentTimeMillis()
    if (puFlushing && now - puFlushStart < 30000L) return
    if (!puOnline(app)) return
    puFlushing = true
    puFlushStart = now
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val u = auth.currentUser
    if (u != null) puSendNext(app, prefs, u.uid)
    else auth.signInAnonymously()
        .addOnSuccessListener { puSendNext(app, prefs, it.user!!.uid) }
        .addOnFailureListener { puFlushing = false }
}

private fun puSendNext(app: android.content.Context, prefs: android.content.SharedPreferences, uid: String) {
    val q = puQueue(prefs)
    if (q.length() == 0) { puFlushing = false; return }
    val o = q.getJSONObject(0)
    val sub = hashMapOf<String, Any>(
        "jobType" to o.getString("title"),
        "title" to o.getString("title"),
        "location" to o.getString("loc"),
        "contact" to o.getString("contact"),
        "address" to "",
        "whenToHire" to "",
        "body" to o.getString("body"),
        "bg" to o.getInt("bg").toLong(),
        "nick" to o.getString("nick"),
        "status" to "pending",
        "uid" to uid,
        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
    )
    fun dropFirst() {
        val cur = puQueue(prefs)
        if (cur.length() > 0) cur.remove(0)
        prefs.edit().putString(PQ_KEY, cur.toString()).apply()
    }
    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    val pid = o.getString("id")
    db.collection("users").document(uid).get().addOnCompleteListener { t ->
        val live = t.isSuccessful && t.result?.getBoolean("badge") == true
        val now = com.google.firebase.Timestamp.now()
        val data: Map<String, Any> = if (!live) sub else hashMapOf<String, Any>(
            "title" to o.getString("title"),
            "company" to "",
            "location" to o.getString("loc").lowercase(),
            "salary" to "",
            "description" to o.getString("body"),
            "body" to o.getString("body"),
            "bg" to o.getInt("bg").toLong(),
            "nick" to o.getString("nick"),
            "requirements" to "",
            "contact" to o.getString("contact"),
            "applyUrl" to "",
            "ownerUid" to uid,
            "ownerBadge" to true,
            "createdAt" to now,
            "source" to "user-post",
            "linkType" to "post",
            "dateKnown" to true,
            "verified" to true,
            "walkIn" to true,
            "postedDate" to java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()),
            "lastConfirmed" to "",
            "active" to true,
            "expiresAt" to com.google.firebase.Timestamp(now.seconds + 10L * 24 * 3600, 0)
        )
        db.collection(if (live) "jobs" else "job_submissions").document(pid).set(data)
            .addOnSuccessListener {
                dropFirst()
                Toast.makeText(app, if (live) "Post is live luv" else "Post sent luv, waiting for approval", Toast.LENGTH_SHORT).show()
                puSendNext(app, prefs, uid)
            }
            .addOnFailureListener { e ->
                val code = (e as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
                if (code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    dropFirst()
                    puSendNext(app, prefs, uid)
                } else {
                    puFlushing = false
                }
            }
    }
}

