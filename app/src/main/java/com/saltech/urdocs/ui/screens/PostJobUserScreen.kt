package com.saltech.urdocs.ui.screens

import androidx.compose.material.icons.outlined.Lock
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.draw.drawBehind
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.graphicsLayer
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
private fun PuField(label: String, value: String, hint: String, maxLen: Int, badTick: Int = 0, onChange: (String) -> Unit) {
    val sx = remember { androidx.compose.animation.core.Animatable(0f) }
    var flash by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(badTick) {
        if (badTick > 0) {
            flash = true
            for (v in floatArrayOf(-12f, 10f, -8f, 6f, -3f, 0f)) sx.animateTo(v, androidx.compose.animation.core.tween<Float>(55))
            flash = false
        }
    }
    Column(Modifier.graphicsLayer { translationX = sx.value }) {
        Text(label, color = Color(0xFF7F8AA3), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = { if (it.length <= maxLen) onChange(it) },
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(Color(0xFF2E8BFF)),
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111113))
                .border(1.dp, if (flash) Color(0xFFFF3B30) else Color(0xFF2A2A2E), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            decorationBox = { inner ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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
    var tickNick by remember { mutableStateOf(0) }
    var tickTitle by remember { mutableStateOf(0) }
    var tickLoc by remember { mutableStateOf(0) }
    var tickContact by remember { mutableStateOf(0) }
    var tickBody by remember { mutableStateOf(0) }
    var bodyFlash by remember { mutableStateOf(false) }
    val bodyX = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(tickBody) {
        if (tickBody > 0) {
            bodyFlash = true
            for (v in floatArrayOf(-12f, 10f, -8f, 6f, -3f, 0f)) bodyX.animateTo(v, androidx.compose.animation.core.tween<Float>(55))
            bodyFlash = false
        }
    }
    var bg by remember { mutableStateOf(3) }
    var sending by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var showDur by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf(false) }
    val pick = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { u -> if (u != null) imageUri = u }

    LaunchedEffect(Unit) { flushPostQueue(ctx) }

    var repostNote by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val rid = JobSocial.pendingRepostJobId
        if (rid != null) {
            JobSocial.pendingRepostJobId = null
            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("jobs").document(rid).get()
                .addOnSuccessListener { d ->
                    if (!d.exists()) {
                        Toast.makeText(ctx, "That post was already deleted.", Toast.LENGTH_LONG).show()
                        return@addOnSuccessListener
                    }
                    title = d.getString("title") ?: ""
                    loc = (d.getString("location") ?: "").split(" ").joinToString(" ") { w -> w.replaceFirstChar { c -> c.uppercase() } }
                    contact = d.getString("contact") ?: ""
                    body = d.getString("body") ?: d.getString("description") ?: ""
                    if (nick.isBlank()) nick = d.getString("nick") ?: ""
                    d.getLong("bg")?.let { bg = it.toInt() }
                    repostNote = true
                }
        }
    }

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
        var badAny = false
        if (ContentFilter.check(nick).level == ContentFilter.Level.BLOCK) { tickNick++; badAny = true }
        if (ContentFilter.check(title).level == ContentFilter.Level.BLOCK) { tickTitle++; badAny = true }
        if (ContentFilter.check(loc).level == ContentFilter.Level.BLOCK) { tickLoc++; badAny = true }
        if (ContentFilter.check(contact).level == ContentFilter.Level.BLOCK) { tickContact++; badAny = true }
        if (ContentFilter.check(body).level == ContentFilter.Level.BLOCK) { tickBody++; badAny = true }
        if (badAny) {
            Toast.makeText(ctx, "Please remove inappropriate words from your post.", Toast.LENGTH_LONG).show()
            return
        }
        val nk = nick.trim().ifBlank { "Anonymous" }
        prefs.edit().putString("post_nick", nk).apply()
        val finish: (String) -> Unit = { url ->
            if (!puEnqueue(ctx, nk, title.trim(), loc.trim(), contact.trim(), body.trim(), bg, url)) {
                Toast.makeText(ctx, "You've reached 20 posts in 24 hours luv. Come back later!", Toast.LENGTH_LONG).show()
                sending = false
            } else {
                Toast.makeText(ctx, "Saved luv! Your post will go live when you're online", Toast.LENGTH_LONG).show()
                flushPostQueue(ctx)
                onBack()
            }
        }
        val u = imageUri
        if (u == null) finish("") else {
            sending = true
            Toast.makeText(ctx, "Uploading image...", Toast.LENGTH_SHORT).show()
            CloudUpload.upload(ctx, u) { url ->
                if (url == null) {
                    sending = false
                    Toast.makeText(ctx, "Image upload failed. Check your internet and try again.", Toast.LENGTH_LONG).show()
                } else finish(url)
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color.Black)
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
                fontWeight = FontWeight.Bold, modifier = Modifier.clickable { if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser.let { it == null || it.isAnonymous } || title.isBlank() || loc.isBlank() || contact.isBlank() || body.isBlank()) submit() else showDur = true }.padding(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(14.dp))
                .drawBehind { drawRoundRect(color = Color(0xFF2A2A2E), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))) }
                .clickable { pick.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AddPhotoAlternate, null, tint = Color(0xFF8E8E93), modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Add Image (Optional)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Tap to choose an image", color = Color(0xFF8E8E93), fontSize = 12.sp)
                }
            }
        }
        if (showDur) PostSettingsScreen({ showDur = false }, { showDur = false; submit() }, { a, b, r -> puTgtMin = a; puTgtMax = b; puTgtRoles = r })
        imageUri?.let { u ->
            if (preview) androidx.compose.ui.window.Dialog(
                onDismissRequest = { preview = false },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
            ) {
                var sc by remember { mutableStateOf(1f) }
                var off by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
                Box(Modifier.fillMaxSize().background(Color.Black).clickable { preview = false }) {
                    coil.compose.AsyncImage(
                        model = u, contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    sc = (sc * zoom).coerceIn(1f, 5f)
                                    off = if (sc == 1f) androidx.compose.ui.geometry.Offset.Zero else off + pan
                                }
                            }
                            .graphicsLayer { scaleX = sc; scaleY = sc; translationX = off.x; translationY = off.y }
                    )
                    Icon(Icons.Filled.Close, "Close", tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp).size(36.dp).clip(RoundedCornerShape(50)).background(Color(0x99000000)).clickable { preview = false }.padding(7.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)).border(2.dp, Color(0xFF2A2A2E), RoundedCornerShape(16.dp)).clickable { preview = true }) {
                coil.compose.AsyncImage(model = u, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Text("1 / 1", color = Color.White, fontSize = 13.sp, modifier = Modifier.align(Alignment.TopStart).padding(10.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x99000000)).padding(horizontal = 10.dp, vertical = 5.dp))
                Icon(Icons.Filled.Close, "Remove", tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(30.dp).clip(RoundedCornerShape(50)).background(Color(0x99000000)).clickable { imageUri = null }.padding(5.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().height(200.dp).graphicsLayer { translationX = bodyX.value }
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(PuColors[bg]))
                .then(if (bodyFlash) Modifier.border(2.dp, Color(0xFFFF3B30), RoundedCornerShape(16.dp)) else Modifier)
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = body,
                onValueChange = { if (it.length <= 2000) body = it },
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
        Spacer(Modifier.height(16.dp))
        PuField("Your name / Company name", nick, "Nickname / Company name", 40, badTick = tickNick) { nick = it }
        PuField("Job title", title, "e.g. Cashier, Service Crew", 100, badTick = tickTitle) { title = it }
        PuField("Location", loc, "e.g. Pangantucan, Bukidnon", 120, badTick = tickLoc) { loc = it }
        PuField("Contact", contact, "Number, FB link or email", 120, badTick = tickContact) { contact = it }
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A62FF)).clickable { if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser.let { it == null || it.isAnonymous } || title.isBlank() || loc.isBlank() || contact.isBlank() || body.isBlank()) submit() else showDur = true },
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

