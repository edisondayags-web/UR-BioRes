package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

fun Modifier.statsGlass(): Modifier = composed {
    val shape = RoundedCornerShape(16.dp)
    this.clip(shape)
        .background(Color(0x1A2F6BFF))
        .border(0.5.dp, Color(0x594C8DFF), shape)
        .chaseBorder(shape, ChasePink, ChaseBlue, inset = 1.5.dp)
}
