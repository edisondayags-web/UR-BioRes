package com.saltech.urdocs.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    var pic by remember { mutableStateOf<ImageBitmap?>(null) }
    var ui by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("test_ads").limit(1).get()
            .addOnSuccessListener { doc = it.documents.firstOrNull() }
    }
    LaunchedEffect(doc) {
        val url = doc?.getString("image") ?: return@LaunchedEffect
        pic = withContext(Dispatchers.IO) {
            runCatching {
                java.net.URL(url).openStream().use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
            }.getOrNull()
        }
    }
    LaunchedEffect(TopViewIntro.splashDone) {
        if (!TopViewIntro.splashDone) return@LaunchedEffect
        var n = 0
        while (pic == null && n++ < 30) delay(100)
        if (pic == null) { TopViewIntro.active = false; return@LaunchedEffect }
        delay(3000)
        TopViewIntro.barOn = true
        ui = true
    }
    BackHandler { TopViewIntro.active = false }

    Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) { detectTapGestures { } }) {
        pic?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        if (ui) {
            Text("Skip ad", color = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp)
                    .background(Color(0x99000000), RoundedCornerShape(16.dp))
                    .clickable { TopViewIntro.active = false }
                    .padding(horizontal = 14.dp, vertical = 8.dp))
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 100.dp)) {
                Text(doc?.getString("name") ?: "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
            }
        }
    }
}
