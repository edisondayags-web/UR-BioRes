package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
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

    Box(Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState())) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val s = maxWidth.value / 1024f
            fun d(px: Float): Dp = (px * s).dp
            val fs = (20f * s).sp

            Box(Modifier.fillMaxWidth().height(d(1536f))) {
                Image(
                    painterResource(R.drawable.postjob_bg), null,
                    Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds
                )
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(Brush.radialGradient(
                        listOf(Color(0x2200FF99), Color.Transparent),
                        center = Offset(size.width * (0.15f + 0.7f * p), size.height * 0.25f),
                        radius = size.width * 0.7f))
                    drawRect(Brush.radialGradient(
                        listOf(Color(0x22FF2DAA), Color.Transparent),
                        center = Offset(size.width * (0.85f - 0.7f * p), size.height * 0.75f),
                        radius = size.width * 0.7f))
                }

                PJField(title, { title = it }, "Select or enter the job type...", d(232f), d(642f), d(630f), d(50f), fs)
                PJField(loc, { loc = it }, "e.g. Valencia City, Bukidnon", d(236f), d(774f), d(626f), d(50f), fs)
                PJField(contact, { contact = it }, "e.g. 09XX XXX XXXX or email", d(236f), d(899f), d(676f), d(50f), fs)
                PJField(address, { address = it }, "e.g. Street, Barangay, City, Province", d(236f), d(1024f), d(676f), d(50f), fs)
                PJField(whenHire, { whenHire = it }, "e.g. ASAP, within this week, or date", d(236f), d(1151f), d(676f), d(50f), fs)

                Box(
                    Modifier.offset(d(96f), d(1250f)).size(d(834f), d(87f))
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = !sending) {
                            if (title.isBlank() || loc.isBlank() || contact.isBlank()) {
                                Toast.makeText(ctx, "Kumpletuhin mo muna luv ang Job Type, Location at Contact", Toast.LENGTH_SHORT).show()
                            } else {
                                sending = true
                                val now = Timestamp.now()
                                val doc = hashMapOf<String, Any>(
                                    "title" to title.trim(),
                                    "company" to "",
                                    "location" to loc.trim().lowercase(),
                                    "salary" to "",
                                    "description" to ("Address: " + address.trim() + "\nKailan kailangan: " + whenHire.trim()),
                                    "requirements" to "",
                                    "contact" to contact.trim(),
                                    "applyUrl" to "",
                                    "source" to "user-post",
                                    "linkType" to "post",
                                    "dateKnown" to true,
                                    "verified" to false,
                                    "walkIn" to true,
                                    "postedDate" to SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
                                    "lastConfirmed" to "",
                                    "active" to true,
                                    "expiresAt" to Timestamp(now.seconds + 3L * 24 * 3600, 0)
                                )
                                FirebaseFirestore.getInstance().collection("jobs").add(doc)
                                    .addOnSuccessListener {
                                        sending = false
                                        Toast.makeText(ctx, "Na-post na luv! Salamat", Toast.LENGTH_SHORT).show()
                                        onBack()
                                    }
                                    .addOnFailureListener {
                                        sending = false
                                        Toast.makeText(ctx, "Hindi pa na-post luv, subukan ulit", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        }
                )
            }
        }
    }
}

@Composable
private fun PJField(
    value: String, onChange: (String) -> Unit, hint: String,
    x: Dp, y: Dp, w: Dp, h: Dp, fs: androidx.compose.ui.unit.TextUnit
) {
    Box(
        Modifier.offset(x, y).size(w, h)
            .clip(RoundedCornerShape(h / 3))
            .background(Color(0xFF0D1C25))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) Text(hint, color = Color(0xFF6F8794), fontSize = fs, maxLines = 1)
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = fs),
            cursorBrush = SolidColor(Color(0xFF35F2A0)),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
