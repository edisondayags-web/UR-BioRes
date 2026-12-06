package com.saltech.urdocs.ui.screens
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

private val RaBg = Color(0xFF0B1020)
private val RaCard = Color(0xFF121A33)
private val RaDim = Color(0xFF9AA4B2)
private val RaBlue = Color(0xFF1A5CFF)
private val RaRed = Color(0xFFC62828)
private val RaOrange = Color(0xFFEF6C00)
private val RaGray = Color(0xFF33405E)
private val RaDurs = listOf("5H", "7H", "10H", "15H", "1D", "2D", "3D", "7D", "14D", "30D")

private class RGroup(
    val key: String, val type: String, val targetUid: String, val name: String,
    val postId: String, val commentId: String, val text: String,
    val ids: List<String>, val reasons: List<Pair<String, Int>>, val notes: List<String>
)

private class RUser(val uid: String, val nick: String, val kind: String, val until: Long, val reason: String, val appeal: String = "")

private fun raLeft(ms: Long): String {
    if (ms <= 0L) return "Ended"
    val m = ms / 60000L
    val d = m / 1440L
    val h = (m % 1440L) / 60L
    val mm = m % 60L
    return if (d > 0L) d.toString() + "d " + h + "h left" else if (h > 0L) h.toString() + "h " + mm + "m left" else mm.toString() + "m left"
}

private fun raSecs(d: String): Long {
    val n = d.dropLast(1).toLongOrNull() ?: return 0L
    return if (d.endsWith("D")) n * 86400L else n * 3600L
}

