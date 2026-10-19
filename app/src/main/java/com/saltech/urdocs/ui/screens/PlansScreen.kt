package com.saltech.urdocs.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.saltech.urdocs.UnlockVerifier
import android.provider.Settings
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private const val PLAN_FB_URL = "https://www.facebook.com/profile.php?id=61594343492430"
private val PBlue = Color(0xFF2F7BFF)
private val PBlueLight = Color(0xFF4C8DFF)
private val PCardBorder = Brush.linearGradient(listOf(Color(0xFF1E5BFF), Color(0xFF3D9BFF)))

object JrStore {
    private const val P = "ur_jr"
    private const val WINDOW_MS = 30L * 60L * 60L * 1000L // 30 oras
    @Volatile private var synced = false
    @Volatile private var syncing = false
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun save(c: Context, code: String) {
        c.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putString("code", code).apply()
    }
    private fun saved(c: Context): String =
        c.getSharedPreferences(P, Context.MODE_PRIVATE).getString("code", "") ?: ""
    fun daysLeft(c: Context): Int {
        val s = saved(c)
        if (s.isEmpty()) return 0
        val d = UnlockVerifier.expiryOf(c, s, "JR") ?: return 0
        return maxOf(0, d - UnlockVerifier.todayDay() + 1)
    }
    fun isActive(c: Context): Boolean = daysLeft(c) > 0
    fun limit(c: Context): Int = if (isActive(c)) 5 else 2

    private fun deviceId(c: Context): String {
        val raw = Settings.Secure.getString(c.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
        val b = MessageDigest.getInstance("SHA-256").digest(("urjr-" + raw).toByteArray())
        return b.joinToString("") { "%02x".format(it) }
    }
    private fun winStart(c: Context): Long {
        val s = c.getSharedPreferences(P, Context.MODE_PRIVATE).getLong("win_start", 0L)
        val d = System.currentTimeMillis() - s
        return if (s > 0L && d >= 0L && d < WINDOW_MS) s else 0L
    }
    private fun used(c: Context): Int =
        if (winStart(c) == 0L) 0 else c.getSharedPreferences(P, Context.MODE_PRIVATE).getInt("win_count", 0)

    private fun push(app: Context, start: Long, count: Int) {
        scope.launch {
            try {
                FirebaseFirestore.getInstance().collection("device_quota").document(deviceId(app))
                    .set(mapOf("winStart" to start, "winCount" to count)).await()
            } catch (e: Exception) { }
        }
    }

    fun sync(c: Context) {
        if (syncing) return
        syncing = true
        val app = c.applicationContext
        scope.launch {
            try {
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser == null) auth.signInAnonymously().await()
                val ref = FirebaseFirestore.getInstance().collection("device_quota").document(deviceId(app))
                val snap = ref.get().await()
                val rs = snap.getLong("winStart") ?: 0L
                val rc = (snap.getLong("winCount") ?: 0L).toInt()
                val now = System.currentTimeMillis()
                val remoteOk = rs > 0L && now - rs >= 0L && now - rs < WINDOW_MS
                val ls = winStart(app)
                val lc = used(app)
                val start: Long
                val count: Int
                if (remoteOk && ls > 0L) { start = minOf(rs, ls); count = maxOf(rc, lc) }
                else if (remoteOk) { start = rs; count = rc }
                else { start = ls; count = if (ls > 0L) lc else 0 }
                app.getSharedPreferences(P, Context.MODE_PRIVATE).edit()
                    .putLong("win_start", start).putInt("win_count", count).apply()
                if (start > 0L && (!remoteOk || count != rc || start != rs)) push(app, start, count)
                synced = true
            } catch (e: Exception) {
            } finally { syncing = false }
        }
    }

    fun canSearch(c: Context): Boolean {
        if (!synced) { sync(c); return false }
        return used(c) < limit(c)
    }
    fun tryConsume(c: Context): Boolean {
        if (!canSearch(c)) return false
        val now = System.currentTimeMillis()
        val start = winStart(c).let { if (it == 0L) now else it }
        val count = used(c) + 1
        c.getSharedPreferences(P, Context.MODE_PRIVATE).edit()
            .putLong("win_start", start).putInt("win_count", count).apply()
        push(c.applicationContext, start, count)
        return true
    }
    fun resetText(c: Context): String {
        val s = winStart(c)
        val left = if (s == 0L) 0L else maxOf(0L, s + WINDOW_MS - System.currentTimeMillis())
        val h = left / 3600000L
        val m = (left / 60000L) % 60L
        return if (h > 0L) h.toString() + "h " + m + "m" else m.toString() + "m"
    }
}

@Composable
fun PlansFlow(onDismiss: () -> Unit) {
    var step by remember { mutableStateOf("plans") }
    when (step) {
        "plans" -> PlansDialog(onDismiss = onDismiss, onPick = { step = it })
        "PRO" -> UpgradeDialog(onDismiss = onDismiss)
        else -> PlanUnlockDialog(kind = step, onDismiss = onDismiss)
    }
}

@Composable
private fun CrownIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.08f, h * 0.78f)
            lineTo(w * 0.04f, h * 0.28f)
            lineTo(w * 0.30f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.70f, h * 0.52f)
            lineTo(w * 0.96f, h * 0.28f)
            lineTo(w * 0.92f, h * 0.78f)
            close()
        }
        drawPath(p, PBlue, style = Stroke(width = w * 0.07f, join = StrokeJoin.Round))
        drawLine(PBlue, Offset(w * 0.08f, h * 0.92f), Offset(w * 0.92f, h * 0.92f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
    }
}

