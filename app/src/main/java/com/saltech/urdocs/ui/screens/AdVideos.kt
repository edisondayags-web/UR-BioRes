package com.saltech.urdocs.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

@Composable
internal fun AdVideosSection(uid: String) {
    var list by remember(uid) { mutableStateOf<List<DocumentSnapshot>?>(null) }
    var open by remember { mutableStateOf<DocumentSnapshot?>(null) }
    LaunchedEffect(uid) {
        FirebaseFirestore.getInstance().collection("test_ads").whereEqualTo("ownerUid", uid).get()
            .addOnSuccessListener { r ->
                val min = System.currentTimeMillis() - 20L * 24 * 3600000
                list = r.documents.filter { (it.getTimestamp("createdAt")?.toDate()?.time ?: Long.MAX_VALUE) > min && (it.getString("status") ?: "approved") == "approved" }
            }
            .addOnFailureListener { list = emptyList() }
    }
    val l = list
    if (l == null || l.isEmpty()) Text(if (l == null) "Loading..." else "No videos yet.", color = Color(0xFF8FA3CC), fontSize = 12.sp, modifier = Modifier.padding(20.dp))
    else Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        l.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { v ->
                    val thumb = (v.getString("video") ?: "").replace("/upload/", "/upload/so_1/").substringBeforeLast(".") + ".jpg"
                    Box(Modifier.weight(1f).aspectRatio(0.75f).background(Color(0xFF0A1D4A)).clickable { open = v }) {
                        coil.compose.AsyncImage(model = thumb, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        Text("\u25B7 ${v.getLong("views") ?: 0}", color = Color.White, fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomStart).padding(6.dp))
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    open?.let { AdVideoPlayer(it) { open = null } }
}

@Composable
internal fun AdVideoPlayer(doc: DocumentSnapshot, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val ctx = LocalContext.current
        val id = "ad_" + doc.id
        val owner = doc.getString("ownerUid") ?: ""
        val name = doc.getString("name") ?: ""
        var liked by remember { mutableStateOf(false) }
        var fav by remember { mutableStateOf(false) }
        var likes by remember { mutableStateOf(0) }
        var shares by remember { mutableStateOf(0) }
        var comments by remember { mutableStateOf(false) }
        val cs = remember { JobCommentsState() }
        LaunchedEffect(doc.id) { if (owner != JobSocial.uid()) doc.reference.update("views", com.google.firebase.firestore.FieldValue.increment(1)) }
        LaunchedEffect(id) {
            JobSocial.loadLikes(id) { n, mine -> likes = n; liked = mine }
            JobSocial.loadShares(id) { shares = it }
            JobSocial.loadComments(id) { cs.setAll(it) }
            UserActivity.has("favorites", id) { fav = it }
        }
        fun login() = android.widget.Toast.makeText(ctx, "Please log in with Google first", android.widget.Toast.LENGTH_SHORT).show()
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { c -> android.widget.VideoView(c).apply {
                    setOnPreparedListener { it.isLooping = true; start() }
                    setVideoURI(Uri.parse(doc.getString("video") ?: ""))
                } },
                modifier = Modifier.align(Alignment.Center).fillMaxWidth())
            Column(Modifier.align(Alignment.BottomEnd).padding(end = 4.dp, bottom = 80.dp).width(64.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (owner != JobSocial.uid()) FeedOwnerAvatar(owner, name)
                FeedAction(Icons.Filled.Favorite, if (likes > 0) "$likes" else "Like", if (liked) Color(0xFFFF3040) else Color.White, index = 0) {
                    if (JobSocial.uid() == null) login() else {
                        liked = !liked
                        likes = (likes + if (liked) 1 else -1).coerceAtLeast(0)
                        JobSocial.setLike(id, owner, name, liked)
                        if (liked) UserActivity.add("liked", id, name, name) else UserActivity.remove("liked", id)
                    }
                }
                FeedAction(TikBubble, if (cs.total() > 0) "${cs.total()}" else "Comment", index = 1) { comments = true }
                if (comments) JobCommentSheet(cs, id, owner, name) { comments = false }
                FeedAction(TikShare, if (shares > 0) "$shares" else "Share", index = 2) {
                    ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, doc.getString("link") ?: ""), "Share"))
                    if (JobSocial.uid() != null) JobSocial.addShare(id) { JobSocial.loadShares(id) { shares = it } }
                }
                FeedAction(Icons.Filled.Bookmark, "Favorite", if (fav) Color(0xFFFFC107) else Color.White, index = 3) {
                    if (JobSocial.uid() == null) login() else {
                        fav = !fav
                        if (fav) UserActivity.add("favorites", id, name, name) else UserActivity.remove("favorites", id)
                    }
                }
            }
            Column(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 80.dp, bottom = 40.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name + " ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (doc.getBoolean("verified") == true) VerifiedBadge(18.dp, gold = rememberIsGold(owner))
                }
                Text(doc.getString("text") ?: "", color = Color.White)
                var founder by remember { mutableStateOf(false) }
                LaunchedEffect(owner) {
                    FirebaseFirestore.getInstance().collection("test_ads").document("ad1").get()
                        .addOnSuccessListener { founder = owner.isNotBlank() && it.getString("ownerUid") == owner }
                }
                if (founder) androidx.compose.material3.Button({
                    doc.reference.update("clicks", com.google.firebase.firestore.FieldValue.increment(1))
                    doc.getString("link")?.let { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) } }
                }, Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFFE2C55), contentColor = Color.White)) {
                    Text(doc.getString("button") ?: "Learn more")
                }
            }
        }
    }
}
