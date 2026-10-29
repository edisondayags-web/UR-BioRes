package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.*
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
    val dur = (2400 + overflow * 8).coerceAtMost(9000)
    val p by rememberInfiniteTransition(label = "pp").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = dur
                0f at 0
                0f at 800
                1f at dur - 800
                1f at dur
            },
            repeatMode = RepeatMode.Reverse
        ),
        label = "ppv"
    )
    Box(
        modifier.clipToBounds().onSizeChanged { boxW = it.width },
        contentAlignment = if (overflow > 0) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text, color = color, fontSize = fontSize, fontWeight = fontWeight,
            maxLines = 1, softWrap = false,
            modifier = Modifier
                .wrapContentWidth(Alignment.Start, unbounded = true)
                .onSizeChanged { textW = it.width }
                .graphicsLayer { translationX = -overflow * p }
        )
    }
}