@Composable
private fun ShieldIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.92f, h * 0.2f)
            lineTo(w * 0.92f, h * 0.52f)
            quadraticBezierTo(w * 0.92f, h * 0.82f, w * 0.5f, h * 0.97f)
            quadraticBezierTo(w * 0.08f, h * 0.82f, w * 0.08f, h * 0.52f)
            lineTo(w * 0.08f, h * 0.2f)
            close()
        }
        drawPath(p, PBlue, style = Stroke(width = w * 0.09f, join = StrokeJoin.Round))
    }
}

@Composable
private fun PlansDialog(onDismiss: () -> Unit, onPick: (String) -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF030814), Color(0xFF061330), Color(0xFF030814))))
        ) {
            PremiumWaveBackground()
            Column(
                Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text("UR", color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.Black)
                    Text("\u2726", color = PBlueLight, fontSize = 22.sp)
                }
                Text("JobRes", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(26.dp))
                Text("Choose Your Plan", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("Unlock more tools for your career", color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(22.dp))

                PlanCard("PRO", "\u20B150", "LIFETIME", "All resume, biodata, and letter templates. Permanent access.", "Get PRO", false,
                    { CrownIcon(Modifier.size(32.dp)) }) { onPick("PRO") }
                Spacer(Modifier.height(16.dp))
                PlanCard("JOB RESEARCHER", "\u20B150", "30 DAYS", "5 searches per 30 hours while your plan is active.", "Get JR", false,
                    { Icon(Icons.Outlined.Search, null, tint = PBlue, modifier = Modifier.size(32.dp)) }) { onPick("JR") }
                Spacer(Modifier.height(16.dp))
                PlanCard("BUNDLE", "\u20B199", "PRO + JR", "Lifetime PRO templates + 30 days of Job Researcher. Save \u20B11.", "Get Bundle", true,
                    {
                        Box(Modifier.size(38.dp)) {
                            CrownIcon(Modifier.size(24.dp).align(Alignment.TopStart))
                            Icon(Icons.Outlined.Search, null, tint = PBlue, modifier = Modifier.size(24.dp).align(Alignment.BottomEnd))
                        }
                    }) { onPick("BUNDLE") }

                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShieldIcon(Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Bayad via GCash", color = Color.White, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun PlanCard(
    title: String, price: String, term: String, desc: String, button: String,
    best: Boolean, icon: @Composable () -> Unit, onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF07122B), Color(0xFF0A1A3E))))
            .border(if (best) 2.dp else 1.5.dp, PCardBorder, shape)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier.size(58.dp).clip(RoundedCornerShape(14.dp))
                        .background(Color(0x1F2F7BFF))
                        .border(1.5.dp, PBlue, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) { icon() }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(price, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                        Text("  \u00B7  ", color = Color.White, fontSize = 16.sp)
                        Text(term, color = Color.White, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(desc, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            val bShape = RoundedCornerShape(26.dp)
            Box(
                Modifier.fillMaxWidth().height(50.dp).clip(bShape)
                    .then(if (best) Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF1E5BFF), Color(0xFF3D9BFF)))) else Modifier)
                    .border(1.5.dp, PBlue, bShape)
                    .clickable { onClick() },
                contentAlignment = Alignment.Center
            ) { Text(button + "  \u2192", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        }
        if (best) {
            Row(
                Modifier.align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(bottomStart = 14.dp, topEnd = 18.dp))
                    .background(Color(0xFF0E2A66))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("\u2605", color = PBlueLight, fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Text("BEST VALUE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun PlanUnlockDialog(kind: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val order = remember { UnlockVerifier.orderCode(ctx) }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    val isBundle = kind == "BUNDLE"
    val title = when {
        done -> "Na-unlock na luv!"
        isBundle -> "Bundle \u20B199"
        else -> "Job Researcher \u20B150"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (done) {
                    Text(
                        if (isBundle) "Unlocked na ang PRO templates at Job Researcher (" + JrStore.daysLeft(ctx) + " araw)."
                        else "Job Researcher active pa ng " + JrStore.daysLeft(ctx) + " araw. 5 searches kada 30 oras."
                    )
                } else {
                    Text(if (isBundle) "PRO lifetime + 30 araw na Job Researcher." else "30 araw, 5 searches kada 30 oras.", fontSize = 13.sp)
                    Text(order, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    OutlinedButton(onClick = {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("UR", order + " " + kind))
                        Toast.makeText(ctx, "Code copied. I-paste sa chat namin.", Toast.LENGTH_LONG).show()
                        val i = Intent(Intent.ACTION_VIEW, Uri.parse(PLAN_FB_URL))
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { ctx.startActivity(i) } catch (e: Exception) {}
                    }, modifier = Modifier.fillMaxWidth()) { Text("Copy code & chat our Page") }
                    Text("Nakuha mo na ang unlock code? I-paste dito:", fontSize = 13.sp)
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it; error = false },
                        singleLine = true,
                        isError = error,
                        label = { Text("Unlock Code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error) Text("Ooppsss Mali o expired na luv?", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Button(onClick = {
                        val clean = code.trim().uppercase().replace(" ", "")
                        val day = UnlockVerifier.expiryOf(ctx, clean, kind)
                        if (day != null && UnlockVerifier.todayDay() <= day) {
                            if (isBundle) {
                                ProStore.save(ctx, UnlockVerifier.unlockCodeFor(order, "PRO"))
                                JrStore.save(ctx, UnlockVerifier.expiringCodeFor(order, "JR", day))
                            } else {
                                JrStore.save(ctx, clean)
                            }
                            done = true
                        } else error = true
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF), contentColor = Color.White)) { Text("Unlock") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
