package com.saltech.urdocs.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

internal object RoundIcons {
    private fun bubble(name: String, filled: Boolean): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = if (filled) SolidColor(Color.Black) else null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.9f, 20f)
                arcTo(9f, 9f, 0f, true, false, 4f, 16.1f)
                lineTo(2f, 22f)
                close()
            }
        }.build()

    val Bubble: ImageVector by lazy { bubble("RoundBubble", false) }
    val BubbleFilled: ImageVector by lazy { bubble("RoundBubbleFilled", true) }

    val Layers4: ImageVector by lazy {
        ImageVector.Builder("Layers4", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f); lineTo(21f, 6f); lineTo(12f, 10f); lineTo(3f, 6f); close()
                moveTo(3f, 10f); lineTo(12f, 14f); lineTo(21f, 10f)
                moveTo(3f, 14f); lineTo(12f, 18f); lineTo(21f, 14f)
                moveTo(3f, 18f); lineTo(12f, 22f); lineTo(21f, 18f)
            }
        }.build()
    }
}