private var puTgtMin = 18
private var puTgtMax = 65
private var puTgtRoles: Set<String> = emptySet()

private fun puEnqueue(
    ctx: android.content.Context,
    nick: String, title: String, loc: String, contact: String, body: String, bg: Int, imageUrl: String = ""
): Boolean {
    val prefs = ctx.applicationContext.getSharedPreferences("ur_prefs", android.content.Context.MODE_PRIVATE)
    val recent = puRecent(prefs)
    if (recent.size >= PQ_MAX) return false
    val now = System.currentTimeMillis()
    val o = org.json.JSONObject()
    o.put("id", java.util.UUID.randomUUID().toString())
    o.put("nick", nick.take(40))
    o.put("title", title.take(100))
    o.put("loc", loc.take(120))
    o.put("contact", contact.take(120))
    o.put("body", body.take(2000))
    o.put("bg", bg)
    o.put("days", puPickedDays)
    o.put("imageUrl", imageUrl)
    o.put("ageMin", puTgtMin)
    o.put("ageMax", puTgtMax)
    o.put("targets", org.json.JSONArray(puTgtRoles.map { it.trim().lowercase().take(30) }.filter { it.isNotEmpty() }.distinct()))
    puTgtMin = 18; puTgtMax = 65; puTgtRoles = emptySet()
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
    val tArr = o.optJSONArray("targets")
    val tags: List<String> = if (tArr == null) emptyList() else (0 until tArr.length()).map { tArr.getString(it) }
    val ageMin = o.optInt("ageMin", 18).toLong()
    val ageMax = o.optInt("ageMax", 65).toLong()
    val sub = hashMapOf<String, Any>(
        "jobType" to o.getString("title"),
        "title" to o.getString("title"),
        "location" to o.getString("loc"),
        "contact" to o.getString("contact"),
        "address" to "",
        "whenToHire" to "",
        "body" to o.getString("body"),
        "bg" to o.getInt("bg").toLong(),
        "imageUrl" to o.optString("imageUrl", ""),
        "nick" to o.getString("nick"),
        "targetTags" to tags,
        "ageMin" to ageMin,
        "ageMax" to ageMax,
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
    val scamText = (o.getString("title") + " " + o.getString("body") + " " + o.getString("contact")).lowercase()
    val scamWords = listOf("placement fee", "processing fee", "registration fee", "pay first", "deposit first", "send money", "pay to apply", "bayad muna", "gcash first")
    if (scamWords.any { scamText.contains(it) }) {
        dropFirst()
        Toast.makeText(app, "This post was not published because it asks for money. Please edit it and try again.", Toast.LENGTH_LONG).show()
        puSendNext(app, prefs, uid)
        return
    }
    db.collection("users").document(uid).get().addOnCompleteListener { t ->
        val live = true
        val now = com.google.firebase.Timestamp.now()
        val data: Map<String, Any> = if (!live) sub else hashMapOf<String, Any>(
            "title" to o.getString("title"),
            "company" to "",
            "location" to o.getString("loc").lowercase(),
            "salary" to "",
            "description" to o.getString("body"),
            "body" to o.getString("body"),
            "bg" to o.getInt("bg").toLong(),
            "imageUrl" to o.optString("imageUrl", ""),
            "nick" to o.getString("nick"),
            "requirements" to "",
            "contact" to o.getString("contact"),
            "applyUrl" to "",
            "ownerUid" to uid,
            "targetTags" to tags,
            "ageMin" to ageMin,
            "ageMax" to ageMax,
            "ownerBadge" to (t.isSuccessful && (t.result?.let { BadgeUtil.on(it) } == true)),
            "createdAt" to now,
            "source" to "user-post",
            "linkType" to "post",
            "dateKnown" to true,
            "verified" to true,
            "walkIn" to true,
            "postedDate" to java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()),
            "lastConfirmed" to "",
            "active" to true,
            "expiresAt" to com.google.firebase.Timestamp(now.seconds + o.optInt("days", 14).toLong() * 24 * 3600, 0),
            "deleteAt" to com.google.firebase.Timestamp(now.seconds + (o.optInt("days", 14) + 1L) * 24 * 3600, 0)
        )
        db.collection(if (live) "jobs" else "job_submissions").document(pid).set(data)
            .addOnSuccessListener {
                dropFirst()
                Toast.makeText(app, "Your post is live", Toast.LENGTH_SHORT).show()
                puSendNext(app, prefs, uid)
            }
            .addOnFailureListener { e ->
                val code = (e as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
                if (code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    Toast.makeText(app, "Your post was not published. Please check your account and try again.", Toast.LENGTH_LONG).show()
                    dropFirst()
                    puSendNext(app, prefs, uid)
                } else {
                    puFlushing = false
                }
            }
    }
}



@Composable
private fun PuDurOpt(idx: Int, days: String, sub: String, selected: Boolean, locked: Boolean, onClick: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(idx * 30L); shown = true }
    val a by androidx.compose.animation.core.animateFloatAsState(if (shown) 1f else 0f, androidx.compose.animation.core.tween(180), label = "pdo")
    val bc = if (selected) Color(0xFF22C55E) else Color(0xFF1E3A8A)
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .graphicsLayer { alpha = a; translationY = (1f - a) * 80f }
            .clip(RoundedCornerShape(12.dp)).background(if (selected) Color(0xFF06240F) else Color(0xFF0A1535))
            .border(1.dp, bc, RoundedCornerShape(12.dp)).clickable { onClick() }.padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(days, color = if (locked) Color(0xFF8FA3CC) else Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = Color(0xFF8FA3CC), fontSize = 12.sp)
        }
        if (locked) Icon(Icons.Outlined.Lock, null, tint = Color(0xFF8FA3CC), modifier = Modifier.size(18.dp))
        else Box(Modifier.size(20.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFF22C55E)))
    }
}

