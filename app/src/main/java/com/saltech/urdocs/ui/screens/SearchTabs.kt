package com.saltech.urdocs.ui.screens

import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

private val SrGrey = Color(0xFF9AA0A8)
private val SrNavy = Color(0xFF0C1528)

@Composable
internal fun SearchTabRow(tab: Int, onTab: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        listOf("Top", "Users", "Videos", "Photos", "Places", "Hashtags").forEachIndexed { i, t ->
            Column(Modifier.width(IntrinsicSize.Max).clickable { onTab(i) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(t, color = if (tab == i) Color.White else SrGrey, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, modifier = Modifier.padding(vertical = 8.dp))
                Box(Modifier.fillMaxWidth().height(2.dp).background(if (tab == i) Color.White else Color.Transparent))
            }
        }
    }
}

private fun short(n: Int) = if (n >= 1000) String.format("%.1fK", n / 1000.0) else "$n"

@Composable
internal fun SearchResults(tab: Int, q: String, posts: List<JobPost>?, users: List<DocumentSnapshot>, tick: Int, onRefresh: () -> Unit, onPick: (JobPost) -> Unit, onUser: (String, String) -> Unit, onQuery: (String) -> Unit) {
    var vids by remember { mutableStateOf<List<DocumentSnapshot>>(emptyList()) }
    var open by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var place by remember(q) { mutableStateOf("") }
    LaunchedEffect(tick) {
        FirebaseFirestore.getInstance().collection("test_ads").get().addOnSuccessListener { r ->
            val min = System.currentTimeMillis() - 20L * 24 * 3600000
            vids = r.documents.filter { (it.getTimestamp("createdAt")?.toDate()?.time ?: Long.MAX_VALUE) > min && (it.getString("status") ?: "approved") == "approved" }
        }
    }
    val toks = q.lowercase().split(" ").filter { it.isNotBlank() }
    fun match(s: String) = toks.all { s.lowercase().contains(it) }
    fun text(p: JobPost) = p.title + " " + p.nick + " " + p.loc + " " + p.body
    val all = posts ?: emptyList()
    val res = all.filter { match(text(it)) }
    val acc = users.filter { match(it.getString("nick") ?: "") && it.getString("status") != "disabled" }.take(20)
    val vres = vids.filter { match((it.getString("name") ?: "") + " " + (it.getString("text") ?: "")) }

    @Composable fun none(empty: Boolean) { if (empty) Text(if (posts == null) "Searching..." else "No results found", color = SrGrey, modifier = Modifier.padding(vertical = 16.dp)) }
    @Composable fun accounts(follow: Boolean) { acc.forEach { u -> key(u.id) { UserRow(u, all.count { it.ownerUid == u.id }, follow, onUser) } } }
    @Composable fun postList(l: List<JobPost>) {
        l.forEach { p ->
            Column(Modifier.fillMaxWidth().clickable { onPick(p) }.padding(vertical = 10.dp)) {
                Text(if (p.loc.isBlank()) p.title else p.title + " • " + p.loc, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(p.nick + " • Expires in " + p.daysLeft + " days", color = SrGrey, fontSize = 12.sp)
            }
        }
    }
    @Composable fun row(icon: @Composable () -> Unit, title: String, sub: String, arrow: Boolean, click: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable { click() }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(SrNavy), contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 16.sp, maxLines = 1)
                Text(sub, color = SrGrey, fontSize = 12.sp)
            }
            if (arrow) Icon(Icons.Filled.KeyboardArrowRight, null, tint = SrGrey)
        }
        Divider(thickness = 1.dp, color = Color(0xFF1E2229))
    }

    Spacer(Modifier.height(8.dp))
    when (tab) {
        0 -> {
            Text("You may like", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("⟳ Refresh", color = Color(0xFF3B82F6), fontSize = 13.sp, modifier = Modifier.clickable { onRefresh() }.padding(vertical = 8.dp))
            accounts(false); postList(res); none(acc.isEmpty() && res.isEmpty())
        }
        1 -> { accounts(true); none(acc.isEmpty()) }
        2 -> {
            vres.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { v ->
                        val thumb = (v.getString("video") ?: "").replace("/upload/", "/upload/so_1/").substringBeforeLast(".") + ".jpg"
                        val at = v.getTimestamp("createdAt")?.toDate()?.time
                        val days = if (at == null) "" else " • " + ((System.currentTimeMillis() - at) / 86400000).let { if (it < 1) "today" else "$it days ago" }
                        Column(Modifier.weight(1f).clickable { open = v }) {
                            coil.compose.AsyncImage(model = thumb, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp)).background(SrNavy))
                            Text(v.getString("text")?.ifBlank { null } ?: v.getString("name") ?: "", color = Color.White, fontSize = 14.sp, maxLines = 2, modifier = Modifier.padding(top = 6.dp))
                            Text("${v.getLong("views") ?: 0} views$days", color = SrGrey, fontSize = 12.sp)
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            none(vres.isEmpty())
        }
        3 -> {
            val ph = res.filter { it.imageUrl.isNotBlank() }
            ph.chunked(3).forEach { r ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    r.forEach { p -> PhotoWithViews(p.imageUrl, modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(8.dp)).clickable { onPick(p) }) }
                    repeat(3 - r.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            none(ph.isEmpty())
        }
        4 -> {
            if (place.isEmpty()) {
                val places = res.filter { it.loc.isNotBlank() }.groupBy { it.loc.trim() }
                val km = rememberKm(places.keys.toList())
                places.entries.sortedBy { km[it.key] ?: Float.MAX_VALUE }.forEach { (loc, l) -> row({ Icon(Icons.Filled.LocationOn, null, tint = Color(0xFF3B82F6)) }, loc, "${l.size} posts" + (km[loc]?.let { " • " + String.format("%.1f km", it) } ?: ""), true) { place = loc } }
                none(places.isEmpty())
            } else {
                Text("← $place", color = Color(0xFF3B82F6), modifier = Modifier.clickable { place = "" }.padding(vertical = 8.dp))
                postList(res.filter { it.loc.trim() == place })
            }
        }
        else -> {
            val rx = Regex("#[\\p{L}\\p{N}_]+")
            val key = q.removePrefix("#").lowercase()
            val src = all.map { text(it) } + vids.map { it.getString("text") ?: "" }
            val tags = src.flatMap { t -> val tg = rx.findAll(t).map { it.value.lowercase() }.toSet(); tg.filter { it.contains(key) || match(t) } }
                .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(30)
            tags.forEach { e -> row({ Text("#", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }, e.key, "${e.value} posts", false) { onQuery(e.key) } }
            none(tags.isEmpty())
        }
    }
    open?.let { AdVideoPlayer(it) { open = null } }
}

@Composable
private fun UserRow(u: DocumentSnapshot, count: Int, follow: Boolean, onUser: (String, String) -> Unit) {
    val ctx = LocalContext.current
    val name = u.getString("nick") ?: ""
    val me = JobSocial.uid()
    val ref = FirebaseFirestore.getInstance().collection("users").document(u.id).collection("followers")
    var followers by remember { mutableStateOf(0) }
    var following by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    LaunchedEffect(u.id) { ref.get().addOnSuccessListener { s -> followers = s.size(); following = s.documents.any { it.id == me } } }
    fun toggle() {
        if (me == null) { android.widget.Toast.makeText(ctx, "Log in to follow", android.widget.Toast.LENGTH_SHORT).show(); return }
        if (busy) return
        busy = true
        val was = following
        val task = if (was) ref.document(me).delete() else ref.document(me).set(mapOf("at" to System.currentTimeMillis()))
        task.addOnSuccessListener {
            busy = false; following = !was; followers = (followers + if (was) -1 else 1).coerceAtLeast(0)
            if (was) UserActivity.remove("following", u.id) else UserActivity.add("following", u.id, "")
            FollowMirror.set(u.id, !was)
        }.addOnFailureListener { busy = false; android.widget.Toast.makeText(ctx, "Couldn't update follow. Try again.", android.widget.Toast.LENGTH_SHORT).show() }
    }
    Row(Modifier.fillMaxWidth().clickable { onUser(u.id, name) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        val photo = u.getString("photo") ?: ""
        val bmp = remember(photo) { runCatching { val b = android.util.Base64.decode(photo.substringAfter("base64,"), android.util.Base64.DEFAULT); android.graphics.BitmapFactory.decodeByteArray(b, 0, b.size)?.asImageBitmap() }.getOrNull() }
        Box(Modifier.size(48.dp).clip(CircleShape).background(SrNavy), contentAlignment = Alignment.Center) {
            Text(name.take(2), color = Color.White)
            if (photo.startsWith("http")) coil.compose.AsyncImage(model = photo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else if (bmp != null) Image(bmp, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, color = Color.White, fontSize = 16.sp, maxLines = 1)
                if (BadgeUtil.on(u)) { Spacer(Modifier.width(6.dp)); VerifiedBadge(16.dp, gold = rememberIsGold(u.id)) }
            }
            Text("${short(followers)} followers • $count posts", color = SrGrey, fontSize = 12.sp)
        }
        if (follow) {
            if (u.id != me) Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF0C2146)).border(1.dp, Color(0xFF2F5FB0), RoundedCornerShape(50)).clickable { toggle() }.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(if (following) "Following" else "Follow", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        } else Box {
            Icon(Icons.Filled.MoreVert, "More", tint = Color.White, modifier = Modifier.clickable { menu = true }.padding(8.dp))
            DropdownMenu(menu, { menu = false }) {
                DropdownMenuItem(text = { Text("View profile") }, onClick = { menu = false; onUser(u.id, name) })
                DropdownMenuItem(text = { Text("Share profile") }, onClick = {
                    menu = false
                    ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "https://ur-biores-e6db4.web.app/u/" + u.id), "Share profile"))
                })
            }
        }
    }
}

