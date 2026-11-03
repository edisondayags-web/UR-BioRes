package com.saltech.urdocs.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.WriteBatch

private val RaBg = Color(0xFF0B1020)
private val RaCard = Color(0xFF121A33)
private val RaDim = Color(0xFF9AA4B2)
private val RaBlue = Color(0xFF4C8DFF)
private val RaRed = Color(0xFFC62828)

private class RGroup(
    val key: String, val type: String, val targetUid: String, val name: String,
    val postId: String, val commentId: String, val text: String,
    val ids: List<String>, val reasons: List<Pair<String, Int>>, val notes: List<String>
)

@Composable
private fun RBtn(label: String, bg: Color, modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(8.dp)).background(bg)
            .clickable(enabled = enabled) { onClick() }.padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
}

@Composable
internal fun ReportsDialog(onClose: () -> Unit) {
    val ctx = LocalContext.current
    var rows by remember { mutableStateOf<List<Pair<String, Map<String, Any?>>>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("comment") }
    var busy by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    DisposableEffect(Unit) {
        val reg = FirebaseFirestore.getInstance().collection("reports").whereEqualTo("status", "open")
            .addSnapshotListener { snap, err ->
                if (err != null) { failed = true; return@addSnapshotListener }
                rows = (snap?.documents ?: emptyList()).map { it.id to (it.data ?: emptyMap<String, Any?>()) }
                loaded = true
            }
        onDispose { reg.remove() }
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

    fun setStatus(b: WriteBatch, uid: String, status: String, secs: Long) {
        if (uid.isBlank()) return
        val m = hashMapOf<String, Any>("status" to status)
        if (status == "held") m["heldUntil"] = Timestamp(Timestamp.now().seconds + secs, 0)
        b.set(FirebaseFirestore.getInstance().collection("users").document(uid), m, SetOptions.merge())
    }

    fun resolve(g: RGroup, action: String, msg: String, extra: (WriteBatch) -> Unit, after: () -> Unit = {}) {
        busy = true
        val db = FirebaseFirestore.getInstance()
        val b = db.batch()
        extra(b)
        g.ids.forEach { id ->
            b.update(db.collection("reports").document(id), mapOf<String, Any>("status" to "resolved", "action" to action, "resolvedAt" to Timestamp.now()))
        }
        b.commit()
            .addOnSuccessListener { busy = false; after(); Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { busy = false; Toast.makeText(ctx, "Failed, check rules/login", Toast.LENGTH_SHORT).show() }
    }

    fun delComment(b: WriteBatch, g: RGroup) {
        if (g.postId.isBlank() || g.commentId.isBlank()) return
        b.delete(FirebaseFirestore.getInstance().collection("jobs").document(g.postId).collection("comments").document(g.commentId))
    }

    fun decCount(g: RGroup) {
        if (g.postId.isBlank()) return
        FirebaseFirestore.getInstance().collection("jobs").document(g.postId).update("commentCount", FieldValue.increment(-1))
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        confirm?.let { (msg, act) ->
            AlertDialog(
                onDismissRequest = { confirm = null },
                title = { Text("Sigurado ka?") },
                text = { Text(msg) },
                confirmButton = { TextButton(onClick = { confirm = null; act() }) { Text("Oo") } },
                dismissButton = { TextButton(onClick = { confirm = null }) { Text("Cancel") } }
            )
        }
        Surface(modifier = Modifier.fillMaxSize(), color = RaBg) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Reports", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, "Close", tint = Color.White) }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("comment" to ("Comments (" + nComments + ")"), "account" to ("Accounts (" + nAccounts + ")")).forEach { (k, label) ->
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (tab == k) RaBlue else RaCard)
                                .clickable { tab = k }.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    }
                }
                if (failed) Text("Hindi ma-load. Check ang Firestore rules.", color = Color(0xFFFF8A80), fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (loaded && groups.isEmpty()) {
                        item { Text("Walang open reports.", color = RaDim, fontSize = 13.sp) }
                    }
                    items(groups, key = { it.type + it.key }) { g ->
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
                            if (g.type == "comment") {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    RBtn("Delete", RaRed, Modifier.weight(1f), !busy) {
                                        confirm = Pair("Burahin ang comment na ito?", {
                                            resolve(g, "deleted", "Comment deleted", { b -> delComment(b, g) }, { decCount(g) })
                                        })
                                    }
                                    RBtn("Delete + Hold 3d", Color(0xFFEF6C00), Modifier.weight(1f), !busy) {
                                        confirm = Pair("Burahin ang comment at i-hold si " + g.name + " ng 3 araw?", {
                                            resolve(g, "deleted_held", "Deleted and held", { b -> delComment(b, g); setStatus(b, g.targetUid, "held", 3L * 86400) }, { decCount(g) })
                                        })
                                    }
                                    RBtn("Dismiss", Color(0xFF33405E), Modifier.weight(1f), !busy) {
                                        resolve(g, "dismissed", "Dismissed", { })
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("24h" to 1L, "3d" to 3L, "7d" to 7L).forEach { (lb, days) ->
                                        RBtn("Hold " + lb, Color(0xFFEF6C00), Modifier.weight(1f), !busy) {
                                            confirm = Pair("I-hold si " + g.name + " ng " + lb + "?", {
                                                resolve(g, "held_" + lb, "Held " + lb, { b -> setStatus(b, g.targetUid, "held", days * 86400) })
                                            })
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    RBtn("Disable permanently", RaRed, Modifier.weight(1f), !busy) {
                                        confirm = Pair("I-disable nang permanente si " + g.name + "?", {
                                            resolve(g, "disabled", "Account disabled", { b -> setStatus(b, g.targetUid, "disabled", 0L) })
                                        })
                                    }
                                    RBtn("Dismiss", Color(0xFF33405E), Modifier.weight(1f), !busy) {
                                        resolve(g, "dismissed", "Dismissed", { })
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
