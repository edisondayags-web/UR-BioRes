package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.saltech.urdocs.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SplashSpiral(onDone: () -> Unit) {
    val ctx = LocalContext.current
    val bmp = remember {
        try {
            val o = android.graphics.BitmapFactory.Options().apply { inSampleSize = 2 }
            android.graphics.BitmapFactory.decodeResource(ctx.resources, R.drawable.ic_launcher_fg_source, o)?.asImageBitmap()
        } catch (e: Throwable) { null }
    }
    val prog = remember { Animatable(0f) }
    val delays = remember { List(121) { Random(it + 7).nextFloat() * 0.35f } }
    LaunchedEffect(Unit) {
        if (bmp == null) { onDone(); return@LaunchedEffect }
        prog.animateTo(1f, tween(2200, easing = LinearEasing))
        delay(450)
        onDone()
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (bmp != null) Canvas(Modifier.fillMaxSize()) {
            val n = 11
            val w = size.width
            val h = size.height
            val side = min(w, h) * 0.62f
            val left = (w - side) / 2f
            val top = (h - side) / 2f
            val cx = w / 2f
            val cy = h / 2f
            val dst = side / n
            val src = bmp.width / n
            val dw = ceil(dst).toInt() + 1
            for (i in 0 until n) for (j in 0 until n) {
                val p = ((prog.value - delays[i * n + j]) / 0.65f).coerceIn(0f, 1f)
                val e = 1f - (1f - p) * (1f - p) * (1f - p)
                val dx = left + (j + 0.5f) * dst - cx
                val dy = top + (i + 0.5f) * dst - cy
                val sc = 1f + (1f - e) * 3f
                val a = (1f - e) * 5f
                val px = cx + (dx * cos(a) - dy * sin(a)) * sc
                val py = cy + (dx * sin(a) + dy * cos(a)) * sc
                val alpha = (e * 1.8f).coerceIn(0f, 1f)
                if (alpha <= 0f) continue
                rotate(degrees = a * 180f / PI.toFloat(), pivot = Offset(px, py)) {
                    drawImage(
                        bmp,
                        srcOffset = IntOffset(j * src, i * src),
                        srcSize = IntSize(src, src),
                        dstOffset = IntOffset((px - dw / 2f).roundToInt(), (py - dw / 2f).roundToInt()),
                        dstSize = IntSize(dw, dw),
                        alpha = alpha
                    )
                }
            }
        }
    }
}
