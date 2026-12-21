package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore

private data class LkRow(val id: String, val title: String, val at: Long, val body: String = "", val loc: String = "", val owner: String = "", val nick: String = "", val expires: Long = 0L)

@Composable
fun UrLikesScreen(uid: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val rows = remember { mutableStateListOf<LkRow>() }
    var loading by remember { mutableStateOf(true) }
    var tab by remember { mutableStateOf(0) }
    var oldest by remember { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var topMenu by remember { mutableStateOf(false) }
    var reload by remember { mutableStateOf(0) }
    var view by remember { mutableStateOf<LkRow?>(null) }
    LaunchedEffect(uid, reload) {
        val db = FirebaseFirestore.getInstance()
        rows.clear(); loading = true
        db.collection("users").document(uid).collection("liked").get().addOnCompleteListener { t ->
            loading = false
            if (t.isSuccessful) t.result?.documents?.forEach { d ->
                val base = LkRow(d.id, d.getString("title") ?: "Post", d.getLong("at") ?: 0L, nick = d.getString("sub") ?: "")
                rows.add(base)
                db.collection("jobs").document(d.id).get().addOnSuccessListener { j ->
                    val i = rows.indexOfFirst { it.id == d.id }
                    if (i >= 0 && j.exists()) rows[i] = base.copy(body = j.getString("body") ?: "", loc = j.getString("location") ?: "", owner = j.getString("ownerUid") ?: "", nick = j.getString("nick") ?: base.nick, expires = j.getTimestamp("expiresAt")?.toDate()?.time ?: 0L)
                }
            }
        }
    }
    val grad = Brush.horizontalGradient(listOf(Color(0xFF1D7BFF), Color(0xFFE01C9A)))
    val line = Color(0xFF16264A)
    val soft = Color(0xFF7F9CD0)
    val blue = Color(0xFF3D8BFF)
    val logo = remember { ctx.resources.getIdentifier("st_logo", "drawable", ctx.packageName) }
    val now = System.currentTimeMillis()
    val week = rows.count { it.at >= now - 7L * 86400000L }
    val found = rows.filter { r -> val text = r.title + " " + r.body; when (tab) { 1 -> text.contains("welder", true); 2 -> text.contains("hiring", true); 3 -> false; else -> true } }
    val list = if (oldest) found.sortedBy { it.at } else found.sortedByDescending { it.at }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(Color(0xFF020A20)).padding(horizontal = 9.dp)) {
            Box(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Box(Modifier.size(33.dp).clip(CircleShape).border(1.dp, Color(0xFF2A55A0), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.KeyboardArrowLeft, "Back", tint = Color.White)
                }
                Column(Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Likes", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.width(32.dp).height(2.dp).background(grad))
                }
                Box(Modifier.align(Alignment.TopEnd)) {
                    Box(Modifier.size(33.dp).clip(CircleShape).border(1.dp, line, CircleShape).clickable { topMenu = true }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.MoreVert, "Menu", tint = Color.White)
                    }
                    DropdownMenu(expanded = topMenu, onDismissRequest = { topMenu = false }) {
                        DropdownMenuItem(text = { Text("Refresh") }, onClick = { topMenu = false; reload++ })
                    }
                }
            }
            val hero = RoundedCornerShape(16.dp)
            Box(Modifier.fillMaxWidth().height(150.dp).clip(hero).background(Color(0xFF07103A)).border(1.dp, grad, hero)) {
                if (logo != 0) Image(painterResource(logo), null, Modifier.align(Alignment.TopEnd).size(145.dp).alpha(0.28f))
                Row(Modifier.fillMaxSize().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(74.dp).border(2.dp, grad, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Favorite, null, tint = Color(0xFFD83CE0), modifier = Modifier.size(42.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("TOTAL LIKES", color = blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(rows.size.toString(), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                            Text(" liked posts", color = Color(0xFFB8C4E8), fontSize = 17.sp, modifier = Modifier.padding(bottom = 4.dp))
                        }
                        Text("Jobs you have saved with a heart", color = soft, fontSize = 11.sp)
                        Row(Modifier.padding(vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf(Color(0xFF1D7BFF), Color(0xFF7A2CE8), Color(0xFFE01C7A)).forEach { Box(Modifier.width(56.dp).height(3.dp).background(it, CircleShape)) }
                        }
                        Text(week.toString() + " this week  •  " + (if (loading) "Loading..." else "Updated just now"), color = soft, fontSize = 10.sp)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Welder", "Hiring", "Nearby").forEachIndexed { i, n ->
                    val bg = if (tab == i) Modifier.background(grad, CircleShape) else Modifier.border(1.dp, line, CircleShape)
                    Box(Modifier.height(29.dp).clip(CircleShape).then(bg).clickable { tab = i }.padding(horizontal = 11.dp), contentAlignment = Alignment.Center) {
                        Text(if (i == 0) "♥ All" else n, color = if (tab == i) Color.White else soft, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Box {
                    Text(if (oldest) "Oldest ⌄" else "Recent ⌄", color = soft, fontSize = 11.sp, modifier = Modifier.clickable { sortMenu = true })
                    DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                        DropdownMenuItem(text = { Text("Recent") }, onClick = { oldest = false; sortMenu = false })
                        DropdownMenuItem(text = { Text("Oldest") }, onClick = { oldest = true; sortMenu = false })
                    }
                }
            }
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(list, key = { it.id }) { r ->
                    val info by rememberProfile(r.owner)
                    val card = RoundedCornerShape(13.dp)
                    Row(Modifier.fillMaxWidth().clip(card).background(Color(0xFF050F2E)).border(1.dp, line, card).clickable { view = r }.padding(10.dp)) {
                        Box(Modifier.size(57.dp).clip(RoundedCornerShape(9.dp)).background(grad), contentAlignment = Alignment.Center) {
                            val ph = info?.photo
                            if (ph != null) Image(ph, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            else Text(r.nick.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Row {
                                Text(r.title, color = blue, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                                if (r.at > 0) Text(android.text.format.DateUtils.getRelativeTimeSpanString(r.at, now, 60000L, android.text.format.DateUtils.FORMAT_ABBREV_RELATIVE).toString(), color = soft, fontSize = 10.sp)
                            }
                            Text(r.body, color = Color.White, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            val left = if (r.expires == 0L) "" else if (r.expires < now) "Expired" else ((r.expires - now) / 86400000L).toString() + "d left"
                            Text(listOf(r.loc, left).filter { it.isNotBlank() }.joinToString("  •  "), color = soft, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(Modifier.padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(26.dp).clip(CircleShape).background(grad)) {
                                    info?.photo?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                }
                                Column(Modifier.weight(1f).padding(start = 6.dp)) {
                                    Text(r.nick, color = Color.White, fontSize = 11.sp, maxLines = 1)
                                    val user = (info?.username ?: "").removePrefix("@")
                                    if (user.isNotBlank()) Text("@" + user, color = soft, fontSize = 9.sp, maxLines = 1)
                                }
                                Box(Modifier.size(34.dp).clip(CircleShape).border(1.dp, Color(0xFFE0366A), CircleShape).clickable {
                                    JobSocial.setLike(r.id, r.owner, r.title, false)
                                    UserActivity.remove("liked", r.id)
                                    rows.removeAll { it.id == r.id }
                                }, contentAlignment = Alignment.Center) { Icon(Icons.Filled.Favorite, "Unlike", tint = Color(0xFFFF3D6E), modifier = Modifier.size(19.dp)) }
                            }
                        }
                    }
                }
                if (!loading) item {
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Favorite, null, tint = blue, modifier = Modifier.size(26.dp))
                        Text(if (list.isEmpty()) "Nothing here yet" else "You have seen all your liked posts", color = soft, fontSize = 12.sp)
                        Text("Tap the heart on any job to save it here.", color = soft, fontSize = 11.sp)
                    }
                }
            }
        }
        view?.let { r -> AlertDialog(onDismissRequest = { view = null }, confirmButton = { TextButton({ view = null }) { Text("Close") } }, title = { Text(r.title) }, text = { Text(r.body) }) }
    }
}