@Composable
private fun RaChip(label: String, on: Boolean, modifier: Modifier, color: Color = RaBlue, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(8.dp)).background(if (on) color else RaCard)
            .clickable { onClick() }.padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun ModActionDialog(g: RGroup, onClose: () -> Unit, onApply: (String, String, String, Boolean) -> Unit) {
    val ctx = LocalContext.current
    var act by remember { mutableStateOf(if (g.type == "comment") "mute" else "hold") }
    var dur by remember { mutableStateOf("10H") }
    var cn by remember { mutableStateOf("") }
    var cu by remember { mutableStateOf("H") }
    var reason by remember { mutableStateOf("") }
    var delC by remember { mutableStateOf(false) }
    val timed = act == "mute" || act == "hold"
    val tf = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = RaBg) {
            Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Take action", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, "Close", tint = Color.White) }
                }
                Column(Modifier.fillMaxWidth().background(RaCard, RoundedCornerShape(10.dp)).padding(10.dp)) {
                    Row {
                        Text(g.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(g.ids.size.toString() + " report(s)", color = Color(0xFFFF8A80), fontSize = 12.sp)
                    }
                    if (g.type == "comment" && g.text.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(g.text, color = Color.White, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    g.reasons.forEach { (r, n) -> Text(r + "  x" + n, color = RaDim, fontSize = 12.sp) }
                }

                Text("Action", color = RaDim, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RaChip("Warning only", act == "warn", Modifier.weight(1f)) { act = "warn" }
                    RaChip("Mute comments", act == "mute", Modifier.weight(1f)) { act = "mute" }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RaChip("Hold account", act == "hold", Modifier.weight(1f), RaOrange) { act = "hold" }
                    RaChip("Disable forever", act == "off", Modifier.weight(1f), RaRed) { act = "off" }
                }

                if (timed) {
                    Text("How long", color = RaDim, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
                    RaDurs.chunked(5).forEach { rowList ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowList.forEach { d -> RaChip(d, dur == d, Modifier.weight(1f)) { dur = d } }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = cn,
                            onValueChange = { cn = it.filter { c -> c.isDigit() }.take(4) },
                            singleLine = true,
                            placeholder = { Text("Custom", color = RaDim, fontSize = 13.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = tf,
                            modifier = Modifier.width(110.dp)
                        )
                        RaChip("Hours", cu == "H", Modifier.width(66.dp)) { cu = "H" }
                        RaChip("Days", cu == "D", Modifier.width(60.dp)) { cu = "D" }
                        RaChip("Set", false, Modifier.width(52.dp)) {
                            val n = cn.toLongOrNull()
                            if (n == null || n < 1) Toast.makeText(ctx, "Enter a number first", Toast.LENGTH_SHORT).show()
                            else if (raSecs(n.toString() + cu) > 365L * 86400L) Toast.makeText(ctx, "Max is 365 days", Toast.LENGTH_SHORT).show()
                            else dur = n.toString() + cu
                        }
                    }
                    Text("Selected: " + dur, color = RaDim, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }

                Text("Reason (the user will see this)", color = RaDim, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(120) },
                    placeholder = { Text("e.g. Rude language in your comment", color = RaDim, fontSize = 13.sp) },
                    colors = tf,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(reason.length.toString() + "/120", color = RaDim, fontSize = 11.sp, modifier = Modifier.align(Alignment.End))

                if (g.type == "comment") {
                    Row(
                        Modifier.fillMaxWidth().clickable { delC = !delC },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = delC, onCheckedChange = { delC = it }, colors = CheckboxDefaults.colors(checkedColor = RaRed, checkmarkColor = Color.White, uncheckedColor = RaDim))
                        Text("Delete the comment too", color = if (delC) Color(0xFFFF5252) else Color.White, fontSize = 13.sp, fontWeight = if (delC) FontWeight.Bold else FontWeight.Normal)
                    }
                }

                Spacer(Modifier.height(12.dp))
                RaChip("Apply and notify user", true, Modifier.fillMaxWidth()) {
                    if (reason.isBlank()) {
                        Toast.makeText(ctx, "Type a reason first", Toast.LENGTH_SHORT).show()
                    } else {
                        onApply(act, dur, reason.trim(), delC && g.type == "comment")
                        onClose()
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ReportViewDialog(g: RGroup, onClose: () -> Unit, onTake: () -> Unit, onDismissReport: () -> Unit, onProfile: () -> Unit) {
    var post by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var postDone by remember { mutableStateOf(false) }
    var cText by remember { mutableStateOf<String?>(null) }
    var cGone by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(g.postId, g.commentId) {
        if (g.postId.isBlank()) { postDone = true; return@LaunchedEffect }
        val db = FirebaseFirestore.getInstance()
        db.collection("jobs").document(g.postId).get()
            .addOnSuccessListener { post = it.data; postDone = true }
            .addOnFailureListener { postDone = true }
        if (g.commentId.isNotBlank()) {
            db.collection("jobs").document(g.postId).collection("comments").document(g.commentId).get()
                .addOnSuccessListener { if (it.exists()) cText = it.getString("text") else cGone = true }
        }
    }
    fun pf(vararg keys: String): String =
        keys.firstNotNullOfOrNull { k -> (post?.get(k) as? String)?.takeIf { it.isNotBlank() } } ?: "-"

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = RaBg) {
            Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Report details", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, "Close", tint = Color.White) }
                }
                Text("Reported comment", color = RaDim, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
                Column(Modifier.fillMaxWidth().background(RaCard, RoundedCornerShape(10.dp)).padding(12.dp)) {
                    Row {
                        Text(g.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(g.ids.size.toString() + " report(s)", color = Color(0xFFFF8A80), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    if (cGone) Text("This comment was already deleted.", color = Color(0xFFFF8A80), fontSize = 13.sp)
                    else Text(cText ?: g.text, color = Color.White, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    g.reasons.forEach { (r, n) -> Text(r + "  x" + n, color = RaDim, fontSize = 12.sp) }
                    g.notes.forEach { Text("Note: " + it, color = RaDim, fontSize = 12.sp) }
                }
                Text("Post", color = RaDim, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
                Column(Modifier.fillMaxWidth().background(RaCard, RoundedCornerShape(10.dp)).padding(12.dp)) {
                    if (!postDone) Text("Loading...", color = RaDim, fontSize = 13.sp)
                    else if (post == null) Text("Post not found or already deleted.", color = Color(0xFFFF8A80), fontSize = 13.sp)
                    else {
                        Text(pf("title"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("By " + pf("nick", "name", "company", "posterName"), color = RaDim, fontSize = 12.sp)
                        Text("Location: " + pf("location"), color = RaDim, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(pf("description", "text", "body"), color = Color.White, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RaChip("Take action", true, Modifier.weight(2f)) { onTake() }
                    RaChip("Dismiss", false, Modifier.weight(1f)) { onDismissReport() }
                    RaChip("Profile", false, Modifier.weight(1f)) { onProfile() }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
internal fun ReportsDialog(onClose: () -> Unit) {
    val ctx = LocalContext.current
    var rows by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("comment") }
    var busy by remember { mutableStateOf(false) }
    var acting by remember { mutableStateOf<RGroup?>(null) }
    var viewUid by remember { mutableStateOf<Pair<String, String>?>(null) }
    var viewing by remember { mutableStateOf<RGroup?>(null) }

    DisposableEffect(Unit) {
        val reg = FirebaseFirestore.getInstance().collection("reports").whereEqualTo("status", "open")
            .addSnapshotListener { snap, err ->
                if (err != null) { failed = true; return@addSnapshotListener }
                rows = (snap?.documents ?: emptyList()).map { it.id to (it.data ?: emptyMap<String, Any?>()) }
                loaded = true
            }
        onDispose { reg.remove() }
    }

    var held by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    var muted by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    DisposableEffect(Unit) {
        val udb = FirebaseFirestore.getInstance()
        val r1 = udb.collection("users").whereIn("status", listOf("held", "disabled"))
            .addSnapshotListener { snap, err ->
                if (err == null) held = (snap?.documents ?: emptyList()).map { it.id to (it.data ?: emptyMap<String, Any?>()) }
            }
        val r2 = udb.collection("users").whereGreaterThan("muteUntil", Timestamp.now())
            .addSnapshotListener { snap, err ->
                if (err == null) muted = (snap?.documents ?: emptyList()).map { it.id to (it.data ?: emptyMap<String, Any?>()) }
            }
        onDispose { r1.remove(); r2.remove() }
    }
    val nowMs = System.currentTimeMillis()
    val restr = (held.map { (id, d) ->
        val st = (d["status"] as? String) ?: "held"
        RUser(
            id, (d["nick"] as? String)?.takeIf { it.isNotBlank() } ?: id.take(6),
            if (st == "disabled") "off" else "hold",
            if (st == "disabled") 0L else ((d["heldUntil"] as? Timestamp)?.toDate()?.time ?: 0L),
            (d["modReason"] as? String) ?: "", (d["appealMsg"] as? String) ?: ""
        )
    } + muted.mapNotNull { (id, d) ->
        val u = (d["muteUntil"] as? Timestamp)?.toDate()?.time ?: 0L
        if (u > nowMs) RUser(id, (d["nick"] as? String)?.takeIf { it.isNotBlank() } ?: id.take(6), "mute", u, (d["modReason"] as? String) ?: "") else null
    }).sortedBy { it.kind }

    fun lift(u: RUser) {
        busy = true
        val m = hashMapOf<String, Any>()
        when (u.kind) {
            "mute" -> m["muteUntil"] = FieldValue.delete()
            "hold" -> { m["status"] = FieldValue.delete(); m["heldUntil"] = FieldValue.delete(); m["appealMsg"] = FieldValue.delete(); m["appealAt"] = FieldValue.delete(); m["appealBy"] = FieldValue.delete(); m["holdKind"] = FieldValue.delete() }
            else -> m["status"] = FieldValue.delete()
        }
        FirebaseFirestore.getInstance().collection("users").document(u.uid).set(m, SetOptions.merge())
            .addOnSuccessListener { busy = false; Toast.makeText(ctx, "Restriction lifted", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { busy = false; Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show() }
    }

    val nComments = rows.count { (it.second["type"] as? String) == "comment" }
    val nAccounts = rows.count { (it.second["type"] as? String) == "account" }
    val groups = rows.filter { (it.second["type"] as? String) == tab }
        .groupBy { if (tab == "comment") ((it.second["commentId"] as? String) ?: "") else ((it.second["targetUid"] as? String) ?: "") }
        .filterKeys { it.isNotBlank() }
        .map { (k, l) ->
            val d = l.first().second
            RGroup(
                k, tab, (d["targetUid"] as? String) ?: "", (d["targetName"] as? String) ?: "-",
                (d["postId"] as? String) ?: "", (d["commentId"] as? String) ?: "", (d["commentText"] as? String) ?: "",
                l.map { it.first },
                l.groupingBy { (it.second["reason"] as? String) ?: "-" }.eachCount().entries
                    .sortedByDescending { it.value }.map { it.key to it.value },
                l.mapNotNull { (it.second["note"] as? String)?.takeIf { n -> n.isNotBlank() } }.take(3)
            )
        }.sortedByDescending { it.ids.size }

    fun resolveOnly(g: RGroup) {
        busy = true
        val db = FirebaseFirestore.getInstance()
        val b = db.batch()
        g.ids.forEach { id ->
            b.update(db.collection("reports").document(id), mapOf<String, Any>("status" to "resolved", "action" to "dismissed", "resolvedAt" to Timestamp.now()))
        }
        b.commit()
            .addOnSuccessListener { busy = false; Toast.makeText(ctx, "Dismissed", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { busy = false; Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show() }
    }

    fun apply(g: RGroup, act: String, dur: String, reason: String, delC: Boolean, checked: Boolean = false) {
        if (!checked && g.targetUid.isNotBlank()) {
            busy = true
            FirebaseFirestore.getInstance().collection("users").document(g.targetUid).get()
                .addOnSuccessListener { d ->
                    if (d.getString("badgeType") == "gold" || d.getBoolean("protected") == true) {
                        Toast.makeText(ctx, "Founder can't be actioned", Toast.LENGTH_SHORT).show()
                        resolveOnly(g)
                    } else apply(g, act, dur, reason, delC, true)
                }
                .addOnFailureListener { busy = false; Toast.makeText(ctx, "Check failed, try again", Toast.LENGTH_SHORT).show() }
            return
        }
        busy = true
        val db = FirebaseFirestore.getInstance()
        val b = db.batch()
        val until = Timestamp(Timestamp.now().seconds + raSecs(dur), 0)
        if (g.targetUid.isNotBlank() && g.targetUid != (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "")) {
            val m = hashMapOf<String, Any>(
                "modAction" to act,
                "modReason" to reason.take(120),
                "modId" to System.currentTimeMillis().toString()
            )
            when (act) {
                "mute" -> m["muteUntil"] = until
                "hold" -> { m["status"] = "held"; m["heldUntil"] = until; m["holdKind"] = "terms"; m["appealBy"] = com.google.firebase.Timestamp(System.currentTimeMillis() / 1000 + 864000L, 0) }
                "off" -> m["status"] = "disabled"
                else -> { }
            }
            b.set(db.collection("users").document(g.targetUid), m, SetOptions.merge())
        }
        val delDoc = delC && g.type == "comment" && g.postId.isNotBlank() && g.commentId.isNotBlank()
        if (delDoc) {
            b.delete(db.collection("jobs").document(g.postId).collection("comments").document(g.commentId))
        }
        g.ids.forEach { id ->
            b.update(db.collection("reports").document(id), mapOf<String, Any>("status" to "resolved", "action" to act, "resolvedAt" to Timestamp.now()))
        }
        b.commit()
            .addOnSuccessListener {
                busy = false
                if (delDoc) db.collection("jobs").document(g.postId).update("commentCount", FieldValue.increment(-1))
                Toast.makeText(ctx, "Done", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { busy = false; Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show() }
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        viewUid?.let { (vu, vn) -> UserProfileFullDialog(vu, vn, onClose = { viewUid = null }) }
        viewing?.let { vg ->
            ReportViewDialog(vg, onClose = { viewing = null },
                onTake = { viewing = null; acting = vg },
                onDismissReport = { viewing = null; resolveOnly(vg) },
                onProfile = { if (vg.targetUid.isNotBlank()) viewUid = Pair(vg.targetUid, vg.name) })
        }
        acting?.let { gg ->
            ModActionDialog(gg, onClose = { acting = null }, onApply = { a, d, r, dc -> apply(gg, a, d, r, dc) })
        }
        Surface(modifier = Modifier.fillMaxSize(), color = RaBg) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Reports", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, "Close", tint = Color.White) }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RaChip("Comments (" + nComments + ")", tab == "comment", Modifier) { tab = "comment" }
                    RaChip("Accounts (" + nAccounts + ")", tab == "account", Modifier) { tab = "account" }
                    RaChip("Restricted (" + restr.size + ")", tab == "restricted", Modifier, RaOrange) { tab = "restricted" }
                    RaChip("Appeals (" + restr.count { it.appeal.isNotBlank() } + ")", tab == "appeals", Modifier, Color(0xFF6FE3A0)) { tab = "appeals" }
                }
                if (failed) Text("Couldn't load. Check the Firestore rules.", color = Color(0xFFFF8A80), fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (tab == "restricted" || tab == "appeals") {
                        if (if (tab == "appeals") restr.none { it.appeal.isNotBlank() } else restr.isEmpty()) item { Text(if (tab == "appeals") "No appeals yet." else "No restricted users.", color = RaDim, fontSize = 13.sp) }
                        items(if (tab == "appeals") restr.filter { it.appeal.isNotBlank() } else restr, key = { it.kind + it.uid }) { u ->
Column(Modifier.fillMaxWidth().background(RaCard, RoundedCornerShape(16.dp)).padding(16.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).background(RaOrange, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
            Text(u.nick.take(2).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(u.nick, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(
                    when (u.kind) { "mute" -> "MUTED"; "hold" -> "HELD"; else -> "DISABLED" },
                    color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(if (u.kind == "off") Color(0xFFE53935) else RaOrange, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                when (u.kind) {
                    "off" -> "Permanent"
                    "hold" -> "Held until " + java.text.SimpleDateFormat("yyyy", java.util.Locale.US).format(java.util.Date(u.until))
                    else -> raLeft(u.until - nowMs)
                },
                color = RaDim, fontSize = 13.sp
            )
        }
    }
    if (u.reason.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Text("Reason", color = RaDim, fontSize = 12.sp)
        Text(u.reason, color = Color.White, fontSize = 14.sp)
    }
    if (u.appeal.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth().background(Color(0xFF0B1020), RoundedCornerShape(10.dp)).padding(12.dp)) {
            Text("Appeal", color = Color(0xFF6FE3A0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(u.appeal, color = Color.White, fontSize = 14.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
        }
    }
    Spacer(Modifier.height(14.dp))
    RaChip(
        when (u.kind) { "mute" -> "Unmute"; "hold" -> "Unhold"; else -> "Enable account" },
        true, Modifier.fillMaxWidth()
    ) { if (!busy) lift(u) }
    Spacer(Modifier.height(8.dp))
    RaChip("Profile", false, Modifier.fillMaxWidth()) { viewUid = Pair(u.uid, u.nick) }
    Spacer(Modifier.height(8.dp))
    RaChip("Disable forever", false, Modifier.fillMaxWidth(), Color(0xFFFF8A80)) { if (!busy) FirebaseFirestore.getInstance().collection("users").document(u.uid).set(hashMapOf<String, Any>("status" to "disabled"), SetOptions.merge()) }
}
                        }
                    }
                    if (tab != "restricted" && tab != "appeals" && loaded && groups.isEmpty()) {
                        item { Text("No open reports.", color = RaDim, fontSize = 13.sp) }
                    }
                    items(if (tab == "restricted" || tab == "appeals") emptyList<RGroup>() else groups, key = { it.type + it.key }) { g ->
                        Column(Modifier.fillMaxWidth().background(RaCard, RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(g.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(g.ids.size.toString() + " report(s)", color = Color(0xFFFF8A80), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (g.type == "comment" && g.text.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(g.text, color = Color.White, fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            g.reasons.forEach { (r, n) -> Text(r + "  x" + n, color = RaDim, fontSize = 12.sp) }
                            g.notes.forEach { Text("Note: " + it, color = RaDim, fontSize = 12.sp) }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                RaChip("Take action", true, Modifier.weight(2f)) { if (!busy) acting = g }
                                RaChip("Dismiss", false, Modifier.weight(1f)) { if (!busy) resolveOnly(g) }
                                RaChip("View", false, Modifier.weight(1f)) { if (g.type == "comment") viewing = g else if (g.targetUid.isNotBlank()) viewUid = Pair(g.targetUid, g.name) }
                            }
                        }
                    }
                }
            }
        }
    }
}
