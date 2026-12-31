package com.saltech.urdocs.ui.screens

import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.Icons
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.*

@Composable
internal fun TopViewIntroOverlay() {
    if (!TopViewIntro.active) return
    val ctx = LocalContext.current
    var doc by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var ready by remember { mutableStateOf(false) }
    var ui by remember { mutableStateOf(false) }

    var shownAt by remember { mutableStateOf(0L) }
    fun bump(field: String, n: Long) { doc?.reference?.update(field, com.google.firebase.firestore.FieldValue.increment(n)) }
    DisposableEffect(Unit) { onDispose { if (shownAt > 0) bump("seconds", (System.currentTimeMillis() - shownAt) / 1000) } }
    var slot by remember { mutableStateOf("") }
    val seen = remember { ctx.getSharedPreferences("topview", 0) }
    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("test_ads").get()
            .addOnSuccessListener { r ->
                val len = 24 * 3600000L
                val now = System.currentTimeMillis()
                var end = 0L
                var pick: DocumentSnapshot? = null
                r.documents.filter { it.id != "ad1" && it.getTimestamp("createdAt") != null && (it.getString("status") ?: "approved") == "approved" }
                    .sortedBy { it.getTimestamp("createdAt")!!.toDate().time }
                    .forEach {
                        val start = maxOf(it.getTimestamp("createdAt")!!.toDate().time, end)
                        end = start + len
                        if (now >= start && now < end) pick = it
                    }
                val chosen = pick ?: r.documents.firstOrNull { it.id == "ad1" }
                val key = pick?.id ?: ("house_" + now / len)
                if (chosen == null) TopViewIntro.active = false
                else { slot = key; doc = chosen }
            }
            .addOnFailureListener { TopViewIntro.active = false }
    }
    LaunchedEffect(TopViewIntro.splashDone) {
        if (!TopViewIntro.splashDone) return@LaunchedEffect
        var n = 0
        while (!ready && n++ < 50) delay(100)
        if (!ready) { TopViewIntro.active = false; return@LaunchedEffect }
        seen.edit().putBoolean(slot, true).apply()
        shownAt = System.currentTimeMillis()
        bump("views", 1)
        delay(3000)
        TopViewIntro.barOn = true
        ui = true
    }
    BackHandler { TopViewIntro.active = false }

    Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) { detectTapGestures { } }
        .pointerInput(Unit) { var dy = 0f; detectVerticalDragGestures(onDragStart = { dy = 0f }) { _, d -> dy += d; if (dy < -120f) TopViewIntro.active = false } }) {
        doc?.getString("video")?.let { url ->
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { c -> android.widget.VideoView(c).apply {
                    setOnPreparedListener { it.isLooping = true; ready = true }
                    setOnErrorListener { _, _, _ -> TopViewIntro.active = false; true }
                    setVideoURI(adUri(c, url))
                } },
                update = { if (ready && TopViewIntro.splashDone && !it.isPlaying) it.start() },
                modifier = Modifier.align(Alignment.Center).fillMaxWidth())
        }
        if (!ui) Text("UR JobRes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp))
        if (ui) {
            val brand = doc?.getString("name") ?: ""
            val owner = doc?.getString("ownerUid") ?: ""
            val adId = doc?.let { "ad_" + it.id } ?: ""
            var showProfile by remember { mutableStateOf(false) }
            if (showProfile) UserProfileFullDialog(owner, brand, onClose = { showProfile = false })
            var logo by remember { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(doc) {
                doc?.getString("logo")?.let { u -> logo = withContext(Dispatchers.IO) {
                    runCatching { java.net.URL(u).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
                } }
            }
            Column(Modifier.align(Alignment.BottomEnd).padding(end = 4.dp, bottom = 100.dp).width(64.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                var liked by remember { mutableStateOf(false) }
                var fav by remember { mutableStateOf(false) }
                var likes by remember { mutableStateOf(0) }
                var shares by remember { mutableStateOf(0) }
                var showComments by remember { mutableStateOf(false) }
                val cs = remember { JobCommentsState() }
                LaunchedEffect(adId) {
                    JobSocial.loadLikes(adId) { n, mine -> likes = n; liked = mine }
                    JobSocial.loadShares(adId) { shares = it }
                    JobSocial.loadComments(adId) { cs.setAll(it) }
                    UserActivity.has("favorites", adId) { fav = it }
                }
                fun login() = android.widget.Toast.makeText(ctx, "Please log in with Google first", android.widget.Toast.LENGTH_SHORT).show()
                if (owner.isNotBlank()) FeedOwnerAvatar(owner, brand)
                FeedAction(Icons.Filled.Favorite, if (likes > 0) "$likes" else "Like", if (liked) Color(0xFFFF3040) else Color.White, index = 0) {
                    if (JobSocial.uid() == null) login() else {
                        liked = !liked
                        likes = (likes + if (liked) 1 else -1).coerceAtLeast(0)
                        JobSocial.setLike(adId, owner, brand, liked)
                        if (liked) UserActivity.add("liked", adId, brand, brand) else UserActivity.remove("liked", adId)
                    }
                }
                FeedAction(TikBubble, if (cs.total() > 0) "${cs.total()}" else "Comment", index = 1) { showComments = true; JobSocial.loadComments(adId) { cs.setAll(it) } }
                if (showComments) JobCommentSheet(cs, adId, owner, brand) { showComments = false }
                FeedAction(TikShare, if (shares > 0) "$shares" else "Share", index = 2) {
                    runCatching { ctx.startActivity(Intent.createChooser(
                        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, doc?.getString("link") ?: ""), "Share")) }
                    if (JobSocial.uid() != null) JobSocial.addShare(adId) { JobSocial.loadShares(adId) { shares = it } }
                }
                FeedAction(Icons.Filled.Bookmark, "Favorite", if (fav) Color(0xFFFFC107) else Color.White, index = 3) {
                    if (JobSocial.uid() == null) login() else {
                        fav = !fav
                        if (fav) UserActivity.add("favorites", adId, brand, brand) else UserActivity.remove("favorites", adId)
                    }
                }
            }
            Text("Skip ad", color = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp)
                    .background(Color(0x99000000), RoundedCornerShape(16.dp))
                    .clickable { TopViewIntro.active = false }
                    .padding(horizontal = 14.dp, vertical = 8.dp))
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .padding(start = 16.dp, end = 72.dp, bottom = 100.dp)) {
                androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(brand + " ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.clickable(enabled = owner.isNotBlank()) { showProfile = true })
                    if (doc?.getBoolean("verified") == true) VerifiedBadge(18.dp, gold = rememberIsGold(doc?.getString("ownerUid") ?: ""))
                }
                Text(doc?.getString("text") ?: "", color = Color.White, modifier = Modifier.clickable { bump("clicks", 1); doc?.getString("link")?.let { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) } } })
                Text("Sponsored", color = Color.LightGray, fontSize = 11.sp)
                Button({ bump("clicks", 1)
                    doc?.getString("link")?.let {
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) }
                    }
                }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFE2C55), contentColor = Color.White)) {
                    Text(doc?.getString("button") ?: "Learn more")
                }
                Text("︿  Swipe up to skip", color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
            }
        }
    }
}

private fun adUri(c: android.content.Context, url: String): Uri {
    val dir = java.io.File(c.cacheDir, "ads").apply { mkdirs() }
    dir.listFiles()?.forEach { if (System.currentTimeMillis() - it.lastModified() > 48L * 3600000) it.delete() }
    val f = java.io.File(dir, url.hashCode().toString() + ".mp4")
    if (f.exists()) return Uri.fromFile(f)
    Thread {
        try {
            val t = java.io.File.createTempFile("ad", ".tmp", dir)
            java.net.URL(url).openStream().use { i -> t.outputStream().use { o -> i.copyTo(o) } }
            t.renameTo(f)
        } catch (_: Exception) {}
    }.start()
    return Uri.parse(url)
}
