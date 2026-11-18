package com.saltech.urdocs.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

internal data class AccountBlock(val status: String, val until: Long, val reason: String, val terms: Boolean = false, val appealed: Boolean = false)
internal data class ModNotice(val id: String, val action: String, val reason: String, val until: Long)
internal data class AcctUi(val block: AccountBlock?, val notice: ModNotice?)

internal object ModState {
    var muteUntil by mutableStateOf(0L)
    var acked by mutableStateOf("")
    fun load(ctx: Context, uid: String) {
        acked = ctx.getSharedPreferences("ur_mod", Context.MODE_PRIVATE).getString("acked_" + uid, "") ?: ""
    }
    fun ack(ctx: Context, uid: String, id: String) {
        ctx.getSharedPreferences("ur_mod", Context.MODE_PRIVATE).edit().putString("acked_" + uid, id).apply()
        acked = id
    }
}

private data class RawAcct(
    val status: String, val heldUntil: Long, val muteUntil: Long,
    val action: String, val reason: String, val modId: String, val terms: Boolean = false, val appealed: Boolean = false, val appealBy: Long = 0L
)

private fun fmtLeft(left: Long): String {
    val d = left / 86400
    val h = (left % 86400) / 3600
    val m = (left % 3600) / 60
    val s = left % 60
    return (if (d > 0) d.toString() + "d " else "") + String.format("%02d:%02d:%02d", h, m, s)
}

@Composable
internal fun rememberAccountState(): State<AcctUi> {
    val ctx = LocalContext.current
    var uid by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser?.takeIf { !it.isAnonymous }?.uid) }
    var raw by remember { mutableStateOf<RawAcct?>(null) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    DisposableEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val l = FirebaseAuth.AuthStateListener { a -> uid = a.currentUser?.takeIf { !it.isAnonymous }?.uid }
        auth.addAuthStateListener(l)
        onDispose { auth.removeAuthStateListener(l) }
    }

    DisposableEffect(uid) {
        val id = uid
        raw = null
        ModState.muteUntil = 0L
        if (id == null) {
            ModState.acked = ""
            onDispose { }
        } else {
            ModState.load(ctx, id)
            val reg = FirebaseFirestore.getInstance().collection("users").document(id)
                .addSnapshotListener { s, _ ->
                    if (s == null) return@addSnapshotListener
                    val r = RawAcct(
                        s.getString("status") ?: "active",
                        s.getTimestamp("heldUntil")?.toDate()?.time ?: 0L,
                        s.getTimestamp("muteUntil")?.toDate()?.time ?: 0L,
                        s.getString("modAction") ?: "",
                        s.getString("modReason") ?: "",
                        s.getString("modId") ?: "", s.getString("holdKind") == "terms", !s.getString("appealMsg").isNullOrBlank(), s.getTimestamp("appealBy")?.toDate()?.time ?: 0L
                    )
                    raw = r
                    ModState.muteUntil = r.muteUntil
                }
            onDispose { reg.remove() }
        }
    }

    LaunchedEffect(raw) {
        val r = raw
        if (r != null) {
            val t = System.currentTimeMillis()
            val next = listOf(r.heldUntil, r.muteUntil).filter { it > t }.minOrNull()
            if (next != null) {
                delay(next - t + 500)
                now = System.currentTimeMillis()
            }
        }
    }

    return remember {
        derivedStateOf<AcctUi> {
            val r = raw
            if (r == null) AcctUi(null, null) else {
                val block = when {
                    r.status == "disabled" -> AccountBlock("disabled", 0L, r.reason)
                    r.status == "held" && r.terms && !r.appealed && r.appealBy > 0L && r.appealBy < now && r.heldUntil > now -> AccountBlock("disabled", 0L, r.reason)
                    r.status == "held" && r.heldUntil > now -> AccountBlock("held", r.heldUntil, r.reason, r.terms, r.appealed)
                    else -> null
                }
                val notice = if (block == null && r.modId.isNotEmpty() && r.modId != ModState.acked &&
                    (r.action == "warn" || (r.action == "mute" && r.muteUntil > now))
                ) ModNotice(r.modId, r.action, r.reason, r.muteUntil) else null
                AcctUi(block, notice)
            }
        }
    }
}

