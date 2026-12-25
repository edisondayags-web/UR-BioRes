package com.saltech.urdocs.ui.screens

import kotlinx.coroutines.flow.collectLatest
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
    val y = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        snapshotFlow { loading() to pull() }.collectLatest { (busy, p) ->
            if (busy) y.animateTo(threshold, tween(180))
            else if (p > 0f) y.snapTo(p)
            else y.animateTo(0f, tween(220))
        }
    }
    val visible by remember { derivedStateOf { loading() || pull() > 0f || y.value > 0.5f } }
    if (!visible) return
    val busy = loading()
    val spin = if (busy) rememberInfiniteTransition(label = "ring").animateFloat(
        0f, 360f, infiniteRepeatable(tween(750, easing = LinearEasing)), label = "spin"
    ) else null
    Box(
        modifier
            .graphicsLayer {
                translationY = y.value * 0.6f
                alpha = (y.value / threshold).coerceIn(0f, 1f)
            }
            .size(34.dp).clip(CircleShape).background(Color(0xFF0B1B3F)).padding(8.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val part = (y.value / threshold).coerceIn(0f, 1f)
            drawArc(
                color = Color.White,
                startAngle = if (spin != null) spin.value else part * 270f - 90f,
                sweepAngle = if (spin != null) 270f else part * 270f,
                useCenter = false,
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
