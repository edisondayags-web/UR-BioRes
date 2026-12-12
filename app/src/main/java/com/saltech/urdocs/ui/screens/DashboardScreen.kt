package com.saltech.urdocs.ui.screens
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.height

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.outlined.Search
import androidx.compose.foundation.layout.fillMaxHeight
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

private val DashBg = Color(0xFF1B1B1D)
private val DashCard = Color(0xFF131316)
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

private val dashImgCache = android.util.LruCache<Int, androidx.compose.ui.graphics.ImageBitmap>(6)

private fun dashB64(s: String?): androidx.compose.ui.graphics.ImageBitmap? {
    if (s.isNullOrBlank()) return null
    val key = s.hashCode() * 31 + s.length
    dashImgCache.get(key)?.let { return it }
    return try {
        val b = android.util.Base64.decode(s, android.util.Base64.NO_WRAP)
        val o = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeByteArray(b, 0, b.size, o)
        var sample = 1
        while (o.outWidth / sample > 1100) sample *= 2
        val o2 = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
        android.graphics.BitmapFactory.decodeByteArray(b, 0, b.size, o2)?.asImageBitmap()?.also { dashImgCache.put(key, it) }
    } catch (e: Exception) { null }
}

internal object DashView { var id by mutableStateOf<String?>(null); var badgeId by mutableStateOf<String?>(null) }

private data class ApRow(val id: String, val kind: String, val title: String, val sub: String, val ts: Long, val blob: String)

