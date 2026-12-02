package com.saltech.urdocs.ui.screens

import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

object BarNav { var go: (String) -> Unit = {} }

private class TplItem(val label: String, val route: String, val icon: ImageVector, val color: Color)

@Composable
fun TemplatesMenu(onDismiss: () -> Unit, onPick: (String) -> Unit, bar: @Composable () -> Unit = {}) {
    val items = listOf(
        TplItem("Interview", "interview", Icons.Outlined.Mic, Color(0xFF4C7DFF)),
        TplItem("Make a resume", "resume", Icons.Outlined.Description, Color(0xFF6B6CF5)),
        TplItem("Make me a biodata", "biodata", Icons.Outlined.Badge, Color(0xFFB24FC8)),
        TplItem("Make me a letter", "letters", Icons.Outlined.Mail, Color(0xFFE8467F))
    )
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(
        0.55f, 1f, infiniteRepeatable(tween(1300), RepeatMode.Reverse), label = "p"
    )
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            PremiumWaveBackground(Modifier.fillMaxSize())
            Box(
                Modifier.statusBarsPadding().padding(14.dp).size(40.dp).clip(CircleShape)
                    .background(Color(0xFF0E1430)).border(1.5.dp, Color(0xFF3D6BFF), CircleShape)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.ArrowBack, "Back", tint = Color(0xFF6B95FF), modifier = Modifier.size(22.dp))
            }
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                items.forEachIndexed { i, item ->
                    val a by animateFloatAsState(if (shown) 1f else 0f, tween(450, delayMillis = 100 + i * 120), label = "a$i")
                    val shape = RoundedCornerShape(27.dp)
                    Row(
                        Modifier.graphicsLayer { alpha = a; translationY = (1f - a) * 80f }
                            .width(260.dp).height(54.dp).clip(shape)
                            .background(Color(0xFF0E1430))
                            .drawBehind {
                                val sw = 1.5.dp.toPx()
                                drawRoundRect(
                                    color = item.color.copy(alpha = pulse.value),
                                    topLeft = androidx.compose.ui.geometry.Offset(sw / 2, sw / 2),
                                    size = androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(27.dp.toPx() - sw / 2),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(sw)
                                )
                            }
                            .clickable { onPick(item.route) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(item.icon, null, tint = item.color, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(item.label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(26.dp))
                }
            }
            Box(Modifier.align(Alignment.BottomCenter)) { bar() }
        }
    }
}