@Composable
internal fun BlockedScreen(b: AccountBlock) {
    if (b.terms) { TermsHoldScreen(b); return }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = System.currentTimeMillis() } }
    val held = b.status == "held"
    val left = ((b.until - now) / 1000).coerceAtLeast(0)

    Column(
        Modifier.fillMaxSize().background(Color(0xFF030A1E)).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (held) "Your account is on hold" else "Your account is disabled",
            color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        if (b.reason.isNotBlank()) {
            Text("Reason: " + b.reason, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
        }
        Text(
            if (held) "You can't post, comment, or like until the timer ends. Be respectful and your access will return automatically."
            else "This account was disabled for breaking the community rules. If you think this is a mistake, message the Sal-Tech page on Facebook.",
            color = Color(0xFF8FA3CC), fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center
        )
        if (held) {
            Spacer(Modifier.height(20.dp))
            Text("Access returns in:", color = Color(0xFF8FA3CC), fontSize = 12.sp)
            Text(fmtLeft(left), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(28.dp))
        Text(
            "Log out and browse as guest",
            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1A5CFF))
                .clickable {
                    val fa = FirebaseAuth.getInstance()
                    fa.signOut()
                    fa.signInAnonymously()
                }.padding(vertical = 14.dp)
        )
    }
}

@Composable
internal fun ModNoticeDialog(n: ModNotice) {
    val ctx = LocalContext.current
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    val mute = n.action == "mute"
    LaunchedEffect(Unit) { while (mute) { delay(1000); now = System.currentTimeMillis() } }
    val left = ((n.until - now) / 1000).coerceAtLeast(0)
    val body = buildAnnotatedString {
        append(if (mute) "We disabled your comments because: " else "We received a report about your activity: ")
        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Medium)) {
            append(n.reason.ifBlank { "community rule violation" })
        }
        append(if (mute) ". Be polite and you can comment again in:" else ". Please be respectful to everyone. Repeated reports may lead to a stricter action.")
    }
    Dialog(onDismissRequest = { }, properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF0B1330)).padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF14336E)), contentAlignment = Alignment.Center) {
                Text("!", color = Color(0xFFB5D4F4), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                if (mute) "Comments disabled" else "Warning",
                color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(body, color = Color(0xFF8FA3CC), fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
            if (mute) {
                Spacer(Modifier.height(12.dp))
                Text(fmtLeft(left), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Okay, I understand",
                color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1A5CFF))
                    .clickable { ModState.ack(ctx, JobSocial.uid() ?: "", n.id) }.padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
internal fun TermsHoldScreen(b: AccountBlock) {
    val ctx = LocalContext.current
    var form by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    var err by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(b.appealed) }
    Column(Modifier.fillMaxSize().background(Color(0xFF030A1E)).padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Account On Hold", color = Color(0xFFF5B73D), fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Text("Your account has been placed on hold due to " + b.reason.ifBlank { "a violation" } + " which violates our Terms and conditions.", color = Color.White, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text("If you believe this was a mistake or unintentional, you may submit an appeal within 10 days.", color = Color(0xFF8FA3CC), fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text("If no appeal is submitted within 10 days, your account will be automatically deleted and you will no longer be able to log in.", color = Color(0xFF8FA3CC), fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Text("Log out and browse as guest", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1A5CFF)).clickable { val fa = FirebaseAuth.getInstance(); fa.signOut(); fa.signInAnonymously() }.padding(14.dp))
        Text("Or", color = Color(0xFF8FA3CC), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
        if (sent) {
            Text("Appeal sent. We'll update you here.", color = Color(0xFF6FE3A0), fontSize = 14.sp, textAlign = TextAlign.Center)
        } else if (!form) {
            Text("Appeal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1A5CFF)).clickable { form = true }.padding(vertical = 14.dp))
        } else {
            androidx.compose.material3.OutlinedTextField(value = msg, onValueChange = { msg = it; err = false }, placeholder = { Text("Tell us what happened") }, modifier = Modifier.fillMaxWidth())
            if (err) Text("Write a short message first", color = Color(0xFFFF7B7B), fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Text("Send appeal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1A5CFF)).clickable {
                    if (msg.isBlank()) { err = true } else {
                        val u = FirebaseAuth.getInstance().currentUser?.uid
                        if (u != null) FirebaseFirestore.getInstance().collection("users").document(u)
                            .set(hashMapOf<String, Any>("appealMsg" to msg.trim().take(300), "appealAt" to com.google.firebase.Timestamp.now()), com.google.firebase.firestore.SetOptions.merge())
                            .addOnSuccessListener { sent = true }
                            .addOnFailureListener { android.widget.Toast.makeText(ctx, "Failed, try again", android.widget.Toast.LENGTH_SHORT).show() }
                    }
                }.padding(vertical = 14.dp))
        }
        Spacer(Modifier.height(28.dp))
    }
}