@Composable
private fun ApRowView(r: ApRow, selectMode: Boolean, checked: Boolean, onToggle: () -> Unit, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(DashCard, RoundedCornerShape(10.dp))
            .clickable(enabled = selectMode && r.kind == "job") { onToggle() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selectMode && r.kind == "job") {
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(r.title, color = DashWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(r.sub, color = DashDim, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (!selectMode) {
            Box(
                Modifier.clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1A5CFF))
                    .clickable { if (r.kind == "badge") DashView.badgeId = r.id else DashView.id = r.id }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("View", color = DashWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(8.dp))
        }
        if (!selectMode) {
            Box(
                Modifier.clip(RoundedCornerShape(8.dp))
                    .background(if (r.kind == "badge") Color(0xFFC62828) else Color(0xFF33405E))
                    .clickable { onAction() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(if (r.kind == "badge") "Revoke" else "Delete", color = DashWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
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
    var showExpired by remember { mutableStateOf(false) }
    var selectMode by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var apQuery by remember { mutableStateOf("") }
    var apShowPending by remember { mutableStateOf(false) }
    var revokeAsk by remember { mutableStateOf<Pair<String, String>?>(null) }
    var revokeWhy by remember { mutableStateOf("") }
    var apSheet by remember { mutableStateOf("") }
    var apShown by remember { mutableStateOf(10) }
    var apBadges by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    var apBadgesLoaded by remember { mutableStateOf(false) }
    var confirmAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showReports by remember { mutableStateOf(false) }
    var reportDocs by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var dsHeld by remember { mutableStateOf(0) }
    var dsAppeals by remember { mutableStateOf(0) }
    DisposableEffect(Unit) {
        val hr = com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users")
            .whereIn("status", listOf("held", "disabled"))
            .addSnapshotListener { snap, err -> if (err == null) { dsHeld = snap?.size() ?: 0; dsAppeals = snap?.documents?.count { !it.getString("appealMsg").isNullOrBlank() } ?: 0 } }
        onDispose { hr.remove() }
    }
    var dsActive by remember { mutableStateOf("recent") }
    var showFb by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val regRep = FirebaseFirestore.getInstance().collection("reports").whereEqualTo("status", "open")
            .addSnapshotListener { snap, _ -> reportDocs = snap?.documents?.map { it.data ?: emptyMap<String, Any?>() } ?: emptyList() }
        onDispose { regRep.remove() }
    }

    var badgeReqs by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    androidx.compose.runtime.LaunchedEffect(Unit) { purgeExpiredBadgeProofs() }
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
                "imageUrl" to ((d["imageUrl"] as? String) ?: ""),
                "ownerBadge" to false,
                "targetTags" to (((d["targetTags"] as? List<*>)?.filterIsInstance<String>()) ?: emptyList<String>()),
                "ageMin" to ((d["ageMin"] as? Number)?.toLong() ?: 18L),
                "ageMax" to ((d["ageMax"] as? Number)?.toLong() ?: 65L),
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
                "expiresAt" to Timestamp(now.seconds + 14L * 24 * 3600, 0),
                "deleteAt" to Timestamp(now.seconds + 15L * 24 * 3600, 0)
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

    fun loadApBadges() {
        if (apBadgesLoaded) return
        apBadgesLoaded = true
        FirebaseFirestore.getInstance().collection("badgeRequests")
            .whereEqualTo("status", "approved").limit(30).get()
            .addOnSuccessListener { sn ->
                apBadges = sn.documents.map { dd ->
                    dd.id to (dd.data ?: emptyMap<String, Any?>()).filterKeys { k -> k != "proofDoc" && k != "proofId" }
                }
            }
            .addOnFailureListener { apBadgesLoaded = false; failed = true }
    }

    fun revokeBadge(uid: String, why: String) {
        if (uid == (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "")) { Toast.makeText(ctx, "Admin is protected", Toast.LENGTH_SHORT).show(); return }
        val db = FirebaseFirestore.getInstance()
        val b = db.batch()
        b.update(db.collection("badgeRequests").document(uid), mapOf<String, Any>("status" to "revoked", "revokeReason" to why.trim(), "reviewedAt" to Timestamp.now()))
        b.set(db.collection("users").document(uid), mapOf<String, Any>("badge" to false), SetOptions.merge())
        val adminUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        b.set(db.collection("notifications").document(), hashMapOf<String, Any>(
            "toUid" to uid, "fromUid" to adminUid, "fromName" to "Sal-Tech",
            "type" to "badge_revoked",
            "jobId" to "", "text" to why.trim().take(200),
            "read" to false, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        ))
        b.commit()
            .addOnSuccessListener {
                apBadges = apBadges.filter { it.first != uid }
                Toast.makeText(ctx, "Badge revoked", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show() }
    }

    fun deleteJob(id: String) {
        FirebaseFirestore.getInstance().collection("jobs").document(id).delete()
            .addOnSuccessListener {
                live = live.filter { it.first != id }
                Toast.makeText(ctx, "Post deleted", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show() }
    }

    fun apAsk(r: ApRow) {
        val msg = if (r.kind == "badge") "Revoke the blue badge of " + r.title + "?" else "Delete this post?"
        val act: () -> Unit = { if (r.kind == "badge") revokeBadge(r.id, "") else deleteJob(r.id) }
        if (r.kind == "badge") { revokeWhy = ""; revokeAsk = Pair(r.id, r.title) } else confirmAction = Pair(msg, act)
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
            batch.set(db.collection("users").document(uid), mapOf<String, Any>("badge" to true, "badgeExpiresAt" to Timestamp(now.seconds + 365L * 24 * 3600, 0)), SetOptions.merge())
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
    val apRows: List<ApRow> = run {
        val nowS = System.currentTimeMillis() / 1000
        val jobRows = live.map { (id, d) ->
            val exp = (d["expiresAt"] as? Timestamp)?.seconds ?: 0L
            val left = if (exp == 0L) "" else " \u2022 " + ((exp - nowS) / 86400L + 1) + " days left"
            val nick = (d["nick"] as? String)?.takeIf { it.isNotBlank() } ?: "-"
            val title = (d["title"] as? String) ?: "-"
            ApRow(id, "job", title, nick + left, exp,
                (title + " " + nick + " " + ((d["body"] as? String) ?: "") + " " + ((d["contact"] as? String) ?: "")).lowercase())
        }
        val badgeRows = apBadges.map { (id, d) ->
            val company = (d["company"] as? String) ?: "-"
            ApRow(id, "badge", company, "Blue badge \u2022 " + ((d["email"] as? String) ?: "-"),
                (d["reviewedAt"] as? Timestamp)?.seconds ?: 0L,
                (company + " " + ((d["email"] as? String) ?: "") + " " + ((d["contact"] as? String) ?: "")).lowercase())
        }
        jobRows + badgeRows
    }
    val apQ = apQuery.trim().lowercase()
    LaunchedEffect(apSheet, apQuery) {
        if (apSheet.isNotEmpty() || apQuery.isNotBlank()) loadApBadges()
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        DashView.id?.let { vid ->
            JobViewDialog(vid, onClose = { DashView.id = null }, onDelete = { DashView.id = null; apAsk(ApRow(vid, "job", "", "", 0L, "")) })
        }
        DashView.badgeId?.let { bid ->
            UserProfileFullDialog(bid, (apBadges.firstOrNull { it.first == bid }?.second?.get("company") as? String) ?: "", onClose = { DashView.badgeId = null }, onRevoke = { DashView.badgeId = null; apAsk(ApRow(bid, "badge", (apBadges.firstOrNull { it.first == bid }?.second?.get("company") as? String) ?: "", "", 0L, "")) })
        }
        revokeAsk?.let { (rid, rname) ->
            AlertDialog(
                onDismissRequest = { revokeAsk = null },
                containerColor = DashCard,
                title = { Text("Revoke " + rname + "'s badge?", color = DashWhite, fontWeight = FontWeight.Bold) },
                text = {
                    androidx.compose.material3.OutlinedTextField(
                        value = revokeWhy, onValueChange = { revokeWhy = it.take(200) },
                        placeholder = { Text("Reason (the user will see this)", color = DashDim, fontSize = 13.sp) },
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(focusedTextColor = DashWhite, unfocusedTextColor = DashWhite),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = { TextButton(onClick = {
                    if (revokeWhy.isBlank()) Toast.makeText(ctx, "Type the reason first", Toast.LENGTH_SHORT).show()
                    else { revokeBadge(rid, revokeWhy); revokeAsk = null }
                }) { Text("Revoke", color = Color(0xFFFF8A80)) } },
                dismissButton = { TextButton(onClick = { revokeAsk = null }) { Text("Cancel") } }
            )
        }
        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { confirmDelete = false },
                title = { Text("Delete " + selected.size + " post(s)?") },
                text = { Text("This will be deleted from jobs and can't be undone.") },
                confirmButton = { TextButton(onClick = { confirmDelete = false; deleteSelected() }) { Text("Okay") } },
                dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
            )
        }
        if (showExpired) ExpiredPostsDialog(onClose = { showExpired = false })
        if (showReports) ReportsDialog(onClose = { showReports = false })
        if (showFb) DsFeedbackDialog(fb ?: emptyList()) { showFb = false }
        confirmAction?.let { (msg, act) ->
            AlertDialog(
                onDismissRequest = { confirmAction = null },
                title = { Text("Are you sure?") },
                text = { Text(msg) },
                confirmButton = { TextButton(onClick = { confirmAction = null; act() }) { Text("Oo") } },
                dismissButton = { TextButton(onClick = { confirmAction = null }) { Text("Cancel") } }
            )
        }
        if (apSheet.isNotEmpty()) {
            val recent = apSheet != "old"
            val posts = apRows.filter { it.kind == "job" && apSheet != "badges" }.let { l -> if (recent) l.sortedByDescending { it.ts } else l.sortedBy { it.ts } }
            val bdg = apRows.filter { it.kind == "badge" && !it.sub.contains("edisondayags@gmail.com") && !it.sub.contains("edisondayaguit@gmail.com") }.let { l -> if (recent) l.sortedByDescending { it.ts } else l.sortedBy { it.ts } }
            val closeSheet = { apSheet = ""; selectMode = false; selected = emptySet() }
            val src1 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            val src2 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            Dialog(onDismissRequest = { closeSheet() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0x99000000))
                        .clickable(interactionSource = src1, indication = null) { closeSheet() },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f)
                            .background(DashBg, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            .clickable(interactionSource = src2, indication = null) { }
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (apSheet == "badges") "Approved badges" else if (recent) "Recent approve" else "Old approve", color = DashWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { selectMode = !selectMode; selected = emptySet() }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Select", tint = if (selectMode) DashBlue else DashWhite)
                            }
                            IconButton(onClick = { closeSheet() }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Close", tint = DashWhite)
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (apSheet != "badges") Text("Posts (" + posts.size + ")", color = DashDim, fontSize = 13.sp)
                            if (posts.isEmpty() && apSheet != "badges") Text("No live posts.", color = DashDim, fontSize = 13.sp)
                            posts.take(apShown).forEach { r ->
                                ApRowView(r, selectMode, r.id in selected,
                                    { selected = if (r.id in selected) selected - r.id else selected + r.id },
                                    { apAsk(r) })
                            }
                            if (posts.size > apShown) {
                                TextButton(onClick = { apShown += 10 }) { Text("Load more", color = DashBlue) }
                            }
                            Text("Badges (" + bdg.size + ")", color = DashDim, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                            if (!apBadgesLoaded) Text("Loading...", color = DashDim, fontSize = 13.sp)
                            else if (bdg.isEmpty()) Text("No approved badges.", color = DashDim, fontSize = 13.sp)
                            bdg.forEach { r ->
                                ApRowView(r, false, false, { }, { apAsk(r) })
                            }
                        }
                        if (selectMode && selected.isNotEmpty()) {
                            Box(
                                Modifier.fillMaxWidth().padding(top = 8.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFC62828))
                                    .clickable { confirmDelete = true }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Delete selected (" + selected.size + ")", color = DashWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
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
                        DsBrand("UR JobRes")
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
                        DsAdminTag()
                    IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = DashWhite)
                        }
                    }
                }
                if (failed) {
                    item {
                        Text(
                            "Couldn't load. Check the Firestore rules and make sure you're logged in with the right email.",
                            color = Color(0xFFFF8A80),
                            fontSize = 13.sp
                        )
                    }
                }
                item { DsSearchCard(apQuery) { apQuery = it.take(60) } }
                if (apQuery.isNotBlank()) {
                    val res = apRows.filter { it.blob.contains(apQ) }.take(20)
                    if (res.isEmpty()) {
                        item { Text("Nothing found.", color = DashDim, fontSize = 13.sp) }
                    }
                    items(res, key = { "ap_" + it.kind + it.id }) { r ->
                        ApRowView(r, false, false, { }, { apAsk(r) })
                    }
                }
                val dsNow = System.currentTimeMillis() / 1000
                val dsRecent = live.count { ((it.second["createdAt"] as? Timestamp)?.seconds ?: 0L) >= dsNow - 7L * 86400L }
                val dsOld = live.count { val c = ((it.second["createdAt"] as? Timestamp)?.seconds ?: 0L); c in 1L until (dsNow - 30L * 86400L) }
                val dsExpired = live.count { val e = ((it.second["expiresAt"] as? Timestamp)?.seconds ?: 0L); e in 1L until dsNow }
                val dsToday = live.count { ((it.second["createdAt"] as? Timestamp)?.seconds ?: 0L) >= dsNow - 86400L }
                val dsPendingN = badgeReqs.size + pending.size
                item {
                    DsFiltersCard(
                        recent = dsRecent, old = dsOld, expired = dsExpired, pending = dsPendingN, active = dsActive,
                        onRecent = { dsActive = "recent"; apShown = 10; apSheet = "recent" },
                        onOld = { dsActive = "old"; apShown = 10; apSheet = "old" },
                        onExpired = { dsActive = "expired"; showExpired = true },
                        onPending = { dsActive = "pending"; apShowPending = !apShowPending },
                        onClear = { dsActive = ""; apQuery = ""; apShowPending = false }
                    )
                }
                if (apShowPending) {
                item { Text("Badge requests (${badgeReqs.size})", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (badgeReqs.isEmpty()) {
                    item { Text("No badge requests.", color = DashDim, fontSize = 13.sp) }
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
                        androidx.compose.foundation.layout.Column {
                            val lk = ((bd["link"] as? String) ?: "").trim()
                            val uh = androidx.compose.ui.platform.LocalUriHandler.current
                            if (lk.isBlank()) Text("Link: -", color = DashDim, fontSize = 13.sp)
                            else Text(
                                "Link: " + lk,
                                color = Color(0xFFFF6B6B),
                                fontSize = 13.sp,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                                modifier = Modifier.clickable {
                                    val u = if (lk.startsWith("http://", true) || lk.startsWith("https://", true)) lk else "https://" + lk
                                    runCatching { uh.openUri(u) }
                                }
                            )
                        }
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
                                    .clickable(enabled = !busy) { confirmAction = Pair("Approve the badge of " + ((bd["company"] as? String) ?: "-") + "?", { decideBadge(bid, true, "") }) }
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
                    item { Text("Nothing pending.", color = DashDim, fontSize = 13.sp) }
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
                                    .clickable(enabled = !busy) { confirmAction = Pair("Approve this post?", { decide(id, d, true) }) }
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
                                        val img = (d["imageUrl"] as? String).orEmpty()
                                        if (img.isNotBlank()) {
                                            coil.compose.AsyncImage(model = img, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Fit, modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).padding(bottom = 10.dp))
                                        }
                                        d.entries.forEach { (k, v) ->
                                            val s = v?.toString()?.trim().orEmpty()
                                            if (s.isNotEmpty() && k !in setOf("imageUrl", "uid", "bg", "status")) {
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
                                    .clickable(enabled = !busy) { showView.value = false; confirmAction = Pair("Approve this post?", { decide(id, d, true) }) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Approve", color = DashWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                    }
                                }
                            }
                        }
                    }
                }
                }
                val dsDays = (6 downTo 0).map { d ->
                    val lo = dsNow - (d + 1) * 86400L
                    val hi = dsNow - d * 86400L
                    live.count { val c = ((it.second["createdAt"] as? Timestamp)?.seconds ?: 0L); c >= lo && c < hi }
                }
                val dsWithComments = fb?.count { ((it["text"] as? String) ?: "").isNotBlank() } ?: 0
                val dsRepCom = reportDocs.count { dsReportIsComment(it) }
                val dsRepAcc = reportDocs.size - dsRepCom
                val dsRepComToday = reportDocs.count { dsReportIsComment(it) && dsReportSecs(it) >= dsNow - 86400L }
                item { DsSystemCard(live.size, dsExpired) }
                item { DsTitleBlock { Toast.makeText(ctx, "Coming soon", Toast.LENGTH_SHORT).show() } }
                item { DsStatGrid(live.size, dsDays, avg, upPct, fb?.size ?: 0, dsWithComments, onApproved = { apShown = 10; apSheet = "badges" }) { showFb = true } }
                item { DsReportsCard(dsRepCom, dsRepAcc, dsRepComToday, dsHeld, dsAppeals) { showReports = true } }
                item { DsSnapshotCard(dsToday, dsPendingN, dsExpired) }

                item { DsMissCard(topMisses.map { it.key.ifBlank { "-" } to it.value }, ms?.size ?: 0) }
                item { Text("Comments on AI replies", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (ratingNotes.isEmpty()) {
                    item { Text("Nothing yet.", color = DashDim, fontSize = 13.sp) }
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
                    item { Text("Nothing yet.", color = DashDim, fontSize = 13.sp) }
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


@Composable
private fun JobViewDialog(id: String, onClose: () -> Unit, onDelete: () -> Unit) {
    var d by remember(id) { mutableStateOf<Map<String, Any?>?>(null) }
    var err by remember(id) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(id) {
        FirebaseFirestore.getInstance().collection("jobs").document(id).get()
            .addOnSuccessListener { if (it.exists()) d = it.data else err = true }
            .addOnFailureListener { err = true }
    }
    fun f(vararg keys: String): String {
        for (k in keys) { val v = (d?.get(k) as? String)?.trim(); if (!v.isNullOrBlank()) return v }
        return "-"
    }
    val exp = (d?.get("expiresAt") as? com.google.firebase.Timestamp)?.toDate()?.toString() ?: "-"
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = DashCard,
        title = { Text("Post details", color = DashWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (err) Text("Couldn't load this post.", color = DashDim)
                else if (d == null) Text("Loading...", color = DashDim)
                else {
                    @Composable fun row(label: String, value: String) {
                        Text(label, color = DashDim, fontSize = 11.sp)
                        Text(value, color = DashWhite, fontSize = 14.sp)
                        Spacer(Modifier.height(10.dp))
                    }
                    row("Title", f("title"))
                    row("Nick / company", f("nick", "company"))
                    row("Location", f("locationLabel", "location"))
                    row("Contact", f("contact", "applyUrl"))
                    row("Body", f("body", "description"))
                    row("Source", f("source"))
                    row("Owner ID", f("ownerUid"))
                    row("Expires", exp)
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Close") } },
        dismissButton = { TextButton(onClick = onDelete) { Text("Delete", color = Color(0xFFFF8A80)) } }
    )
}


@Composable
private fun BadgeViewDialog(id: String, onClose: () -> Unit, onRevoke: (String) -> Unit) {
    var d by remember(id) { mutableStateOf<Map<String, Any?>?>(null) }
    var err by remember(id) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(id) {
        FirebaseFirestore.getInstance().collection("badgeRequests").document(id).get()
            .addOnSuccessListener { if (it.exists()) d = it.data else err = true }
            .addOnFailureListener { err = true }
    }
    val m = d
    val docImg = remember(m) { dashB64(m?.get("proofDoc") as? String) }
    val idImg = remember(m) { dashB64(m?.get("proofId") as? String) }
    val name = (m?.get("company") as? String) ?: "-"
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = DashCard,
        title = { Text("Badge request", color = DashWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                if (err) Text("Couldn't load this request.", color = DashDim)
                else if (m == null) Text("Loading...", color = DashDim)
                else {
                    m.entries.filter { it.key != "proofDoc" && it.key != "proofId" }.sortedBy { it.key }.forEach { (k, v) ->
                        val txt = when (v) { is String -> v; is Number -> v.toString(); is Boolean -> v.toString(); is Timestamp -> v.toDate().toString(); else -> null }
                        if (!txt.isNullOrBlank()) {
                            Text(k, color = DashDim, fontSize = 11.sp)
                            Text(txt, color = DashWhite, fontSize = 14.sp)
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    if (docImg == null && idImg == null) Text("Proof was already deleted (removed 15 days after the decision).", color = DashDim, fontSize = 12.sp)
                    docImg?.let {
                        Text("Document", color = DashDim, fontSize = 11.sp)
                        androidx.compose.foundation.Image(bitmap = it, contentDescription = null, modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp))
                        Spacer(Modifier.height(8.dp))
                    }
                    idImg?.let {
                        Text("ID", color = DashDim, fontSize = 11.sp)
                        androidx.compose.foundation.Image(bitmap = it, contentDescription = null, modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Close") } },
        dismissButton = { TextButton(onClick = { onRevoke(name) }) { Text("Revoke", color = Color(0xFFFF8A80)) } }
    )
}
