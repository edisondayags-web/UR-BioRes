package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

private val ExBg = Color(0xFF0B1226)
private val ExCard = Color(0xFF141C36)
private val ExDim = Color(0xFF8FA3CC)
private val ExBlue = Color(0xFF2E8BFF)

private class ExpRow(val id: String, val ownerUid: String, val title: String, val sub: String, val likes: Long, val comments: Long, val shares: Long)

private fun exPurgeOne(db: FirebaseFirestore, r: ExpRow, cb: (Boolean) -> Unit) {
    val jobRef = db.collection("jobs").document(r.id)
    val names = listOf("likes", "comments", "shares")
    val snaps = mutableMapOf<String, List<DocumentReference>>()
    var got = 0
    var bad = false
    fun finish() {
        val refs = names.flatMap { snaps[it] ?: emptyList() }
        val l = (snaps["likes"]?.size ?: 0).toLong()
        val c = (snaps["comments"]?.size ?: 0).toLong()
        val s = (snaps["shares"]?.size ?: 0).toLong()
        val chunks = refs.chunked(400)
        fun lastStep() {
            val b = db.batch()
            if (r.ownerUid.isNotBlank()) {
                b.set(
                    db.collection("users").document(r.ownerUid),
                    mapOf<String, Any>("deletedLikes" to FieldValue.increment(l), "deletedComments" to FieldValue.increment(c), "deletedShares" to FieldValue.increment(s)),
                    SetOptions.merge()
                )
            }
            if (r.ownerUid.isNotBlank()) {
                val adminUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                b.set(db.collection("notifications").document(), hashMapOf<String, Any>(
                    "toUid" to r.ownerUid, "fromUid" to adminUid, "fromName" to "Sal-Tech",
                    "type" to "expired", "jobId" to "",
                    "text" to ("Your post '" + r.title.take(40) + "' has expired. Post again.").take(120),
                    "read" to false, "createdAt" to FieldValue.serverTimestamp()
                ))
            }
            b.delete(jobRef)
            b.commit().addOnSuccessListener { cb(true) }.addOnFailureListener { cb(false) }
        }
        fun step(i: Int) {
            if (i >= chunks.size) { lastStep(); return }
            val b = db.batch()
            chunks[i].forEach { b.delete(it) }
            b.commit().addOnSuccessListener { step(i + 1) }.addOnFailureListener { cb(false) }
        }
        step(0)
    }
    names.forEach { n ->
        jobRef.collection(n).get()
            .addOnSuccessListener { sn ->
                snaps[n] = sn.documents.map { it.reference }
                got++
                if (got == 3) { if (bad) cb(false) else finish() }
            }
            .addOnFailureListener { bad = true; got++; if (got == 3) cb(false) }
    }
}

@Composable
fun ExpiredPostsDialog(onClose: () -> Unit) {
    val ctx = LocalContext.current
    var rows by remember { mutableStateOf<List<ExpRow>?>(null) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var selectMode by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun load() {
        FirebaseFirestore.getInstance().collection("jobs")
            .whereLessThan("expiresAt", Timestamp.now())
            .orderBy("expiresAt", Query.Direction.DESCENDING)
            .limit(100)
            .get()
            .addOnSuccessListener { snap ->
                val now = System.currentTimeMillis()
                rows = snap.documents.map { d ->
                    val exp = d.getTimestamp("expiresAt")?.toDate()?.time ?: now
                    val ago = ((now - exp) / 86400000L).coerceAtLeast(0L)
                    val nick = d.getString("nick") ?: d.getString("company") ?: "-"
                    ExpRow(d.id, d.getString("ownerUid") ?: "", d.getString("title") ?: "-",
                        nick + " \u2022 expired " + ago + " days ago",
                        d.getLong("likeCount") ?: 0L, d.getLong("commentCount") ?: 0L, d.getLong("shareCount") ?: 0L)
                }
            }
            .addOnFailureListener {
                rows = emptyList()
                Toast.makeText(ctx, "Could not load, check rules/login", Toast.LENGTH_LONG).show()
            }
    }
    LaunchedEffect(Unit) { load() }

    fun deleteNow() {
        val chosen = (rows ?: emptyList()).filter { it.id in selected }
        if (chosen.isEmpty()) return
        busy = true
        val db = FirebaseFirestore.getInstance()
        var left = chosen.size
        var bad = 0
        chosen.forEach { r ->
            exPurgeOne(db, r) { ok ->
                if (!ok) bad++
                left--
                if (left == 0) {
                    busy = false
                    selected = emptySet()
                    selectMode = false
                    Toast.makeText(ctx, if (bad == 0) "Deleted permanently" else "Failed for " + bad + " post(s), check rules", Toast.LENGTH_LONG).show()
                    load()
                }
            }
        }
    }

    val allSel = (rows?.isNotEmpty() == true) && selected.size == (rows?.size ?: 0)

    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(ExBg)) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(Modifier.padding(top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Expired posts (" + (rows?.size ?: 0) + ")", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (selectMode) Text(
                        if (allSel) "Unselect all" else "Select all", color = ExBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { selected = if (allSel) emptySet() else (rows ?: emptyList()).map { it.id }.toSet() }.padding(8.dp)
                    )
                    Box(Modifier.size(40.dp).clickable { selectMode = !selectMode; selected = emptySet() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Select", tint = if (selectMode) ExBlue else Color.White)
                    }
                    Box(Modifier.size(40.dp).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val rs = rows
                    if (rs == null) Text("Loading...", color = ExDim, fontSize = 13.sp)
                    else if (rs.isEmpty()) Text("No expired posts.", color = ExDim, fontSize = 13.sp)
                    else rs.forEach { r ->
                        val on = r.id in selected
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(ExCard)
                                .clickable(enabled = selectMode) { selected = if (on) selected - r.id else selected + r.id }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectMode) {
                                Box(
                                    Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).background(if (on) ExBlue else Color.Transparent)
                                        .border(1.5.dp, if (on) ExBlue else ExDim, RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) { if (on) Text("\u2713", color = Color.White, fontSize = 14.sp) }
                                Spacer(Modifier.width(10.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(r.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(r.sub, color = ExDim, fontSize = 12.sp)
                                Text(r.likes.toString() + " likes \u2022 " + r.comments + " comments \u2022 " + r.shares + " shares", color = ExDim, fontSize = 12.sp)
                            }
                        }
                    }
                }
                if (busy) {
                    Text("Deleting...", color = ExDim, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                } else if (selectMode && selected.isNotEmpty()) {
                    Box(
                        Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFC62828))
                            .clickable { confirm = true }.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Delete permanently (" + selected.size + ")", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
        if (confirm) AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete permanently?") },
            text = { Text("This deletes " + selected.size + " post(s) with their likes, comments and shares. Profile totals are kept.") },
            confirmButton = { TextButton(onClick = { confirm = false; deleteNow() }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } }
        )
    }
}
