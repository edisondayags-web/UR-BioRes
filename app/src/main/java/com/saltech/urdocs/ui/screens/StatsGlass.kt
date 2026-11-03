package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

fun Modifier.statsGlass(): Modifier = composed {
    val t = rememberInfiniteTransition(label = "statsScan")
    val p by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "p"
    )
    val shape = RoundedCornerShape(16.dp)
    this.clip(shape)
        .background(Color(0x1A2F6BFF))
        .border(0.5.dp, Color(0x594C8DFF), shape)
        .drawWithContent {
            drawContent()
            val half = size.width / 2f
            val band = 36.dp.toPx()
            val d = half * p
            val a = (if (p < 0.1f) p / 0.1f else if (p > 0.8f) (1f - p) / 0.2f else 1f).coerceIn(0f, 1f)
            val mid = Color(0xFF4C8DFF).copy(alpha = 0.55f * a)
            val tip = Color(0xFF8FB8FF).copy(alpha = a)
            drawRect(
                Brush.horizontalGradient(listOf(Color.Transparent, mid, tip), startX = half + d - band, endX = half + d),
                topLeft = Offset(half + d - band, 0f), size = Size(band, size.height)
            )
            drawRect(
                Brush.horizontalGradient(listOf(tip, mid, Color.Transparent), startX = half - d, endX = half - d + band),
                topLeft = Offset(half - d, 0f), size = Size(band, size.height)
            )
        }
}
