package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val Blue = Color(0xFF3D8BFF)
private val Muted = Color(0xFF6F93D6)

@Composable
internal fun BadgeApprovedScreen(onClose: () -> Unit, onViewProfile: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF01040D))) {
            Canvas(Modifier.fillMaxSize()) {
                for (i in 0..5) {
                    val y = size.height * 0.14f + i * 9.dp.toPx()
                    val p = Path()
                    p.moveTo(0f, y)
                    p.cubicTo(size.width * 0.3f, y + size.height * 0.18f, size.width * 0.6f, y - size.height * 0.02f, size.width, y + size.height * 0.38f)
                    drawPath(p, Color(0x161D6BFF), style = Stroke(1.dp.toPx()))
                }
                for (i in 0..45) {
                    drawCircle(Color(0x553D8BFF), (1 + i % 2).dp.toPx(), Offset(size.width * ((i * 37) % 100) / 100f, size.height * ((i * 61) % 100) / 100f))
                }
            }
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(16.dp))
                    BigBadge()
                    Text("Congratulations", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Your blue badge request has\nbeen approved.", color = Muted, fontSize = 15.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFF06153A)).border(1.dp, Color(0xFF12326E), RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Verified, null, tint = Blue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Blue Badge", color = Blue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(16.dp))
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xCC040C20)).border(1.dp, Color(0xFF10234A), RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                        Benefit(Icons.Outlined.VerifiedUser, "Verified Profile", "Build trust and credibility with your audience.")
                        Line()
                        Benefit(Icons.Outlined.Search, "Easy to Notice", "Your posts are easier to spot.")
                        Line()
                        Benefit(Icons.Outlined.AutoAwesome, "Exclusive Badge", "Show your status with the official blue badge.")
                        Line()
                        Benefit(Icons.Filled.Bolt, "Name and Posts", "Your badge shows next to both.")
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val shape = RoundedCornerShape(14.dp)
                    Box(Modifier.fillMaxWidth().height(50.dp).clip(shape).background(Brush.verticalGradient(listOf(Color(0xFF0A66FF), Color(0xFF06308C)))).border(1.dp, Color(0xFF3D8BFF), shape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        Text("Got it", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth().height(50.dp).clip(shape).background(Color(0xFF030B1F)).border(1.dp, Color(0xFF12326E), shape).clickable { onViewProfile() }, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Person, null, tint = Blue, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("View Profile", color = Blue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sal-Tech", color = Color(0xFF2F4F8F), fontSize = 13.sp)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.Verified, null, tint = Color(0xFF1A5CFF), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BigBadge() {
    Box(Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.width / 2
            drawCircle(Brush.radialGradient(listOf(Color(0xAA0D47C9), Color(0x330D47C9), Color.Transparent), center, r), r)
            drawCircle(Color(0xFF1446B8), r * 0.77f, style = Stroke(1.5.dp.toPx()))
            drawCircle(Color(0xFF2E6BE6), r * 0.72f, style = Stroke(1.dp.toPx()))
            drawCircle(Color(0xFF05112E), r * 0.62f)
            drawCircle(Color(0xFF1D4AA8), r * 0.62f, style = Stroke(2.dp.toPx()))
            fun star(x: Float, y: Float, s: Float) {
                val c = Offset(size.width * x, size.height * y)
                val d = s.dp.toPx()
                val p = Path()
                p.moveTo(c.x, c.y - d)
                p.quadraticBezierTo(c.x, c.y, c.x + d, c.y)
                p.quadraticBezierTo(c.x, c.y, c.x, c.y + d)
                p.quadraticBezierTo(c.x, c.y, c.x - d, c.y)
                p.quadraticBezierTo(c.x, c.y, c.x, c.y - d)
                drawPath(p, Blue)
            }
            star(0.13f, 0.14f, 9f)
            star(0.87f, 0.11f, 6f)
            drawCircle(Blue, 4.dp.toPx(), Offset(size.width * 0.29f, size.height * 0.06f), style = Stroke(1.5.dp.toPx()))
            drawCircle(Blue, 4.dp.toPx(), Offset(size.width * 0.95f, size.height * 0.28f), style = Stroke(1.5.dp.toPx()))
            drawLine(Blue, Offset(size.width * 0.02f, size.height * 0.34f), Offset(size.width * 0.09f, size.height * 0.38f), 3.dp.toPx())
            drawLine(Blue, Offset(size.width * 0.92f, size.height * 0.40f), Offset(size.width * 0.99f, size.height * 0.36f), 3.dp.toPx())
        }
        Box(Modifier.size(48.dp).background(Color.White, CircleShape))
        Icon(Icons.Filled.Verified, null, tint = Color(0xFF1765F5), modifier = Modifier.size(96.dp))
    }
}

@Composable
private fun Benefit(icon: ImageVector, title: String, sub: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).background(Color(0xFF05122F), CircleShape).border(1.dp, Color(0xFF10285C), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Blue, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Line() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF10234A)))
}
