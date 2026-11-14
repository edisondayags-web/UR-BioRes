package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
internal fun FeedOwnerAvatar(uid: String, fallbackName: String) {
    val ctx = LocalContext.current
    val info by rememberProfile(uid)
    val name = info?.nick?.takeIf { it.isNotBlank() } ?: fallbackName
    val me = remember { JobSocial.uid() }
    var following by remember(uid) { mutableStateOf(false) }
    var show by remember { mutableStateOf(false) }
    var badge by remember(uid) { mutableStateOf(false) }
    LaunchedEffect(uid) { FirebaseFirestore.getInstance().collection("users").document(uid).get().addOnSuccessListener { badge = it.getBoolean("badge") == true } }

    LaunchedEffect(uid) {
        if (me != null) {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("followers").document(me).get()
                .addOnSuccessListener { following = it.exists() }
        }
    }

    Box(Modifier.width(56.dp).height(66.dp), contentAlignment = Alignment.TopCenter) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF0A1D4A))
                .border(2.dp, Color.White, CircleShape)
                .clickable { show = true },
            contentAlignment = Alignment.Center
        ) {
            val ph = info?.photo
            if (ph != null) Image(ph, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text(name.take(2).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        if (me != uid && (!following || badge)) {
            Box(
                Modifier.align(Alignment.BottomCenter).size(22.dp).clip(CircleShape)
                    .background(if (following) Color(0xFF06122C) else Color(0xFF06122C))
                    .clickable(enabled = !following) {
                        val m = me
                        if (m == null) {
                            Toast.makeText(ctx, "Log in to follow", Toast.LENGTH_SHORT).show()
                        } else {
                            following = true
                            UserActivity.add("following", uid, "")
                            FollowMirror.set(uid, true)
                            FirebaseFirestore.getInstance().collection("users").document(uid)
                                .collection("followers").document(m)
                                .set(mapOf("at" to System.currentTimeMillis()))
                                .addOnFailureListener {
                                    following = false
                                    Toast.makeText(ctx, "Couldn't follow. Try again.", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.Crossfade(following, label = "fb") { f -> if (f) VerifiedBadge(20.dp, gold = rememberIsGold(uid)) else Icon(Icons.Filled.Add, "Follow", tint = Color.White, modifier = Modifier.size(15.dp)) }
            }
        }
    }
    if (show) UserProfileFullDialog(uid, fallbackName, onClose = { show = false })
}
