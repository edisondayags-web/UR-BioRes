package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun VerifiedBadge(badgeSize: Dp = 20.dp, modifier: Modifier = Modifier) {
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
