package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PinchZoomHint(modifier: Modifier = Modifier) {
    val blue = Color(0xFF3D7BFF)
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .background(Color(0xE60A0F1E), shape)
            .border(1.dp, blue, shape)
            .padding(horizontal = 28.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(72.dp)) {
                val w = 3.dp.toPx()
                val h = 12.dp.toPx()
                val a = Offset(size.width * 0.9f, size.height * 0.1f)
                val b = Offset(size.width * 0.1f, size.height * 0.9f)
                drawLine(blue, Offset(size.width * 0.58f, size.height * 0.42f), a, w, StrokeCap.Round)
                drawLine(blue, a, Offset(a.x - h, a.y), w, StrokeCap.Round)
                drawLine(blue, a, Offset(a.x, a.y + h), w, StrokeCap.Round)
                drawLine(blue, Offset(size.width * 0.42f, size.height * 0.58f), b, w, StrokeCap.Round)
                drawLine(blue, b, Offset(b.x + h, b.y), w, StrokeCap.Round)
                drawLine(blue, b, Offset(b.x, b.y - h), w, StrokeCap.Round)
            }
            Text("\uD83E\uDD0F", fontSize = 26.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text("Pinch to Zoom", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
