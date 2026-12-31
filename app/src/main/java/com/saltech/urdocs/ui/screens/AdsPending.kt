package com.saltech.urdocs.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

private val Bg = Color(0xFF121317)
private val CardC = Color(0xFF26272C)
private val Gold = Color(0xFFFFB300)
private val Grey = Color(0xFF9A9CA8)
private val Line = Color(0xFF2E3340)

private fun status(d: DocumentSnapshot) = when (d.getString("status")) { "paused" -> "PAUSED"; "changes" -> "CHANGES"; else -> "WAITING" }
private fun views(d: DocumentSnapshot) = "${d.getLong("views") ?: 0} views"
private fun thumb(d: DocumentSnapshot) = (d.getString("video") ?: "").replace("/upload/", "/upload/so_1/").substringBeforeLast(".") + ".jpg"
private fun sent(d: DocumentSnapshot): String {
    val t = d.getTimestamp("createdAt")?.toDate() ?: return "Not set"
    val time = SimpleDateFormat("h:mm a", Locale.US).format(t)
    return when {
        android.text.format.DateUtils.isToday(t.time) -> "Today, $time"
        android.text.format.DateUtils.isToday(t.time + 86400000L) -> "Yesterday, $time"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(t) + " • $time"
    }
}

@Composable
private fun Logo(d: DocumentSnapshot, size: Dp) {
    Box(Modifier.size(size).clip(CircleShape).background(Color(0xFF7C6BD6)), contentAlignment = Alignment.Center) {
        Text((d.getString("name") ?: "?").take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        coil.compose.AsyncImage(model = d.getString("logo"), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Pill(text: String) {
    Text(text, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.border(1.dp, Gold, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 3.dp))
}

@Composable
private fun Info(icon: ImageVector, label: String, value: String, modifier: Modifier) {
    Row(modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Gold, modifier = Modifier.size(22.dp))
        Column(Modifier.padding(start = 10.dp)) {
            Text(label, color = Grey, fontSize = 11.sp)
            Text(value, color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun Act(icon: ImageVector, text: String, bg: Color, fg: Color, edge: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(10.dp)).background(bg)
        .border(1.dp, edge, RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
        Text("  $text", color = fg, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun rememberPendingAds(): List<DocumentSnapshot> {
    var list by remember { mutableStateOf<List<DocumentSnapshot>>(emptyList()) }
    DisposableEffect(Unit) {
        val reg = FirebaseFirestore.getInstance().collection("test_ads").whereIn("status", listOf("pending", "paused", "changes"))
            .addSnapshotListener { s, _ -> list = s?.documents ?: emptyList() }
        onDispose { reg.remove() }
    }
    return list
}

@Composable
internal fun AdsPendingTab() {
    val list = rememberPendingAds()
    var openId by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("PENDING ADS", color = Grey, fontFamily = FontFamily.Monospace, letterSpacing = 3.sp)
            Text("${list.size} pending", color = Grey)
        }
        if (list.isEmpty()) Text("No pending ads.", color = Grey)
        list.forEach { d ->
            Column(Modifier.fillMaxWidth().padding(start = 24.dp, bottom = 12.dp).clip(RoundedCornerShape(14.dp))
                .background(CardC).clickable { openId = d.id }) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Logo(d, 34.dp)
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(d.getString("name") ?: "No name", color = Color.White, fontSize = 15.sp, maxLines = 1, modifier = Modifier.weight(1f))
                            Pill(status(d))
                        }
                        Text(d.getString("text") ?: "", color = Grey, fontSize = 13.sp, maxLines = 1)
                        Text((d.getString("budget") ?: "₱499") + " • 24h TopView" + (d.getString("tag")?.let { " • $it" } ?: ""), color = Grey, fontSize = 12.sp)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = Grey)
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF222328)).padding(horizontal = 22.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Visibility, null, tint = Grey, modifier = Modifier.size(14.dp))
                    Text(" " + views(d), color = Color.White, fontSize = 11.sp)
                    Text("  |  " + sent(d), color = Grey, fontSize = 11.sp)
                }
            }
        }
    }
    list.firstOrNull { it.id == openId }?.let { AdReview(it) { openId = null } }
}

@Composable
private fun AdReview(d: DocumentSnapshot, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var play by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf(false) }
    var ask by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }
    fun set(data: Map<String, Any>) {
        d.reference.update(data).addOnFailureListener { Toast.makeText(ctx, "Failed: " + it.message, Toast.LENGTH_LONG).show() }
    }
    Dialog(onDismissRequest = onBack, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).border(1.dp, Line, CircleShape).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.ArrowBack, "Back", tint = Color.White)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Ad Review", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Check ad details and take action", color = Grey, fontSize = 12.sp)
                }
                Pill(if (status(d) == "WAITING") "PENDING" else status(d))
            }
            Spacer(Modifier.height(16.dp))
            Logo(d, 46.dp)
            Text(d.getString("name") ?: "No name", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("Sponsored • Business Ad", color = Grey, fontSize = 12.sp)
            Row(Modifier.padding(vertical = 10.dp).border(1.dp, Line, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .clickable { profile = true }.padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Visibility, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text("  View Profile", color = Color.White, fontSize = 13.sp)
            }
            Box(Modifier.fillMaxWidth().height(125.dp).clip(RoundedCornerShape(14.dp)).background(CardC).clickable { play = true }) {
                coil.compose.AsyncImage(model = thumb(d), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(Modifier.align(Alignment.Center).size(42.dp).border(1.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, "Play", tint = Color.White)
                }
                Text("\u25B7 Play Ads", color = Color.White, fontSize = 13.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                    .background(Color(0x99000000), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(views(d), color = Grey, fontSize = 12.sp)
                Text("Tap to preview", color = Color(0xFF5E606B), fontSize = 12.sp)
            }
            Column(Modifier.fillMaxWidth().border(1.dp, Line, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp)).background(Color(0xFF1B1F27))) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Info(Icons.Outlined.Campaign, "Ad Title", d.getString("text") ?: "", Modifier.weight(1f))
                    Text("Video Ad", color = Gold, fontSize = 11.sp, modifier = Modifier.padding(end = 10.dp))
                }
                HorizontalDivider(color = Line)
                Row {
                    Info(Icons.Outlined.AccountBalanceWallet, "Budget", d.getString("budget") ?: "₱499", Modifier.weight(1f))
                    Info(Icons.Outlined.Schedule, "Duration", "24 hours", Modifier.weight(1f))
                }
                HorizontalDivider(color = Line)
                Row {
                    Info(Icons.Outlined.Group, "Target Age", d.getString("age") ?: "18 - 65", Modifier.weight(1f))
                    Info(Icons.Outlined.Place, "Location", d.getString("location") ?: "Metro Manila", Modifier.weight(1f))
                }
                HorizontalDivider(color = Line)
                Row {
                    Info(Icons.Outlined.CalendarToday, "Submitted", sent(d), Modifier.weight(1f))
                    Info(Icons.Outlined.CheckCircle, "Payment", d.getString("payment") ?: "Test only (not paid)", Modifier.weight(1f))
                }
            }
            val dark = Color(0xFF1E2430)
            val red = Color(0xFFFF5252)
            Spacer(Modifier.height(8.dp))
            Act(Icons.Outlined.CheckCircle, "Approve Ad", Gold, Color.Black, Gold) { ask = "approved" }
            Act(Icons.Outlined.PlayCircle, "Play Ads", dark, Color.White, Line) { play = true }
            Act(Icons.Outlined.Person, "View Profile", dark, Color.White, Line) { profile = true }
            Act(Icons.Outlined.Edit, "Request Changes", dark, Color.White, Line) { ask = "changes" }
            Act(Icons.Outlined.Pause, "Pause Ad", dark, Color.White, Line) { ask = "paused" }
            Act(Icons.Outlined.Block, "Revoke / Reject Ad", Color(0xFF2A161A), red, red) { ask = "rejected" }
        }
        if (play) Dialog(onDismissRequest = { play = false }) {
            androidx.compose.ui.viewinterop.AndroidView(factory = { c -> android.widget.VideoView(c).apply {
                setOnPreparedListener { start() }
                setVideoURI(Uri.parse(d.getString("video") ?: ""))
            } }, modifier = Modifier.fillMaxWidth())
        }
        if (profile) UserProfileFullDialog(d.getString("ownerUid") ?: "", d.getString("name") ?: "", onClose = { profile = false })
        ask?.let { s ->
            AlertDialog(onDismissRequest = { ask = null },
                title = { Text(when (s) { "approved" -> "Approve this ad?"; "changes" -> "Request changes"; "paused" -> "Pause this ad?"; else -> "Reject this ad?" }) },
                text = { if (s == "changes") OutlinedTextField(note, { note = it }, label = { Text("What should be changed?") }) },
                confirmButton = { TextButton({
                    val data = mutableMapOf<String, Any>("status" to s)
                    if (s == "approved" && !d.contains("approvedAt")) { data["createdAt"] = FieldValue.serverTimestamp(); data["approvedAt"] = FieldValue.serverTimestamp() }
                    if (s == "changes") data["note"] = note
                    set(data)
                    ask = null
                }) { Text("Confirm") } },
                dismissButton = { TextButton({ ask = null }) { Text("Cancel") } })
        }
    }
}
