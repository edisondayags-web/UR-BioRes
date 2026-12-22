package com.saltech.urdocs.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore

private data class FgRow(val id: String, val name: String, val user: String, val photo: ImageBitmap?, val badge: Boolean, val at: Long)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UrFollowingScreen(uid: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val me = JobSocial.uid()
    val rows = remember { mutableStateListOf<FgRow>() }
    val following = remember { mutableStateListOf<String>() }
    val blocked = remember { mutableStateListOf<String>() }
    var total by remember { mutableStateOf(-1) }
    var tab by remember { mutableStateOf(0) }
    var q by remember { mutableStateOf("") }
    var byName by remember { mutableStateOf(false) }
    var reload by remember { mutableStateOf(0) }
    var top by remember { mutableStateOf(false) }
    LaunchedEffect(uid, reload) {
        val db = FirebaseFirestore.getInstance()
        rows.clear(); total = -1
        if (me != null) {
            db.collection("users").document(me).collection("following").get().addOnSuccessListener { sn -> following.clear(); following.addAll(sn.documents.map { it.id }) }
            db.collection("users").document(me).collection("blocked").get().addOnSuccessListener { sn -> blocked.clear(); blocked.addAll(sn.documents.map { it.id }) }
        }
        db.collection("users").document(uid).collection("following").get()
            .addOnSuccessListener { sn ->
                total = sn.size()
                sn.documents.sortedByDescending { it.atMillis() ?: 0L }.take(100).forEach { f ->
                    db.collection("users").document(f.id).get().addOnSuccessListener { u ->
                        val ph = try {
                            val by = Base64.decode(u.getString("photo") ?: "", Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(by, 0, by.size)?.asImageBitmap()
                        } catch (_: Exception) { null }
                        rows.add(FgRow(f.id, u.getString("nick") ?: u.getString("name") ?: "User", (u.getString("username") ?: "").removePrefix("@"), ph, BadgeUtil.on(u), f.atMillis() ?: 0L))
                    }
                }
            }
            .addOnFailureListener { total = 0; Toast.makeText(ctx, "Hindi ma-load", Toast.LENGTH_SHORT).show() }
    }
    fun follow(r: FgRow) {
        val m = me ?: return
        following.add(r.id)
        FirebaseFirestore.getInstance().collection("users").document(r.id).collection("followers").document(m)
            .set(hashMapOf<String, Any>("at" to System.currentTimeMillis()))
            .addOnSuccessListener { UserActivity.add("following", r.id, r.name); FollowMirror.set(r.id, true) }
            .addOnFailureListener { following.remove(r.id); Toast.makeText(ctx, "Failed, try again", Toast.LENGTH_SHORT).show() }
    }
    fun unfollow(r: FgRow) {
        val m = me ?: return
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(r.id).collection("followers").document(m).delete()
        UserActivity.remove("following", r.id)
        FollowMirror.set(r.id, false)
        following.remove(r.id)
        if (m == uid) { rows.removeAll { it.id == r.id }; total = (total - 1).coerceAtLeast(0) }
    }
    fun toggleBlock(r: FgRow) {
        val m = me ?: return
        val ref = FirebaseFirestore.getInstance().collection("users").document(m).collection("blocked").document(r.id)
        if (r.id in blocked) { blocked.remove(r.id); ref.delete() }
        else { blocked.add(r.id); ref.set(hashMapOf<String, Any>("at" to com.google.firebase.Timestamp.now())) }
    }
    val grad = Brush.horizontalGradient(listOf(Color(0xFF1D8BFF), Color(0xFFD01CE8)))
    val line = Color(0xFF16264A)
    val soft = Color(0xFF6F8FC7)
    val logo = remember { ctx.resources.getIdentifier("st_logo", "drawable", ctx.packageName) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF020A20))) {
            if (logo != 0) Image(painterResource(logo), null, Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 6.dp).size(108.dp))
            Column(Modifier.fillMaxSize().padding(horizontal = 13.dp)) {
                Box(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.size(33.dp).clip(CircleShape).border(1.dp, Color(0xFF2A55A0), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.KeyboardArrowLeft, "Back", tint = Color.White)
                    }
                    Column(Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Following", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        
                        Spacer(Modifier.height(6.dp))
                        Text(if (total < 0) "Loading..." else total.toString() + (if (me == uid) " accounts you follow" else " accounts followed"), color = soft, fontSize = 13.sp)
                    }
                    Box(Modifier.align(Alignment.TopEnd)) {
                        Box(Modifier.size(33.dp).clip(CircleShape).border(1.dp, line, CircleShape).clickable { top = true }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.MoreVert, "Menu", tint = Color.White)
                        }
                        DropdownMenu(expanded = top, onDismissRequest = { top = false }) {
                            DropdownMenuItem(text = { Text("Refresh") }, onClick = { top = false; reload++ })
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                val box = RoundedCornerShape(14.dp)
                Row(Modifier.fillMaxWidth().height(41.dp).clip(box).background(Color(0xFF07122E)).border(1.dp, line, box).padding(start = 12.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Search, null, tint = soft, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (q.isEmpty()) Text("Search following...", color = soft, fontSize = 14.sp)
                        BasicTextField(q, { q = it }, singleLine = true, textStyle = TextStyle(color = Color.White, fontSize = 14.sp), cursorBrush = SolidColor(Color.White), modifier = Modifier.fillMaxWidth())
                    }
                    Box(Modifier.size(43.dp, 28.dp).clip(RoundedCornerShape(10.dp)).background(grad).clickable {
                        byName = !byName
                        Toast.makeText(ctx, if (byName) "Sorted by name" else "Sorted by newest", Toast.LENGTH_SHORT).show()
                    }, contentAlignment = Alignment.Center) { Icon(Icons.Filled.Menu, "Filter", tint = Color.White, modifier = Modifier.size(17.dp)) }
                }
                Row(Modifier.padding(top = 17.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "People", "Companies", "Job Pages").forEachIndexed { i, n ->
                        val bg = if (tab == i) Modifier.background(grad, CircleShape) else Modifier.border(1.dp, line, CircleShape)
                        Box(Modifier.height(29.dp).clip(CircleShape).then(bg).clickable { tab = i }.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(if (i == 0) n + "  " + rows.size else n, color = if (tab == i) Color.White else soft, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(line))
                val week = System.currentTimeMillis() - 7L * 86400000L
                val found = rows.filter { (q.isBlank() || it.name.contains(q.trim(), true) || it.user.contains(q.trim().removePrefix("@"), true)) && tab < 2 }
                val list = if (byName && tab != 2) found.sortedBy { it.name.lowercase() } else found.sortedByDescending { it.at }
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 10.dp)) {
                    if (list.isEmpty() && total >= 0) item { Text("Nothing here yet", color = soft, fontSize = 13.sp, modifier = Modifier.padding(16.dp)) }
                    items(list, key = { it.id }) { r ->
                        var menu by remember { mutableStateOf(false) }
                        val card = RoundedCornerShape(0.dp)
                        Row(Modifier.fillMaxWidth().clip(card).background(Color(0xCC050F2A)).border(1.dp, line, card)
                            .combinedClickable(onClick = {}, onLongClick = { if (me == uid) menu = true })
                            .padding(horizontal = 12.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp)) {
                                Box(Modifier.fillMaxSize().clip(CircleShape).background(grad), contentAlignment = Alignment.Center) {
                                    val info by rememberProfile(r.id)
                                    val pic = info?.photo ?: r.photo
                                    if (pic != null) Image(pic, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    else Text(r.name.take(2).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                
                                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                    DropdownMenuItem(text = { Text(if (r.id in blocked) "Unblock" else "Block") }, onClick = { menu = false; toggleBlock(r) })
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(r.name, color = Color.White, fontSize = 15.sp, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                                    if (r.badge) { Spacer(Modifier.width(5.dp)); VerifiedBadge(14.dp, gold = rememberIsGold(r.id)) }
                                }
                                if (r.user.isNotBlank()) Text("@" + r.user, color = soft, fontSize = 13.sp, maxLines = 1)
                                if (r.id in blocked) Text("Blocked", color = Color(0xFFFFB4B4), fontSize = 11.sp)
                            }
                            if (me != null && r.id != me) {
                                var act by remember { mutableStateOf(false) }
                                val done = r.id in following
                                Box(Modifier.size(94.dp, 31.dp).clip(CircleShape).border(1.dp, grad, CircleShape).clickable { if (done) act = true else follow(r) }, contentAlignment = Alignment.Center) {
                                    Text(if (done) "Following" else "Follow", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                Box {
                                    Icon(Icons.Filled.MoreVert, "Menu", tint = soft, modifier = Modifier.size(30.dp).clickable { act = true }.padding(5.dp))
                                    DropdownMenu(expanded = act, onDismissRequest = { act = false }) {
                                        if (done) DropdownMenuItem(text = { Text("Unfollow") }, onClick = { act = false; unfollow(r) })
                                        DropdownMenuItem(text = { Text(if (r.id in blocked) "Unblock" else "Block") }, onClick = { act = false; toggleBlock(r) })
                                    }
                                }
                            }
                        }
                    }
                    if (false) item {
                        Column(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(Modifier.width(90.dp).height(1.dp).background(grad))
                                Box(Modifier.size(4.dp).background(Color(0xFF6F6FFF), CircleShape))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("You're all caught up", color = soft, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

internal fun com.google.firebase.firestore.DocumentSnapshot.atMillis(): Long? =
    when (val v = get("at")) {
        is com.google.firebase.Timestamp -> v.toDate().time
        is Number -> v.toLong()
        else -> null
    }
