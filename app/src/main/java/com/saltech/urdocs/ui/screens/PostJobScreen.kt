package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.saltech.urdocs.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val jobTypes = listOf("Cashier","Sales Representative","Customer Service","Driver","Cook / Kitchen Staff","Security Guard","Construction Worker","Office Staff","Teacher","Nurse","Other (type your own)")
private val places = listOf("Manila, Philippines","Cebu City, Philippines","Davao City, Philippines","Valencia City, Bukidnon, Philippines","New York, USA","Dubai, UAE","Singapore","Tokyo, Japan","London, UK")

@Composable
fun PostJobScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    var title by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var whenHire by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }

    val tr = rememberInfiniteTransition(label = "glow")
    val p by tr.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "p"
    )
    val ph by tr.animateFloat(
        initialValue = 0f, targetValue = 6.2832f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "ph"
    )

    Box(Modifier.fillMaxSize().background(Color.Black)) {
    Canvas(Modifier.fillMaxSize()) { waves(ph, 0.5f) }
    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val s = maxWidth.value / 1024f
            fun d(px: Float): Dp = (px * s).dp
            val k = maxOf(1.15f, androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / (1536f * s))
            fun dy(px: Float): Dp = (px * s * k).dp
            val fs = maxOf(20f * s, 12f).sp

            Box(Modifier.fillMaxWidth().height(dy(1536f))) {
                Image(
                    painterResource(R.drawable.postjob_bg), null,
                    Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds
                )
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(Brush.radialGradient(
                        listOf(Color(0x5500FF99), Color.Transparent),
                        center = Offset(size.width * (0.15f + 0.7f * p), size.height * 0.25f),
                        radius = size.width * 0.7f))
                    drawRect(Brush.radialGradient(
                        listOf(Color(0x55FF2DAA), Color.Transparent),
                        center = Offset(size.width * (0.85f - 0.7f * p), size.height * 0.75f),
                        radius = size.width * 0.7f))
                }

                Canvas(Modifier.fillMaxSize()) { waves(ph, 0.16f) }
                PJField(title, { title = it }, "Select or enter the job type...", d(220f), dy(638f), d(650f), dy(58f), fs, jobTypes)
                PJField(loc, { loc = it }, "e.g. New York, USA", d(224f), dy(770f), d(646f), dy(58f), fs, places)
                PJField(contact, { contact = it }, "e.g. example@company.com", d(224f), dy(895f), d(706f), dy(58f), fs)
                PJField(address, { address = it }, "e.g. House No., Street, Barangay, City, State/Province, Country", d(224f), dy(1020f), d(706f), dy(58f), fs)
                PJField(whenHire, { whenHire = it }, "e.g. ASAP, Within this week, or specific date", d(224f), dy(1147f), d(706f), dy(58f), fs)

                Box(
                    Modifier.offset(d(96f), dy(1250f)).size(d(834f), dy(87f))
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = !sending) {
                            if (title.isBlank() || loc.isBlank() || contact.isBlank()) {
                                Toast.makeText(ctx, "Please fill in Job Type, Location and Contact", Toast.LENGTH_SHORT).show()
                            } else {
                                sending = true
                                submitPostJob(
                                    ctx, title.trim(), loc.trim(), contact.trim(),
                                    address.trim(), whenHire.trim()
                                ) { ok ->
                                    sending = false
                                    if (ok) onBack()
                                }
                            }
                        }
                )
            }
        }
    }
    }
}

