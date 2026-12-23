package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun PullRing(pull: () -> Float, loading: () -> Boolean, threshold: Float, modifier: Modifier = Modifier) {
    val visible by remember { derivedStateOf { loading() || pull() > 0f } }
    if (!visible) return
    val spin = rememberInfiniteTransition(label = "ring").animateFloat(
        0f, 360f, infiniteRepeatable(tween(800, easing = LinearEasing)), label = "spin"
    )
    Box(
        modifier
            .graphicsLayer {
                val y = if (loading()) threshold else pull()
                translationY = y * 0.6f
                alpha = (y / threshold).coerceIn(0f, 1f)
            }
            .size(34.dp).clip(CircleShape).background(Color(0xFF0B1B3F)).padding(8.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val busy = loading()
            val part = (pull() / threshold).coerceIn(0f, 1f)
            drawArc(
                color = Color.White,
                startAngle = if (busy) spin.value else part * 270f - 90f,
                sweepAngle = if (busy) 270f else part * 270f,
                useCenter = false,
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
