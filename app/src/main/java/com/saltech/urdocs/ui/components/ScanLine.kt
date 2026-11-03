package com.saltech.urdocs.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

fun Modifier.centerScanLine(): Modifier = composed {
    val t = rememberInfiniteTransition(label = "scanLine")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "scanP")
    drawWithContent {
        drawContent()
        val tri = if (p < 0.5f) p * 2f else (1f - p) * 2f
        val k = tri * tri * (3f - 2f * tri)
        val w = size.width * 0.84f * k
        if (w > 4f) {
            val cx = size.width / 2f
            val br = Brush.horizontalGradient(
                listOf(Color.Transparent, Color(0xFF9CC3FF), Color.White, Color(0xFF9CC3FF), Color.Transparent),
                startX = cx - w / 2f, endX = cx + w / 2f
            )
            val h = 2.dp.toPx()
            drawRect(br, Offset(cx - w / 2f, 0f), Size(w, h))
            drawRect(br, Offset(cx - w / 2f, size.height - h), Size(w, h))
        }
    }
}
