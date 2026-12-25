package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.sin

@Composable
fun PremiumWaveBackground(modifier: Modifier = Modifier, animate: Boolean = true) {
    val imeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val phaseState = remember { mutableStateOf(0f) }
    LaunchedEffect(imeOpen, animate) {
        if (imeOpen || !animate) return@LaunchedEffect
        var last = withFrameNanos { it }
        val full = (2 * Math.PI).toFloat()
        while (true) {
            kotlinx.coroutines.delay(25)
            withFrameNanos { now ->
                phaseState.value = (phaseState.value + (now - last) / 1e9f * full / 12f) % full
                last = now
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize().graphicsLayer().background(Color.Black).drawWithCache {
            val w = size.width
            val h = size.height
            val step = w / 20f

            // Cached: hindi nagbabago kada frame
            val pxs = FloatArray(30) { w * ((it * 37) % 100) / 100f }
            val pys = FloatArray(30) { h * ((it * 53) % 100) / 100f }
            val blueBrush = List(6) { i ->
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF2A5CE0).copy(alpha = 0.75f - i * 0.1f),
                        Color(0xFF00D2FF).copy(alpha = 0.40f - i * 0.06f),
                        Color.Transparent
                    )
                )
            }
            val redBrush = List(6) { i ->
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Color(0xFFE0245E).copy(alpha = 0.18f - i * 0.03f),
                        Color(0xFFFF3366).copy(alpha = 0.35f - i * 0.05f)
                    )
                )
            }
            val strokes = List(6) { i -> Stroke(width = 2.8f - i * 0.3f) }
            val bluePaths = List(6) { Path() }
            val redPaths = List(6) { Path() }

            onDrawBehind {
                val phase = phaseState.value

                for (i in 0 until 30) {
                    val alpha = 0.10f + 0.30f * sin(phase + i).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = if (i % 3 == 0) 2.5f else 1.5f,
                        center = Offset(pxs[i], pys[i])
                    )
                }

                for (li in 0..5) {
                    val path = bluePaths[li]
                    path.rewind()
                    val startY = h * 0.02f + (li * 22f)
                    path.moveTo(0f, startY)
                    for (x in 0..20) {
                        val cx = x * step
                        val sv = sin((cx / w * 2.5 * Math.PI) + phase + (li * 0.3)).toFloat()
                        path.lineTo(cx, startY + (sv * 25f) + (cx * 0.45f))
                    }
                    drawPath(path = path, brush = blueBrush[li], style = strokes[li])
                }

                for (li in 0..5) {
                    val path = redPaths[li]
                    path.rewind()
                    val startY = h * 0.72f + (li * 22f)
                    path.moveTo(w, startY)
                    for (x in 20 downTo 0) {
                        val cx = x * step
                        val sv = sin((cx / w * 2.5 * Math.PI) - phase + (li * 0.3)).toFloat()
                        path.lineTo(cx, startY + (sv * 30f) - ((w - cx) * 0.40f))
                    }
                    drawPath(path = path, brush = redBrush[li], style = strokes[li])
                }
            }
        }
    ) {}
}
