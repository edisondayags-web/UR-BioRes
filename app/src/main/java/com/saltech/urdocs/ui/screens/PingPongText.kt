package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.wrapContentWidth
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
    var size by remember(text) { mutableStateOf(fontSize) }
    var settled by remember(text) { mutableStateOf(false) }
    var textW by remember(text) { mutableStateOf(0) }
    var boxW by remember(text) { mutableStateOf(0) }
    var offset by remember(text) { mutableStateOf(0f) }
    LaunchedEffect(textW, boxW) {
        if (boxW > 0 && textW > 0) {
            if (textW > boxW && size.value > 15f) size = (size.value - 1f).sp else settled = true
        }
    }
    LaunchedEffect(settled, textW, boxW) {
        offset = 0f
        if (settled && boxW > 0 && textW > boxW) {
            val dist = (textW - boxW).toFloat()
            val move = (dist * 18f).coerceAtLeast(700f)
            val hold = 900f
            val total = 2f * (hold + move)
            val start = withFrameNanos { it }
            while (true) {
                val ms = ((withFrameNanos { it } - start) / 1_000_000f) % total
                offset = when {
                    ms < hold -> 0f
                    ms < hold + move -> -dist * ((ms - hold) / move)
                    ms < 2f * hold + move -> -dist
                    else -> -dist * (1f - (ms - 2f * hold - move) / move)
                }
            }
        }
    }
    Box(modifier.clipToBounds().onSizeChanged { boxW = it.width }) {
        Text(
            text,
            color = color,
            fontSize = size,
            fontWeight = fontWeight,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.wrapContentWidth(Alignment.Start, unbounded = true).graphicsLayer { translationX = offset },
            onTextLayout = { r -> textW = r.size.width }
        )
    }
}
