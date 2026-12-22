package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private data class MaRow(val key: String, val tab: Int, val jobId: String, val title: String, val sub: String, val text: String, val at: Long, val uid: String = "")

@Composable
fun IfmActivityTabs(onClose: () -> Unit, onOpen: (String) -> Unit) {
    val tabs = listOf("Viewed", "Shares", "Like", "Comment", "Apply")
    var tab by remember { mutableStateOf(0) }
    val rows = remember { mutableStateListOf<MaRow>() }
    var busy by remember { mutableStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    val states = tabs.map { rememberLazyListState() }
    fun change(key: String, f: (MaRow) -> MaRow) {
        val i = rows.indexOfFirst { it.key == key }
        if (i >= 0) rows[i] = f(rows[i])
    }
    LaunchedEffect(Unit) {
        val me = JobSocial.uid() ?: return@LaunchedEffect
        val db = FirebaseFirestore.getInstance()
        listOf(0 to "viewed", 1 to "shared", 4 to "applied").forEach { (t, col) ->
            busy++
            db.collection("users").document(me).collection(col).orderBy("at", Query.Direction.DESCENDING).limit(50).get().addOnCompleteListener { res ->
                if (!res.isSuccessful) failed = true
                else res.result?.documents?.forEach { d ->
                    val key = t.toString() + d.id
                    rows.add(MaRow(key, t, d.id, d.getString("title") ?: "Post", d.getString("sub") ?: "", "", d.atMillis() ?: 0L))
                    if (t == 4) db.collection("jobs").document(d.id).collection("applications").document(me).get().addOnSuccessListener { a ->
                        change(key) { it.copy(text = a.getString("status") ?: "pending") }
                    }
                }
                busy--
            }
        }
        busy++
        db.collection("jobs").whereEqualTo("ownerUid", me).get().addOnCompleteListener { jobs ->
            if (!jobs.isSuccessful) failed = true
            else jobs.result?.documents?.forEach { p ->
                listOf(2 to "likes", 3 to "comments").forEach { (t, col) ->
                    busy++
                    p.reference.collection(col).get().addOnCompleteListener { res ->
                        if (!res.isSuccessful) failed = true
                        else res.result?.documents?.forEach { d ->
                            val uid = d.getString("uid") ?: d.id
                            if (uid != me) {
                                val key = t.toString() + p.id + d.id
                                rows.add(MaRow(key, t, p.id, d.getString("name") ?: "User", p.getString("title") ?: "Post", d.getString("text") ?: "", d.getTimestamp("createdAt")?.toDate()?.time ?: 0L, uid))
                                if (d.getString("name") == null) db.collection("users").document(uid).get().addOnSuccessListener { u ->
                                    change(key) { it.copy(title = u.getString("nick") ?: u.getString("name") ?: "User") }
                                }
                            }
                        }
                        busy--
                    }
                }
            }
            busy--
        }
    }
    val ctx = LocalContext.current
    val logo = remember { ctx.resources.getIdentifier("st_logo", "drawable", ctx.packageName) }
    val grad = Brush.horizontalGradient(listOf(Color(0xFF1D5CFF), Color(0xFFB02CE8)))
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF020A20))) {
            if (logo != 0) Image(painterResource(logo), null, Modifier.align(Alignment.TopEnd).size(120.dp).alpha(0.22f), alignment = Alignment.TopCenter, contentScale = ContentScale.Fit)
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).border(1.dp, Color(0xFF1D3566), CircleShape).clip(CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Main Activity", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(listOf("Track your recent actions", "Shares", "Likes on your posts", "Comments on your posts", "Track your job applications")[tab], color = Color(0xFF7FA6E8), fontSize = 11.sp)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    tabs.forEachIndexed { i, n ->
                        val pill = if (tab == i) Modifier.background(grad, CircleShape) else Modifier
                        Box(Modifier.weight(1f).clip(CircleShape).then(pill).clickable { tab = i }.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                            Text(n, color = if (tab == i) Color.White else Color(0xFF7FA6E8), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
                val list = rows.filter { it.tab == tab }.sortedByDescending { it.at }
                val word = listOf("jobs viewed", "posts shared", "likes", "comments", "applications")[tab]
                Text(list.size.toString() + " " + word, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 0.dp))
                key(tab) {
                    LazyColumn(Modifier.fillMaxSize(), state = states[tab], contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        if (list.isEmpty()) item {
                            Text(if (busy > 0) "Loading..." else if (failed) "Couldn't load" else "Nothing here yet", color = Color(0xFF8FA3C7), modifier = Modifier.padding(16.dp))
                        }
                        items(list, key = { it.key }) { r ->
                            val shape = RoundedCornerShape(14.dp)
                            Column(Modifier.fillMaxWidth().clip(shape).background(Color(0xFF08122B)).border(1.dp, Color(0xFF16264A), shape).clickable { onOpen(r.jobId) }.padding(9.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(38.dp).background(grad, CircleShape), contentAlignment = Alignment.Center) {
                                        Text(r.title.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                                        val who by produceState(r.uid, r.key) {
                                            if (r.uid.isBlank()) FirebaseFirestore.getInstance().collection("jobs").document(r.jobId).get()
                                                .addOnSuccessListener { value = it.getString("ownerUid") ?: "" }
                                        }
                                        if (who.isNotBlank()) {
                                            val info by rememberProfile(who)
                                            info?.photo?.let { Image(it, null, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop) }
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(r.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        if (tab == 2) Text("liked your post", color = Color.White, fontSize = 12.sp)
                                        if (tab == 3) Text(r.text, color = Color.White, fontSize = 12.sp)
                                        if (r.sub.isNotBlank()) Text(r.sub, color = Color(0xFF7FA6E8), fontSize = 11.sp)
                                        if (r.at > 0) Text(android.text.format.DateUtils.getRelativeTimeSpanString(r.at).toString(), color = Color(0xFF5B7FC7), fontSize = 10.sp)
                                    }
                                }
                                if (tab == 4) {
                                    val step = when (r.text) { "hired" -> 2; "reviewed" -> 1; else -> 0 }
                                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        listOf("Applied", "Reviewed", "Hired").forEachIndexed { i, s ->
                                            Text((if (i <= step) "● " else "○ ") + s, color = if (i <= step) Color(0xFFFFB020) else Color(0xFF5B7FC7), fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
