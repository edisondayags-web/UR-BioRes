package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import androidx.compose.ui.graphics.asImageBitmap
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AdminConfig {
    const val EMAIL = "edisondayags@gmail.com"
}

private val DashBg = Color(0xFF0B1020)
private val DashCard = Color(0xFF121A33)
private val DashWhite = Color.White
private val DashDim = Color(0xFF9AA4B2)
private val DashBlue = Color(0xFF4C8DFF)

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier.background(DashCard, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Text(label, color = DashDim, fontSize = 12.sp)
        Text(value, color = DashWhite, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}

private fun dashB64(s: String?): androidx.compose.ui.graphics.ImageBitmap? {
    if (s.isNullOrBlank()) return null
    return try {
        val b = android.util.Base64.decode(s, android.util.Base64.NO_WRAP)
        android.graphics.BitmapFactory.decodeByteArray(b, 0, b.size)?.asImageBitmap()
    } catch (e: Exception) { null }
}

@Composable
fun DashboardDialog(onDismiss: () -> Unit) {
    var feedback by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var ratings by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var misses by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var failed by remember { mutableStateOf(false) }

    val ctx = LocalContext.current
    var pending by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var live by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    var selectMode by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmDelete by remember { mutableStateOf(false) }

    var badgeReqs by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    DisposableEffect(Unit) {
        val reg = FirebaseFirestore.getInstance().collection("badgeRequests")
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snap, err ->
                if (err != null) { failed = true; return@addSnapshotListener }
                badgeReqs = (snap?.documents ?: emptyList()).map { it.id to (it.data ?: emptyMap()) }
            }
        onDispose { reg.remove() }
    }

    DisposableEffect(Unit) {
        val reg = FirebaseFirestore.getInstance().collection("job_submissions")
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snap, err ->
                if (err != null) { failed = true; return@addSnapshotListener }
                pending = (snap?.documents ?: emptyList())
                    .map { it.id to (it.data ?: emptyMap()) }
                    .sortedByDescending { (it.second["createdAt"] as? Timestamp)?.seconds ?: 0L }
            }
        onDispose { reg.remove() }
    }

    DisposableEffect(Unit) {
        val reg = FirebaseFirestore.getInstance().collection("jobs")
            .orderBy("expiresAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) { failed = true; return@addSnapshotListener }
                live = (snap?.documents ?: emptyList()).map { it.id to (it.data ?: emptyMap()) }
            }
        onDispose { reg.remove() }
    }

    fun deleteSelected() {
        val ids = selected.toList()
        if (ids.isEmpty()) return
        busy = true
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        ids.forEach { batch.delete(db.collection("jobs").document(it)) }
        batch.commit()
            .addOnSuccessListener {
                busy = false
                selected = emptySet()
                selectMode = false
                Toast.makeText(ctx, "Deleted (" + ids.size + ")", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                busy = false
                Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show()
            }
    }

    fun decide(id: String, d: Map<String, Any?>, approve: Boolean) {
        busy = true
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        if (approve) {
            val now = Timestamp.now()
            batch.set(db.collection("jobs").document(), hashMapOf<String, Any>(
                "title" to (((d["title"] as? String) ?: (d["jobType"] as? String)) ?: ""),
                "company" to "",
                "location" to ((d["location"] as? String) ?: "").lowercase(),
                "salary" to "",
                "description" to (((d["body"] as? String)?.takeIf { it.isNotBlank() }) ?: ("Address: " + ((d["address"] as? String) ?: "") + "\nWhen to hire: " + ((d["whenToHire"] as? String) ?: ""))),
                "body" to ((d["body"] as? String) ?: ""),
                "bg" to ((d["bg"] as? Number)?.toLong() ?: 0L),
                "nick" to ((d["nick"] as? String) ?: ""),
                "requirements" to "",
                "contact" to ((d["contact"] as? String) ?: ""),
                "applyUrl" to "",
                "ownerUid" to ((d["uid"] as? String) ?: ""),
                "createdAt" to now,
                "source" to "user-post",
                "linkType" to "post",
                "dateKnown" to true,
                "verified" to true,
                "walkIn" to true,
                "postedDate" to SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
                "lastConfirmed" to "",
                "active" to true,
                "expiresAt" to Timestamp(now.seconds + 10L * 24 * 3600, 0)
            ))
        }
        val subRef = db.collection("job_submissions").document(id)
        if (approve) batch.update(subRef, "status", "approved") else batch.delete(subRef)
        batch.commit()
            .addOnSuccessListener {
                busy = false
                Toast.makeText(ctx, if (approve) "Approved, now live in jobs" else "Declined", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                busy = false
                Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show()
            }
    }

    fun decideBadge(uid: String, approve: Boolean, why: String) {
        busy = true
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        val ref = db.collection("badgeRequests").document(uid)
        val now = Timestamp.now()
        val delAt = Timestamp(now.seconds + 15L * 24 * 3600, 0)
        if (approve) {
            batch.update(ref, mapOf<String, Any>("status" to "approved", "reviewedAt" to now, "proofDeleteAt" to delAt))
            batch.set(db.collection("users").document(uid), mapOf<String, Any>("badge" to true), SetOptions.merge())
        } else {
            batch.update(ref, mapOf<String, Any>("status" to "declined", "declineReason" to why.trim(), "reviewedAt" to now, "proofDeleteAt" to delAt))
        }
        val adminUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        batch.set(db.collection("notifications").document(), hashMapOf<String, Any>(
            "toUid" to uid, "fromUid" to adminUid, "fromName" to "Sal-Tech",
            "type" to (if (approve) "badge_approved" else "badge_declined"),
            "jobId" to "", "text" to (if (approve) "" else why.trim().take(200)),
            "read" to false, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        ))
        batch.commit()
            .addOnSuccessListener {
                busy = false
                Toast.makeText(ctx, if (approve) "Badge approved" else "Badge declined", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                busy = false
                Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show()
            }
    }

    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        fun load(col: String, set: (List<Map<String, Any?>>) -> Unit) {
            db.collection(col).orderBy("ts", Query.Direction.DESCENDING).limit(200).get()
                .addOnSuccessListener { s -> set(s.documents.map { it.data ?: emptyMap() }) }
                .addOnFailureListener { failed = true }
        }
        load("app_feedback") { feedback = it }
        load("ai_ratings") { ratings = it }
        load("no_result_searches") { misses = it }
    }

    val fb = feedback
    val rt = ratings
    val ms = misses
    val avg: Double? = fb?.mapNotNull { (it["stars"] as? Number)?.toDouble() }
        ?.let { if (it.isEmpty()) null else it.average() }
    val upPct: Int? = if (rt.isNullOrEmpty()) null else rt.count { it["up"] == true } * 100 / rt.size
    val topMisses = ms?.groupingBy { ((it["query"] as? String) ?: "").trim().lowercase().take(60) }
        ?.eachCount()?.entries?.sortedByDescending { it.value }?.take(8) ?: emptyList()
    val comments = fb?.filter { ((it["text"] as? String) ?: "").isNotBlank() }?.take(6) ?: emptyList()

    val ratingNotes = rt?.filter { ((it["comment"] as? String) ?: "").isNotBlank() }?.take(6) ?: emptyList()
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { confirmDelete = false },
                title = { Text("Burahin ang " + selected.size + " post(s)?") },
                text = { Text("Mabubura na ito sa jobs at hindi na maibabalik.") },
                confirmButton = { TextButton(onClick = { confirmDelete = false; deleteSelected() }) { Text("Okay") } },
                dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
            )
        }
        Surface(modifier = Modifier.fillMaxSize(), color = DashBg) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dashboard", color = DashWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        if (selectMode && selected.isNotEmpty()) {
                            IconButton(onClick = { confirmDelete = true }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Color(0xFFFF8A80))
                                    Text("" + selected.size, color = Color(0xFFFF8A80), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        IconButton(onClick = { selectMode = !selectMode; selected = emptySet() }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Select", tint = if (selectMode) DashBlue else DashWhite)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = DashWhite)
                        }
                    }
                }
                if (failed) {
                    item {
                        Text(
                            "Hindi ma-load. Check ang Firestore rules at kung naka-login ka sa tamang email.",
                            color = Color(0xFFFF8A80),
                            fontSize = 13.sp
                        )
                    }
                }
                item { Text("Badge requests (${badgeReqs.size})", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (badgeReqs.isEmpty()) {
                    item { Text("Walang badge requests.", color = DashDim, fontSize = 13.sp) }
                }
                items(badgeReqs, key = { "badge_" + it.first }) { (bid, bd) ->
                    val why = remember { mutableStateOf("") }
                    val docImg = remember(bid) { dashB64(bd["proofDoc"] as? String) }
                    val idImg = remember(bid) { dashB64(bd["proofId"] as? String) }
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text((bd["company"] as? String) ?: "-", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Email: " + ((bd["email"] as? String) ?: "-"), color = DashDim, fontSize = 13.sp)
                        Text("Link: " + ((bd["link"] as? String) ?: "-"), color = DashDim, fontSize = 13.sp)
                        Text("Contact: " + ((bd["contact"] as? String) ?: "-"), color = DashDim, fontSize = 13.sp)
                        if (docImg != null) {
                            Text("Business document", color = DashDim, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            androidx.compose.foundation.Image(docImg, null, modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).padding(top = 4.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                        }
                        if (idImg != null) {
                            Text("Valid ID", color = DashDim, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            androidx.compose.foundation.Image(idImg, null, modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).padding(top = 4.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                        }
                        androidx.compose.material3.OutlinedTextField(
                            value = why.value,
                            onValueChange = { why.value = it.take(200) },
                            placeholder = { Text("Decline reason (shown to applicant)", color = DashDim, fontSize = 13.sp) },
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(focusedTextColor = DashWhite, unfocusedTextColor = DashWhite),
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFC62828))
                                    .clickable(enabled = !busy) {
                                        if (why.value.isBlank()) Toast.makeText(ctx, "Type the decline reason first", Toast.LENGTH_SHORT).show()
                                        else decideBadge(bid, false, why.value)
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Decline", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2E7D32))
                                    .clickable(enabled = !busy) { decideBadge(bid, true, "") }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Approve", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                item {
                    Text("Pending job posts (${pending.size})", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                if (pending.isEmpty()) {
                    item { Text("Walang pending.", color = DashDim, fontSize = 13.sp) }
                }
                items(pending, key = { it.first }) { (id, d) ->
                    val showView = remember { mutableStateOf(false) }
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text((d["jobType"] as? String) ?: "-", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Location: " + ((d["location"] as? String) ?: "-"), color = DashDim, fontSize = 13.sp)
                        Text("Contact: " + ((d["contact"] as? String) ?: "-"), color = DashDim, fontSize = 13.sp)
                        Text("Address: " + ((d["address"] as? String) ?: "-"), color = DashDim, fontSize = 13.sp)
                        Text("When to hire: " + ((d["whenToHire"] as? String) ?: "-"), color = DashDim, fontSize = 13.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1565C0))
                                    .clickable(enabled = !busy) { showView.value = true }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("View", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFC62828))
                                    .clickable(enabled = !busy) { decide(id, d, false) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Decline", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2E7D32))
                                    .clickable(enabled = !busy) { decide(id, d, true) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Approve", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                        }
                        if (showView.value) {
                            androidx.compose.ui.window.Dialog(onDismissRequest = { showView.value = false }) {
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                        .heightIn(max = 560.dp)
                                        .background(DashCard, RoundedCornerShape(14.dp))
                                        .padding(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f, fill = false)
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        d.entries.forEach { (k, v) ->
                                            val s = v?.toString()?.trim().orEmpty()
                                            if (s.isNotEmpty()) {
                                                Text(k, color = DashDim, fontSize = 12.sp)
                                                Text(s, color = DashWhite, fontSize = 14.sp, modifier = Modifier.padding(bottom = 10.dp))
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFC62828))
                                    .clickable(enabled = !busy) { showView.value = false; decide(id, d, false) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Decline", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2E7D32))
                                    .clickable(enabled = !busy) { showView.value = false; decide(id, d, true) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Approve", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Live posts (" + live.size + ")", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (selectMode && live.isNotEmpty()) {
                            TextButton(onClick = {
                                selected = if (selected.size == live.size) emptySet() else live.map { it.first }.toSet()
                            }) {
                                Text(if (selected.size == live.size) "Clear" else "Select all", color = DashBlue, fontSize = 13.sp)
                            }
                        }
                    }
                }
                if (live.isEmpty()) {
                    item { Text("Walang live posts.", color = DashDim, fontSize = 13.sp) }
                }
                items(live, key = { "live_" + it.first }) { (id, d) ->
                    val on = id in selected
                    val expSec = (d["expiresAt"] as? Timestamp)?.seconds
                    val daysLeft = if (expSec == null) null else ((expSec - System.currentTimeMillis() / 1000) / 86400L + 1).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .clickable(enabled = selectMode) { selected = if (on) selected - id else selected + id }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectMode) {
                            Checkbox(checked = on, onCheckedChange = { selected = if (it) selected + id else selected - id })
                            Spacer(Modifier.width(8.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(((d["title"] as? String) ?: "-"), color = DashWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val snip = ((d["body"] as? String)?.takeIf { it.isNotBlank() } ?: (d["description"] as? String) ?: "")
                            if (snip.isNotBlank()) Text(snip, color = DashDim, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                ((d["nick"] as? String)?.takeIf { it.isNotBlank() } ?: "-") + (if (daysLeft != null) " \u2022 " + daysLeft + " days left" else ""),
                                color = DashDim, fontSize = 11.sp
                            )
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBox("App rating", if (avg == null) "-" else String.format("%.1f / 5", avg), Modifier.weight(1f))
                        StatBox("AI replies liked", if (upPct == null) "-" else "$upPct%", Modifier.weight(1f))
                    }
                }
                item { StatBox("Total feedback", "${fb?.size ?: 0}", Modifier.fillMaxWidth()) }

                item { Text("Hinanap pero walang jobs", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (topMisses.isEmpty()) {
                    item { Text("Wala pa.", color = DashDim, fontSize = 13.sp) }
                }
                items(topMisses) { e ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(e.key.ifBlank { "-" }, color = DashWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("${e.value}", color = DashBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                item { Text("Comment sa AI replies", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (ratingNotes.isEmpty()) {
                    item { Text("Wala pa.", color = DashDim, fontSize = 13.sp) }
                }
                items(ratingNotes) { r ->
                    val up = r["up"] == true
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            if (up) "Nagustuhan" else "Di nagustuhan",
                            color = if (up) DashBlue else Color(0xFFFF8A80),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text((r["comment"] as? String) ?: "", color = DashWhite, fontSize = 13.sp)
                    }
                }
                item { Text("Latest feedback", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (comments.isEmpty()) {
                    item { Text("Wala pa.", color = DashDim, fontSize = 13.sp) }
                }
                items(comments) { c ->
                    val n = ((c["stars"] as? Number)?.toInt() ?: 0).coerceIn(0, 5)
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text("\u2605".repeat(n) + "\u2606".repeat(5 - n), color = Color(0xFFFFC107), fontSize = 14.sp)
                        Text((c["text"] as? String) ?: "", color = DashWhite, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
