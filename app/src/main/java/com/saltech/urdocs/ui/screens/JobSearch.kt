package com.saltech.urdocs.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private val Dim = Color(0xFF8EA6D9)
private val Blue = Color(0xFF2E8BFF)

@Composable
internal fun JobSearchOverlay(onClose: () -> Unit, onPick: (JobPost) -> Unit, onAskAi: () -> Unit) {
    BackHandler { onClose() }
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("ur_prefs", android.content.Context.MODE_PRIVATE) }
    var hist by remember { mutableStateOf((prefs.getString("feed_search_history", "") ?: "").split("\n").filter { it.isNotBlank() }) }
    var q by remember { mutableStateOf("") }
    var asked by remember { mutableStateOf("") }
    var posts by remember { mutableStateOf<List<JobPost>?>(null) }
    var users by remember { mutableStateOf<List<DocumentSnapshot>>(emptyList()) }
    var tick by remember { mutableStateOf(0) }
    var more by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var hide by remember { mutableStateOf(prefs.getBoolean("hide_suggest", false)) }
    var profile by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(tick) {
        val db = FirebaseFirestore.getInstance()
        db.collection("jobs").whereGreaterThan("expiresAt", Timestamp.now())
            .orderBy("expiresAt", Query.Direction.DESCENDING).limit(200).get()
            .addOnSuccessListener { s -> val now = System.currentTimeMillis(); posts = s.documents.mapNotNull { docToPost(it, now) } }
            .addOnFailureListener { posts = emptyList() }
        db.collection("users").limit(500).get().addOnSuccessListener { users = it.documents }
    }

    val all = posts ?: emptyList()
    fun score(p: JobPost) = p.likeCount + p.commentCount + p.shareCount
    val trending = remember(posts) { all.filter { score(it) > 0 }.sortedByDescending { score(it) }.take(3).map { it.title }.toSet() }
    val likes = remember(posts, tick) { all.map { it.title }.distinct().shuffled().take(8) }
    val hint = if (hide) "" else likes.firstOrNull() ?: ""

    fun saveHist(l: List<String>) { hist = l; prefs.edit().putString("feed_search_history", l.joinToString("\n")).apply() }
    fun run(t: String) {
        val r = t.trim()
        if (r.isEmpty()) return
        q = r; asked = r
        saveHist((listOf(r) + hist.filter { !it.equals(r, true) }).take(8))
    }

    profile?.let { UserProfileFullDialog(it.first, it.second, onClose = { profile = null }) }

    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E)).clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { }) {
        Image(androidx.compose.ui.res.painterResource(com.saltech.urdocs.R.drawable.search_bg), null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.clickable { onClose() }.padding(8.dp))
                Box(Modifier.weight(1f).padding(horizontal = 6.dp).clip(RoundedCornerShape(21.dp)).background(Color(0xFF12171F)).border(1.dp, Color(0xFF2C333D), RoundedCornerShape(21.dp)).padding(horizontal = 14.dp, vertical = 11.dp)) {
                    BasicTextField(q, { q = it; asked = "" }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(color = Color.White, fontSize = 15.sp), cursorBrush = SolidColor(Blue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { run(q.ifBlank { hint }) }),
                        decorationBox = { inner -> if (q.isEmpty()) Text(hint.ifBlank { "Search" }, color = Color(0xFF8A94A6), fontSize = 15.sp, maxLines = 1); inner() })
                }
                Text("Search", color = Blue, fontSize = 15.sp, modifier = Modifier.clickable { run(q.ifBlank { hint }) }.padding(6.dp))
            }
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 90.dp)) {
                if (asked.isNotEmpty()) {
                    val toks = asked.lowercase().split(" ").filter { it.isNotBlank() }
                    fun match(s: String) = toks.all { s.lowercase().contains(it) }
                    val acc = users.filter { match(it.getString("nick") ?: "") && it.getString("status") != "disabled" }.take(20)
                    val res = all.filter { match(it.title + " " + it.nick + " " + it.loc + " " + it.body) }
                    if (acc.isNotEmpty()) Head("Accounts")
                    acc.forEach { u ->
                        val name = u.getString("nick") ?: ""
                        Row(Modifier.fillMaxWidth().clickable { profile = u.id to name }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Pic(u.getString("photo") ?: "", name)
                            Spacer(Modifier.width(12.dp))
                            Text(name, color = Color.White, fontSize = 16.sp)
                            if (BadgeUtil.on(u)) { Spacer(Modifier.width(6.dp)); VerifiedBadge(16.dp, gold = rememberIsGold(u.id)) }
                        }
                    }
                    if (res.isNotEmpty()) Head("Posts")
                    res.forEach { p ->
                        Column(Modifier.fillMaxWidth().clickable { onPick(p) }.padding(vertical = 10.dp)) {
                            Text(if (p.loc.isBlank()) p.title else p.title + " • " + p.loc, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(p.nick + " • Expires in " + p.daysLeft + " days", color = Dim, fontSize = 12.sp)
                        }
                    }
                    if (posts == null) Text("Searching...", color = Dim)
                    else if (acc.isEmpty() && res.isEmpty()) Text("No results found", color = Dim)
                } else {
                    hist.take(if (more) 8 else 3).forEach { h ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, null, tint = Dim, modifier = Modifier.size(20.dp))
                            Text(h, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f).clickable { run(h) }.padding(12.dp))
                            Icon(Icons.Outlined.Close, "Remove", tint = Dim, modifier = Modifier.clickable { saveHist(hist - h) }.padding(8.dp).size(18.dp))
                        }
                    }
                    if (!more && hist.size > 3) Text("See more", color = Dim, modifier = Modifier.align(Alignment.CenterHorizontally).clickable { more = true }.padding(10.dp))
                    Text(if (hide) "" else "You may like", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 10.dp))
                    androidx.compose.material3.Divider(Modifier.padding(horizontal = 12.dp), thickness = 1.dp, color = Color(0xFF2A2D33))
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!hide) Text("↻ Refresh", color = Dim, modifier = Modifier.clickable { tick++ }.padding(8.dp))
                        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                        Box {
                            Icon(Icons.Filled.MoreVert, "More", tint = Dim, modifier = Modifier.clickable { menu = true }.padding(8.dp))
                            DropdownMenu(menu, { menu = false }) {
                                DropdownMenuItem(text = { Text("Clear search history") }, onClick = { saveHist(emptyList()); menu = false })
                                DropdownMenuItem(text = { Text(if (hide) "Show suggestions" else "Hide suggestions") }, onClick = { hide = !hide; prefs.edit().putBoolean("hide_suggest", hide).apply(); menu = false })
                            }
                        }
                    }
                    if (!hide) likes.forEach { t ->
                        Column(Modifier.fillMaxWidth().clickable { run(t) }.padding(vertical = 10.dp)) {
                            Text("•  " + t, color = Color.White, fontSize = 15.sp, maxLines = 1)
                            if (t in trending) Text("    ↗ Trending", color = Color(0xFFFF6B6B), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(16.dp)
            .clip(RoundedCornerShape(50)).background(Color(0xFF0C0D10)).border(1.dp, Color(0xFF2A2D33), RoundedCornerShape(50))
            .clickable { onAskAi() }.padding(horizontal = 22.dp, vertical = 14.dp)) {
            Text("✦ Ask AI", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun Head(t: String) = Text(t, color = Blue, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))

@Composable
private fun Pic(photo: String, name: String) {
    val bmp = remember(photo) {
        runCatching {
            val b = android.util.Base64.decode(photo.substringAfter("base64,"), android.util.Base64.DEFAULT)
            android.graphics.BitmapFactory.decodeByteArray(b, 0, b.size)?.asImageBitmap()
        }.getOrNull()
    }
    Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF1A2160)), contentAlignment = Alignment.Center) {
        Text(name.take(1).uppercase(), color = Color.White)
        if (photo.startsWith("http")) coil.compose.AsyncImage(model = photo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else if (bmp != null) Image(bmp, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}
