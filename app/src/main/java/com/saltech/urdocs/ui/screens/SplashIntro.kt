package com.saltech.urdocs.ui.screens

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntSize
import com.saltech.urdocs.R

fun showSplashIntro(act: ComponentActivity) {
    val root = act.window.decorView as ViewGroup
    val v = ComposeView(act)
    v.setOnTouchListener { _, _ -> true }
    v.setContent { SplashIntro { TopViewIntro.splashDone = true; v.post { root.removeView(v) } } }
    root.addView(v, ViewGroup.LayoutParams(-1, -1))
}

@Composable
private fun SplashIntro(onDone: () -> Unit) {
    val img = ImageBitmap.imageResource(R.drawable.splash_full)
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        time.animateTo(3900f, tween(3900, easing = LinearEasing))
        onDone()
    }
    Canvas(Modifier.fillMaxSize().background(Color(0xFF01020A))) {
        val t = time.value
        fun p(start: Int, dur: Int) = ((t - start) / dur).coerceIn(0f, 1f)
        fun back(x: Float): Float { val y = x - 1f; return 1f + 2.7f * y * y * y + 1.7f * y * y }
        fun DrawScope.pic(a: Float) = drawImage(img, dstSize = IntSize(1184, 2096), alpha = a, blendMode = BlendMode.Lighten)
        val k = minOf(size.width / 1184f, size.height / 2096f)
        translate((size.width - 1184f * k) / 2f, (size.height - 2096f * k) / 2f) {
            scale(k, pivot = Offset.Zero) {
                val w = p(1200, 1200)
                val extra = ((size.width / k - 1184f) / 2f).coerceAtLeast(0f)
                val x0 = -extra
                val span = 1184f + 2f * extra
                clipRect(x0, 1300f, x0 + span * w, 1700f) {
                    listOf(
                        Triple(0f, 3.5f, Color(0xFF2878FF)),
                        Triple(45f, 2.5f, Color(0xFF1646AA)),
                        Triple(85f, 2f, Color(0xFF0E2D73))
                    ).forEach { (off, width, color) ->
                        val line = Path().apply {
                            moveTo(x0, 1370f + off)
                            cubicTo(x0 + span * 0.25f, 1600f + off, x0 + span * 0.6f, 1560f + off, x0 + span, 1330f + off)
                        }
                        drawPath(line, color, style = Stroke(width, cap = StrokeCap.Round))
                    }
                }

                scale(1.15f, pivot = Offset(592f, 1045f)) {
                val d = p(650, 600)
                val doc = Path().apply {
                    moveTo(625f, 725f); lineTo(850f, 725f); lineTo(850f, 950f); lineTo(742f, 950f)
                    lineTo(742f, 900f); lineTo(700f, 861f); lineTo(622f, 861f); close()
                }
                translate(-50f * (1f - back(d)), 60f * (1f - back(d))) {
                    rotate(-30f * (1f - back(d)), Offset(625f, 950f)) {
                        clipPath(doc) { pic(d) }
                    }
                }

                val u = p(150, 700)
                val ur = Path().apply {
                    moveTo(405f, 770f); lineTo(480f, 815f); lineTo(480f, 861f); lineTo(705f, 861f)
                    lineTo(742f, 905f); lineTo(752f, 945f); lineTo(735f, 990f); lineTo(700f, 1015f)
                    lineTo(755f, 1085f); lineTo(405f, 1085f); close()
                }
                scale(0.6f + 0.4f * back(u), pivot = Offset(580f, 928f)) {
                    clipPath(ur) { pic(u) }
                }

                clipRect(320f, 1105f, 320f + 550f * p(1000, 700), 1255f) { pic(1f) }

                val g = p(1500, 500)
                translate(0f, 25f * (1f - g)) {
                    clipRect(280f, 1310f, 910f, 1366f) { pic(g) }
                }

                }

                val b = p(1800, 500)
                translate(0f, 25f * (1f - b)) {
                    clipRect(300f, 1835f, 890f, 1890f) { pic(b) }
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFFAAB3C5.toInt()
                        alpha = (255 * b).toInt()
                        textSize = 26f
                        letterSpacing = 0.12f
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    val label = "BY: SALTECH SOFTWARE PUBLISHING"
                    paint.textScaleX = 560f / paint.measureText(label)
                    drawContext.canvas.nativeCanvas.drawText(label, 592f, 1930f, paint)
                }

                val s = p(2200, 1600)
                if (s > 0f && s < 1f) {
                    val x = 334f + 364f * s
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0xFFCFE4FF), Color.Transparent),
                            startX = x, endX = x + 150f
                        ),
                        topLeft = Offset(x, 1859f),
                        size = Size(150f, 6f)
                    )
                }
            }
        }
    }
}
