package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBackIosNew
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

private val PjBlue = Color(0xFF2F6BFF)
private val PjBlueText = Color(0xFF2E8BFF)
private val PjCard = Color(0xFF030A1E)
private val PjHint = Color(0xFF7F8AA3)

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

    val tr = rememberInfiniteTransition(label = "pj")
    val ph by tr.animateFloat(
        initialValue = 0f, targetValue = 6.2832f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "ph"
    )

    fun submit() {
        if (title.isBlank() || loc.isBlank() || contact.isBlank()) {
            Toast.makeText(ctx, "Fill in Job Title, Location at Contact luv", Toast.LENGTH_SHORT).show()
        } else {
            sending = true
            submitPostJob(ctx, title.trim(), loc.trim(), contact.trim(), address.trim(), whenHire.trim()) { ok ->
                sending = false
                if (ok) onBack()
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Canvas(Modifier.fillMaxSize()) { pjLines(ph) }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val s = minOf(maxWidth.value / 941f, maxHeight.value / 1700f)
            fun d(px: Float): Dp = (px * s).dp
            fun f(px: Float): TextUnit = (px * s).sp

            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(d(120f)))
                Box(
                    Modifier.size(d(150f)).clip(CircleShape)
                        .background(Color(0xFF050B1F))
                        .border(maxOf(1f, 1.5f * s).dp, Color(0x553D6BFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.WorkOutline, null, tint = Color.White,
                        modifier = Modifier.size(d(86f))
                            .graphicsLayer(alpha = 0.99f)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    Brush.linearGradient(listOf(Color(0xFF2F8CFF), Color(0xFF9B5CFF))),
                                    blendMode = BlendMode.SrcIn
                                )
                            }
                    )
                }

                val titleText = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append("POST A ") }
                    val g = "JOB HERE"
                    g.forEachIndexed { i, ch ->
                        withStyle(SpanStyle(color = lerp(Color(0xFF2F8CFF), Color(0xFFA855F7), i / (g.length - 1f)))) {
                            append(ch)
                        }
                    }
                }
                Text(titleText, fontSize = f(76f), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
                Text("Help someone find their next opportunity.", color = Color.White, fontSize = f(30f), maxLines = 1, textAlign = TextAlign.Center)
                Spacer(Modifier.height(d(25f)))
                Box(
                    Modifier.width(d(165f)).height(maxOf(1.5f, 3f * s).dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2F8CFF), Color(0xFFD65CFF))))
                )
                Spacer(Modifier.height(d(34f)))
                Text("Join our team \u2014 we help people find work.", color = PjBlueText, fontSize = f(26f), maxLines = 1, textAlign = TextAlign.Center)
                Spacer(Modifier.height(d(53f)))

                PJInput("Job Title / Position", "e.g. Sales Assistant", title, { title = it }, Icons.Outlined.WorkOutline, s)
                Spacer(Modifier.height(d(37f)))
                PJInput("Location", "City, State / Province, Country", loc, { loc = it }, Icons.Outlined.LocationOn, s)
                Spacer(Modifier.height(d(37f)))
                PJInput("Contact / Email", "Phone number or email", contact, { contact = it }, Icons.Outlined.Phone, s)
                Spacer(Modifier.height(d(37f)))
                PJInput("Complete Address", "Street, city, region, country", address, { address = it }, Icons.Outlined.Home, s)
                Spacer(Modifier.height(d(37f)))
                PJInput("When to Hire", "e.g. ASAP, within this week, or a date", whenHire, { whenHire = it }, Icons.Outlined.CalendarMonth, s)

                Spacer(Modifier.height(d(65f)))
                Box(
                    Modifier.width(d(805f)).height(d(110f))
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0A5CFF), Color(0xFF7A5CFF), Color(0xFFC25CFF))))
                        .clickable(enabled = !sending) { submit() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(d(22f))) {
                        Icon(Icons.Outlined.Send, null, tint = Color.White, modifier = Modifier.size(d(46f)))
                        Text(if (sending) "SENDING..." else "POST JOB", color = Color.White, fontSize = f(36f), fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(d(34f)))
                Text("Help connect people with opportunities worldwide.", color = PjBlueText, fontSize = f(24f), maxLines = 1, textAlign = TextAlign.Center)
                Spacer(Modifier.height(d(80f)))
            }

            Box(
                Modifier.offset(d(52f), d(79f)).size(d(86f)).clip(CircleShape)
                    .border(maxOf(1f, 2.5f * s).dp, PjBlue, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.ArrowBackIosNew, null, tint = PjBlue, modifier = Modifier.size(d(38f)))
            }
        }
    }
}

@Composable
private fun PJInput(
    label: String, hint: String, value: String, onChange: (String) -> Unit,
    icon: ImageVector, s: Float
) {
    val fr = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape((50f * s).dp)
    Row(
        modifier = Modifier
            .width((805f * s).dp).height((138f * s).dp)
            .clip(shape)
            .background(PjCard)
            .border(maxOf(1f, (if (focused) 3.5f else 2.5f) * s).dp, if (focused) Color(0xFF5B9BFF) else PjBlue, shape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fr.requestFocus() }
            .padding(start = (48f * s).dp, end = (36f * s).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = PjBlue, modifier = Modifier.size((52f * s).dp))
        Spacer(Modifier.width((39f * s).dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = Color.White, fontSize = (26f * s).sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Spacer(Modifier.height((6f * s).dp))
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = (25f * s).sp),
                cursorBrush = SolidColor(PjBlueText),
                modifier = Modifier.fillMaxWidth().focusRequester(fr).onFocusChanged { focused = it.isFocused },
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) Text(hint, color = PjHint, fontSize = (25f * s).sp, maxLines = 1)
                        inner()
                    }
                }
            )
        }
    }
}

private fun DrawScope.pjLines(ph: Float) {
    val w = size.width
    val h = size.height
    val st = Stroke(width = 1.dp.toPx())

    // blue lines, kaliwang taas
    for (i in 0 until 8) {
        val t = i / 7f
        val a = h * (0.03f + 0.075f * t)
        val b = w * (0.14f + 0.40f * t)
        val wob = kotlin.math.sin(ph + i * 0.6f) * w * 0.012f
        val path = Path()
        path.moveTo(0f, a)
        path.cubicTo(w * 0.10f + wob, a * 0.55f, b * 0.55f, h * 0.012f * (1f - t) + wob, b, 0f)
        drawPath(
            path,
            Brush.linearGradient(
                listOf(Color(0xFF2F8CFF).copy(alpha = 0.6f), Color.Transparent),
                start = Offset(0f, 0f), end = Offset(w * 0.5f, h * 0.12f)
            ),
            style = st
        )
    }

    // pink/purple lines, kanang baba
    for (i in 0 until 10) {
        val y0 = h * (0.84f + 0.013f * i)
        val xe = w * (0.42f + 0.035f * i)
        val wob = kotlin.math.sin(ph * (if (i % 2 == 0) 1f else -1f) + i * 0.5f) * h * 0.008f
        val path = Path()
        path.moveTo(w, y0)
        path.cubicTo(w * 0.90f, y0 + h * 0.03f + wob, xe + w * 0.25f, h * 0.985f - wob, xe, h)
        drawPath(
            path,
            Brush.linearGradient(
                listOf(Color(0xFFFF4DA6).copy(alpha = 0.55f), Color(0xFF7A5CFF).copy(alpha = 0.3f), Color.Transparent),
                start = Offset(w, h * 0.85f), end = Offset(w * 0.3f, h)
            ),
            style = st
        )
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
