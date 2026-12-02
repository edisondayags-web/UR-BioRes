package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos

@Composable
fun Modifier.chaseBorder(
    shape: Shape,
    colorA: Color = Color(0xFF5AA9FF),
    colorB: Color = colorA,
    periodMs: Int = 4200,
    inset: Dp = 1.dp
): Modifier {
    val t = rememberInfiniteTransition(label = "chase")
    val p = t.animateFloat(0f, 1f, infiniteRepeatable(tween(periodMs, easing = LinearEasing)), label = "p")
    return this.drawWithCache {
        val ins = inset.toPx()
        val inner = Size((size.width - 2 * ins).coerceAtLeast(1f), (size.height - 2 * ins).coerceAtLeast(1f))
        val outline = shape.createOutline(inner, layoutDirection, this)
        val path = Path()
        when (outline) {
            is Outline.Rounded -> path.addRoundRect(outline.roundRect)
            is Outline.Generic -> path.addPath(outline.path)
            is Outline.Rectangle -> path.addRect(outline.rect)
        }
        path.translate(Offset(ins, ins))
        val pm = PathMeasure()
        pm.setPath(path, false)
        val len = pm.length
        val seg = Path()
        onDrawWithContent {
            drawContent()
            if (len <= 0f) return@onDrawWithContent
            val q = (p.value * 2f) % 1f
            val s = (1f - cos(2f * PI.toFloat() * q)) / 2f
            val l = len * (0.06f + 0.22f * s)
            val w = (1.6f + 2.2f * s).dp.toPx()
            val glow = (w + 3.dp.toPx())
            val heads = floatArrayOf(p.value * len, p.value * len - len * 0.34f)
            val cols = arrayOf(colorA, colorB)
            for (k in 0..1) {
                val h = ((heads[k] % len) + len) % len
                val start = h - l
                val c = cols[k]
                fun paint() {
                    drawPath(seg, c.copy(alpha = 0.22f), style = Stroke(glow, cap = StrokeCap.Round))
                    drawPath(seg, c, style = Stroke(w, cap = StrokeCap.Round))
                }
                if (start >= 0f) {
                    seg.rewind(); pm.getSegment(start, h, seg, true); paint()
                } else {
                    seg.rewind(); pm.getSegment(0f, h, seg, true); paint()
                    seg.rewind(); pm.getSegment(len + start, len, seg, true); paint()
                }
            }
        }
    }
}

val ChasePink = Color(0xFFFF3366)
val ChaseBlue = Color(0xFF5AA9FF)
