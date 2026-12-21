package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SalTechSticker() {
    val pulse by rememberInfiniteTransition(label = "st").animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "st"
    )
    val colors = listOf(Color(0xFF1FB6FF), Color(0xFFD63CFF))
    Row(
        Modifier.background(Color(0xFF0A1230), CircleShape)
            .border(1.dp, Brush.horizontalGradient(colors), CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).graphicsLayer { alpha = pulse }.background(Color(0xFF35E06F), CircleShape))
        Spacer(Modifier.width(6.dp))
        Text("Sal-Tech", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
