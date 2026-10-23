package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.cometBorder(cornerRadius: Dp = 18.dp, strokeWidth: Dp = 2.dp): Modifier {
    val phase = rememberInfiniteTransition(label = "comet").animateFloat(
        0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "cometPhase"
    )
    return this.drawWithCache {
        val sw = strokeWidth.toPx()
        val inset = sw
        val r = (cornerRadius.toPx() - inset).coerceAtLeast(1f)
        val path = Path().apply {
            addRoundRect(RoundRect(Rect(inset, inset, size.width - inset, size.height - inset), CornerRadius(r)))
        }
        val pm = PathMeasure()
        pm.setPath(path, true)
        val len = pm.length
        val tail = len * 0.4f
        val seg = Path()
        val n = 24
        val gn = 12
        onDrawWithContent {
            drawContent()
            drawPath(path, Color(0x2E8FA3C7), style = Stroke(width = 1.5.dp.toPx()))
            val head = phase.value * len
            fun strokeSeg(a: Float, b: Float, col: Color, w: Float) {
                var s = a
                var e = b
                if (e <= 0f) { s += len; e += len }
                if (e - s <= 0.5f) return
                if (s < 0f) {
                    seg.rewind()
                    pm.getSegment(s + len, len, seg, true)
                    drawPath(seg, col, style = Stroke(width = w, cap = StrokeCap.Round))
                    seg.rewind()
                    pm.getSegment(0f, e, seg, true)
                    drawPath(seg, col, style = Stroke(width = w, cap = StrokeCap.Round))
                } else {
                    seg.rewind()
                    pm.getSegment(s, e, seg, true)
                    drawPath(seg, col, style = Stroke(width = w, cap = StrokeCap.Round))
                }
            }
            for (i in gn - 1 downTo 0) {
                val k = 1f - i.toFloat() / gn
                strokeSeg(head - tail * (i + 1) / gn, head - tail * i / gn,
                    Color(0xFF2E8BFF).copy(alpha = k * k * 0.3f), sw * (1.5f + 4f * k))
            }
            for (i in n - 1 downTo 0) {
                val k = 1f - i.toFloat() / n
                strokeSeg(head - tail * (i + 1) / n, head - tail * i / n,
                    Color(0xFF5AA9FF).copy(alpha = k * k), sw * (0.4f + 1.3f * k))
            }
            val pos = pm.getPosition(head)
            val rad = 14.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.95f), Color(0xFF78BEFF).copy(alpha = 0.6f), Color.Transparent),
                    center = pos, radius = rad
                ),
                radius = rad, center = pos
            )
        }
    }
}
