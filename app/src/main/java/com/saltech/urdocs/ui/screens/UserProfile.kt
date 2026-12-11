package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.firebase.firestore.FirebaseFirestore

internal class UserInfo(val nick: String, val photo: ImageBitmap?, val bio: String, val coverB64: String = "", val username: String = "")

internal object ProfileCache {
    private val cache = HashMap<String, UserInfo>()
    private val pending = HashMap<String, MutableList<(UserInfo?) -> Unit>>()

    private val at = HashMap<String, Long>()

    fun peek(uid: String): UserInfo? = cache[uid]

    fun load(uid: String, onDone: (UserInfo?) -> Unit) {
        if (uid.isBlank()) { onDone(null); return }
        cache[uid]?.let { onDone(it); if (System.currentTimeMillis() - (at[uid] ?: 0L) < 30000L) return }
        val waiting = pending[uid]
        if (waiting != null) { waiting.add(onDone); return }
        pending[uid] = mutableListOf(onDone)
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { d ->
                var info: UserInfo? = null
                if (d.exists()) {
                    var bmp: ImageBitmap? = null
                    try {
                        val b64 = d.getString("photo") ?: ""
                        if (b64.isNotEmpty()) {
                            val bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
                            bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                        }
                    } catch (_: Exception) {}
                    info = UserInfo(d.getString("nick") ?: "", bmp, d.getString("bio") ?: "", d.getString("cover") ?: "", d.getString("username") ?: "")
                    cache[uid] = info
                    at[uid] = System.currentTimeMillis()
                }
                pending.remove(uid)?.forEach { it(info) }
            }
            .addOnFailureListener { pending.remove(uid)?.forEach { it(cache[uid]) } }
    }
}

@Composable
internal fun rememberProfile(uid: String): State<UserInfo?> =
    produceState<UserInfo?>(initialValue = ProfileCache.peek(uid), key1 = uid) {
        ProfileCache.load(uid) { value = it }
    }

@Composable
internal fun UserProfileDialog(uid: String, fallbackName: String, onClose: () -> Unit) {
    val info by rememberProfile(uid)
    val name = info?.nick?.takeIf { it.isNotBlank() } ?: fallbackName
    var posts by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    LaunchedEffect(uid) {
        FirebaseFirestore.getInstance().collection("jobs").whereEqualTo("ownerUid", uid).limit(20).get()
            .addOnSuccessListener { sn ->
                posts = sn.documents.map { d ->
                    (d.getString("title") ?: "Job post") to (d.getString("location") ?: d.getString("loc") ?: "")
                }
            }
            .addOnFailureListener { posts = emptyList() }
    }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0B1330)).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(96.dp).clip(CircleShape).background(Color(0xFF1E3A8A)),
                contentAlignment = Alignment.Center
            ) {
                val ph = info?.photo
                if (ph != null) Image(ph, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                else Text(name.take(2).uppercase(), color = Color(0xFFB5D4F4), fontSize = 32.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(14.dp))
            Text(name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            val bio = info?.bio ?: ""
            Text(
                if (bio.isNotBlank()) bio else "No bio yet.",
                color = Color(0xFFC9B3A0), fontSize = 14.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(Color(0x33FFFFFF)))
            Spacer(Modifier.height(10.dp))
            Text("Posts", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.Start))
            Spacer(Modifier.height(6.dp))
            val pl = posts
            Column(Modifier.fillMaxWidth().heightIn(max = 200.dp).verticalScroll(rememberScrollState())) {
                if (pl == null) {
                    Text("Loading...", color = Color(0xFFC9B3A0), fontSize = 13.sp)
                } else if (pl.isEmpty()) {
                    Text("No posts yet.", color = Color(0xFFC9B3A0), fontSize = 13.sp)
                } else {
                    pl.forEach { (t, l) ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(t, color = Color.White, fontSize = 14.sp, maxLines = 1)
                            if (l.isNotBlank()) Text(l, color = Color(0xFFC9B3A0), fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Close", color = Color(0xFF2E8BFF), fontSize = 15.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onClose() }.padding(8.dp))
        }
    }
}