@Composable
private fun PuDurSheet(onDismiss: () -> Unit, onPost: () -> Unit, onTarget: (Int, Int, Set<String>) -> Unit = { _, _, _ -> }) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val none = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val s by androidx.compose.animation.core.animateFloatAsState(if (shown) 1f else 0f, androidx.compose.animation.core.tween(220), label = "pds")
    var tAge by remember { mutableStateOf(18f..65f) }
    var tRoles by remember { mutableStateOf(setOf<String>()) }
    val maxH = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.9f).dp
    var sel by remember { puPickedDays = 14; mutableStateOf(0) }
    var showTgt by remember { mutableStateOf(false) }
    val soon = { Toast.makeText(ctx, "Coming soon", Toast.LENGTH_SHORT).show() }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().drawBehind { drawRect(Color.Black.copy(alpha = 0.55f * s)) }.clickable(indication = null, interactionSource = none) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = maxH).graphicsLayer { translationY = (1f - s) * 900f }
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).background(Color(0xFF0B1A4A))
                    .clickable(indication = null, interactionSource = none) { }.navigationBarsPadding().padding(16.dp)
            ) {
                Text("Select Duration", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Choose how long your post will be active", color = Color(0xFF8FA3CC), fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                PuDurOpt(0, "14D", "Free, default", sel == 0, false) { sel = 0; puPickedDays = 14 }
                PuDurOpt(1, "20D", "$5 • Est. reach up to 500 people / day", sel == 1, false) { sel = 1; puPickedDays = 20 }
                PuDurOpt(2, "30D", "$10 • Est. reach up to 1k people / day", sel == 2, false) { sel = 2; puPickedDays = 30 }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF0A1535))
                        .border(1.dp, Color(0xFF1E3A8A), RoundedCornerShape(12.dp)).clickable { if (sel == 0) Toast.makeText(ctx, "Pick 20D or 30D first", Toast.LENGTH_SHORT).show() else showTgt = !showTgt }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Select Target", color = Color(0xFF8FA3CC), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Premium: choose who sees your post with 20D or 30D", color = Color(0xFF8FA3CC), fontSize = 12.sp)
                    }
                    if (sel == 0) Icon(Icons.Outlined.Lock, null, tint = Color(0xFF8FA3CC), modifier = Modifier.size(18.dp))
                }
                if (sel != 0 && showTgt) TargetPicker(tAge, { tAge = it }, tRoles, { tRoles = it })
                Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text("Apply and post", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF1A5CFF)).clickable { onTarget(if (sel == 0) 18 else tAge.start.toInt(), if (sel == 0) 65 else tAge.endInclusive.toInt(), if (sel == 0) emptySet() else tRoles); onPost() }.padding(vertical = 14.dp))
            }
        }
    }
}
internal var puPickedDays = 14