@Composable
private fun PJField(
    value: String, onChange: (String) -> Unit, hint: String,
    x: Dp, y: Dp, w: Dp, h: Dp, fs: androidx.compose.ui.unit.TextUnit,
    options: List<String> = emptyList()
) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.offset(x, y).size(w + h * 1.1f, h)) {
        Box(
            Modifier.width(w).fillMaxHeight()
                .clip(RoundedCornerShape(h / 3))
                .background(Color(0xFF0B1B24))
                .border(1.dp, Color(0xFF2A4752), RoundedCornerShape(h / 3))
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) Text(hint, color = Color(0xFF6F8794), fontSize = fs, maxLines = 1, fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif)
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = TextStyle(color = Color(0xFFE6F1F5), fontSize = fs, fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif),
                cursorBrush = SolidColor(Color(0xFF35F2A0)),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (options.isNotEmpty()) {
            Box(Modifier.align(Alignment.CenterEnd).size(h * 1.1f, h).clickable { open = true })
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                options.forEach { o ->
                    DropdownMenuItem(text = { Text(o) }, onClick = { onChange(o); open = false })
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.waves(ph: Float, a: Float) {
    val w = size.width
    val h = size.height
    for (i in 0 until 3) {
        val base = h * (0.45f + 0.17f * i)
        val amp = h * (0.035f + 0.01f * i)
        val path = androidx.compose.ui.graphics.Path()
        path.moveTo(0f, h)
        path.lineTo(0f, base)
        var x = 0f
        while (x <= w) {
            val y = base + amp * kotlin.math.sin((x / w) * 6.2832f * (1.2f + 0.4f * i) + ph * (if (i % 2 == 0) 1f else -1f) + i)
            path.lineTo(x, y)
            x += 8f
        }
        path.lineTo(w, h)
        path.close()
        val c = if (i % 2 == 0) Color(0xFF00FF99) else Color(0xFFFF2DAA)
        drawPath(path, Brush.verticalGradient(listOf(c.copy(alpha = a), Color.Transparent), startY = base - amp, endY = base + h * 0.3f))
    }
}

private fun submitPostJob(
    ctx: android.content.Context,
    title: String, loc: String, contact: String,
    address: String, whenHire: String,
    onDone: (Boolean) -> Unit
) {
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    fun fail(msg: String) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
        onDone(false)
    }

    fun go(uid: String) {
        val limRef = db.collection("limits").document(uid)
        limRef.get().addOnSuccessListener { snap ->
            val now = System.currentTimeMillis()
            val count = snap.getLong("count") ?: 0L
            val start = snap.getTimestamp("windowStart")?.toDate()?.time ?: 0L
            val expired = snap.exists() && now > start + 24L * 3600 * 1000

            if (snap.exists() && !expired && count >= 3) {
                fail("Naabot mo na ang 3 posts ngayong 24 oras luv. Balik ka bukas!")
                return@addOnSuccessListener
            }

            val sub = hashMapOf<String, Any>(
                "jobType" to title.take(100),
                "location" to loc.take(120),
                "contact" to contact.take(120),
                "address" to address.take(200),
                "whenToHire" to whenHire.take(80),
                "status" to "pending",
                "uid" to uid,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            val ts = com.google.firebase.firestore.FieldValue.serverTimestamp()
            val batch = db.batch()
            batch.set(db.collection("job_submissions").document(), sub)
            when {
                !snap.exists() || expired -> batch.set(
                    limRef,
                    hashMapOf<String, Any>("count" to 1L, "windowStart" to ts, "last" to ts)
                )
                else -> batch.update(
                    limRef,
                    mapOf<String, Any>("count" to count + 1, "last" to ts)
                )
            }
            batch.commit()
                .addOnSuccessListener {
                    Toast.makeText(ctx, "Naipadala! Hihintayin ang approval", Toast.LENGTH_LONG).show()
                    onDone(true)
                }
                .addOnFailureListener { fail("Hindi na-send, subukan ulit luv") }
        }.addOnFailureListener { fail("Walang connection luv, subukan ulit") }
    }

    val u = auth.currentUser
    if (u != null) go(u.uid)
    else auth.signInAnonymously()
        .addOnSuccessListener { go(it.user!!.uid) }
        .addOnFailureListener { fail("Hindi maka-connect luv, subukan ulit") }
}
