package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

internal data class AccountBlock(val status: String, val until: Long)

@Composable
internal fun rememberAccountBlock(): State<AccountBlock?> {
    var uid by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser?.takeIf { !it.isAnonymous }?.uid) }
    var raw by remember { mutableStateOf<Pair<String, Long>?>(null) }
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
        if (id == null) {
            onDispose { }
        } else {
            val reg = FirebaseFirestore.getInstance().collection("users").document(id)
                .addSnapshotListener { s, _ ->
                    val st = s?.getString("status") ?: "active"
                    val until = s?.getTimestamp("heldUntil")?.toDate()?.time ?: 0L
                    raw = st to until
                }
            onDispose { reg.remove() }
        }
    }

    LaunchedEffect(raw) {
        val r = raw
        if (r != null && r.first == "held") {
            val wait = r.second - System.currentTimeMillis()
            if (wait > 0) delay(wait + 500)
            now = System.currentTimeMillis()
        }
    }

    return remember {
        derivedStateOf<AccountBlock?> {
            val r = raw
            when {
                r == null -> null
                r.first == "disabled" -> AccountBlock("disabled", 0L)
                r.first == "held" && r.second > now -> AccountBlock("held", r.second)
                else -> null
            }
        }
    }
}

@Composable
internal fun BlockedScreen(b: AccountBlock) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = System.currentTimeMillis() } }
    val held = b.status == "held"
    val left = ((b.until - now) / 1000).coerceAtLeast(0)
    val d = left / 86400
    val h = (left % 86400) / 3600
    val m = (left % 3600) / 60
    val s = left % 60
    val clock = (if (d > 0) d.toString() + "d " else "") + String.format("%02d:%02d:%02d", h, m, s)

    Column(
        Modifier.fillMaxSize().background(Color(0xFF030A1E)).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (held) "Naka-hold ang account mo" else "Na-disable ang account mo",
            color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (held) "May report sa account mo na nire-review ng admin. Pansamantala kang hindi makakapag-post, comment, o like."
            else "Na-disable ang account na ito dahil sa paglabag sa community rules. Kung sa tingin mo ay may pagkakamali, mag-message sa Sal-Tech page namin sa Facebook.",
            color = Color(0xFF8FA3CC), fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center
        )
        if (held) {
            Spacer(Modifier.height(20.dp))
            Text("Babalik ang access mo sa:", color = Color(0xFF8FA3CC), fontSize = 12.sp)
            Text(clock, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(28.dp))
        Text(
            "Log out at mag-browse bilang guest",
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
