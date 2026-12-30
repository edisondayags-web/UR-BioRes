package com.saltech.urdocs.ui.screens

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

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("test_ads").limit(1).get()
            .addOnSuccessListener { doc = it.documents.firstOrNull() }
    }
    LaunchedEffect(TopViewIntro.splashDone) {
        if (!TopViewIntro.splashDone) return@LaunchedEffect
        var n = 0
        while (!ready && n++ < 50) delay(100)
        if (!ready) { TopViewIntro.active = false; return@LaunchedEffect }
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
                    setVideoURI(Uri.parse(url))
                } },
                update = { if (ready && TopViewIntro.splashDone && !it.isPlaying) it.start() },
                modifier = Modifier.align(Alignment.Center).fillMaxWidth())
        }
        if (!ui) Text("UR JobRes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp))
        if (ui) {
            val brand = doc?.getString("name") ?: ""
            var logo by remember { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(doc) {
                doc?.getString("logo")?.let { u -> logo = withContext(Dispatchers.IO) {
                    runCatching { java.net.URL(u).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
                } }
            }
            Column(Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 100.dp).width(48.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("♥" to "likes", "💬" to "comments", "🔖" to "saves", "➦" to "shares").forEach { (icon, key) ->
                    Column(Modifier.clickable {
                        if (key == "shares") runCatching { ctx.startActivity(Intent.createChooser(
                            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, doc?.getString("link") ?: ""), "Share")) }
                    }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(icon, color = Color.White, fontSize = 28.sp)
                        Text("${doc?.getLong(key) ?: 0}", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 360.dp).size(48.dp)
                .background(Color.Black, CircleShape), contentAlignment = Alignment.Center) {
                val img = logo
                if (img != null) Image(img, brand, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                else Text(brand.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Text("Skip ad", color = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp)
                    .background(Color(0x99000000), RoundedCornerShape(16.dp))
                    .clickable { TopViewIntro.active = false }
                    .padding(horizontal = 14.dp, vertical = 8.dp))
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .padding(start = 16.dp, end = 72.dp, bottom = 100.dp)) {
                Text(brand + if (doc?.getBoolean("verified") == true) "  ✓" else "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(doc?.getString("text") ?: "", color = Color.White)
                Text("Sponsored", color = Color.LightGray, fontSize = 11.sp)
                Button({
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
