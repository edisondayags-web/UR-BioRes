package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun VerifiedBadge(badgeSize: Dp = 20.dp, modifier: Modifier = Modifier, gold: Boolean = false) {
    if (gold) { GoldVerifiedBadge(badgeSize, modifier); return }
    Canvas(modifier.size(badgeSize)) {
        val s = this.size.minDimension
        val blue = Color(0xFF1877F2)
        val c = Offset(s / 2f, s / 2f)
        drawCircle(blue, radius = s * 0.342f, center = c)
        val bump = s * 0.15f
        val ring = s * 0.317f
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0 - 90.0)
            drawCircle(
                blue, radius = bump,
                center = Offset(c.x + (ring * Math.cos(a)).toFloat(), c.y + (ring * Math.sin(a)).toFloat())
            )
        }
        val check = Path().apply {
            moveTo(s * 0.32f, s * 0.512f)
            lineTo(s * 0.446f, s * 0.638f)
            lineTo(s * 0.677f, s * 0.388f)
        }
        drawPath(
            check, Color.White,
            style = Stroke(width = s * 0.092f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    if (r <= 0.3f) return
    val k = r * 0.22f
    val p = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + k, c.y - k); lineTo(c.x + r, c.y); lineTo(c.x + k, c.y + k)
        lineTo(c.x, c.y + r); lineTo(c.x - k, c.y + k); lineTo(c.x - r, c.y); lineTo(c.x - k, c.y - k)
        close()
    }
    drawPath(p, color)
}

private fun tri(x: Float): Float {
    val f = x - Math.floor(x.toDouble()).toFloat()
    return 1f - kotlin.math.abs(f - 0.5f) * 2f
}

@Composable
private fun GoldVerifiedBadge(badgeSize: Dp, modifier: Modifier) {
    Canvas(modifier.size(badgeSize)) {
        val s = this.size.minDimension
        val red = Color(0xFFE0262F)
        val c = Offset(s / 2f, s / 2f)
        drawCircle(red, radius = s * 0.342f, center = c)
        val bump = s * 0.15f
        val ring = s * 0.317f
        for (i in 0 until 8) {
            val a2 = Math.toRadians(i * 45.0 - 90.0)
            drawCircle(
                red, radius = bump,
                center = Offset(c.x + (ring * Math.cos(a2)).toFloat(), c.y + (ring * Math.sin(a2)).toFloat())
            )
        }
        val check = Path().apply {
            moveTo(s * 0.32f, s * 0.512f)
            lineTo(s * 0.446f, s * 0.638f)
            lineTo(s * 0.677f, s * 0.388f)
        }
        drawPath(
            check, Color.White,
            style = Stroke(width = s * 0.092f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private val goldCache = mutableMapOf<String, Boolean>()

@Composable
fun rememberIsGold(uid: String): Boolean {
    var g by remember(uid) { mutableStateOf(goldCache[uid] ?: false) }
    LaunchedEffect(uid) {
        if (uid.isNotBlank() && goldCache[uid] == null) {
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener { d ->
                    val v = d.getString("badgeType") == "gold"
                    goldCache[uid] = v
                    g = v
                }
        }
    }
    return g
}


private val protCache = mutableMapOf<String, Boolean>()

@Composable
fun rememberIsProtected(uid: String): Boolean {
    var g by remember(uid) { mutableStateOf(protCache[uid] ?: false) }
    LaunchedEffect(uid) {
        if (uid.isNotBlank() && protCache[uid] == null) {
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener { d ->
                    val v = d.getBoolean("protected") == true || d.getString("badgeType") == "gold"
                    protCache[uid] = v
                    g = v
                }
        }
    }
    return g
}