@android.annotation.SuppressLint("MissingPermission")
@Composable
private fun rememberKm(places: List<String>): Map<String, Float> {
    val ctx = LocalContext.current
    val perm = android.Manifest.permission.ACCESS_COARSE_LOCATION
    var ok by remember { mutableStateOf(ctx.checkSelfPermission(perm) == android.content.pm.PackageManager.PERMISSION_GRANTED) }
    val ask = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { ok = it }
    var me by remember { mutableStateOf<android.location.Location?>(null) }
    var km by remember { mutableStateOf(mapOf<String, Float>()) }
    LaunchedEffect(Unit) { if (!ok) ask.launch(perm) }
    DisposableEffect(ok) {
        val lm = ctx.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        val listener = object : android.location.LocationListener {
            override fun onLocationChanged(l: android.location.Location) { me = l }
            override fun onStatusChanged(p: String?, st: Int, e: android.os.Bundle?) {}
            override fun onProviderEnabled(p: String) {}
            override fun onProviderDisabled(p: String) {}
        }
        if (ok) runCatching {
            me = lm.getProviders(true).mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }.maxByOrNull { it.time }
            lm.requestSingleUpdate(android.location.LocationManager.NETWORK_PROVIDER, listener, android.os.Looper.getMainLooper())
        }
        onDispose { runCatching { lm.removeUpdates(listener) } }
    }
    LaunchedEffect(me, places) {
        val here = me ?: return@LaunchedEffect
        km = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val g = android.location.Geocoder(ctx)
            places.take(30).mapNotNull { p ->
                runCatching {
                    g.getFromLocationName("$p, Philippines", 1)?.firstOrNull()?.let { a ->
                        val r = FloatArray(1)
                        android.location.Location.distanceBetween(here.latitude, here.longitude, a.latitude, a.longitude, r)
                        p to r[0] / 1000f
                    }
                }.getOrNull()
            }.toMap()
        }
    }
    return km
}
