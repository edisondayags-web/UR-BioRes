package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun PingPongText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    fontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Bold
) {
    var boxW by remember { mutableStateOf(0) }
    var textW by remember { mutableStateOf(0) }
    val overflow = (textW - boxW).coerceAtLeast(0)
    var p by remember { mutableStateOf(0f) }

    LaunchedEffect(overflow) {
        if (overflow <= 0) { p = 0f; return@LaunchedEffect }
        val pause = 800L
        val move = (overflow * 8L + 1200L).coerceAtMost(6000L)
        val cycle = 2 * pause + 2 * move
        val start = withFrameNanos { it }
        while (true) {
            val t = ((withFrameNanos { it } - start) / 1_000_000L) % cycle
            p = when {
                t < pause -> 0f
                t < pause + move -> (t - pause) / move.toFloat()
                t < 2 * pause + move -> 1f
                else -> 1f - (t - 2 * pause - move) / move.toFloat()
            }
        }
    }

    Column(modifier) {
        Box(
            Modifier.fillMaxWidth().clipToBounds().onSizeChanged { boxW = it.width },
            contentAlignment = if (overflow > 0) Alignment.CenterStart else Alignment.Center
        ) {
            Text(
                text, color = color, fontSize = fontSize, fontWeight = fontWeight,
                maxLines = 1, softWrap = false,
                onTextLayout = { textW = it.size.width },
                modifier = Modifier
                    .wrapContentWidth(Alignment.Start, unbounded = true)
                    .graphicsLayer { translationX = -overflow * p }
            )
        }
        Text("box=$boxW text=$textW ov=$overflow p=${"%.2f".format(p)}", color = Color.Yellow, fontSize = 10.sp)
    }
}
