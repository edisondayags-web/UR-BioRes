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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BlBlue = Color(0xFF1D6BFF)
private val BlMuted = Color(0xFF7F9BD1)
private val BlGold = Color(0xFFFFC44D)
private val BlCard = Color(0xFF06122C)
private val BlEdge = Color(0xFF15295A)

@Composable
internal fun BadgeLockedView(company: String, link: String, contact: String, approved: Boolean, onClose: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF010309), Color(0xFF030A1E))))
            .statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(100.dp).background(Brush.radialGradient(listOf(Color(0x881D6BFF), Color.Transparent))))
            Box(Modifier.size(30.dp).background(Color.White, CircleShape))
            Icon(Icons.Filled.Verified, null, tint = BlBlue, modifier = Modifier.size(62.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(BlCard, RoundedCornerShape(10.dp)).border(1.dp, BlEdge, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Verified, null, tint = Color(0xFF3D9BFF), modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text("Apply for blue badge", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(Modifier.size(36.dp).clip(CircleShape).background(BlCard).border(1.dp, BlEdge, CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Close, "Close", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("For real companies that post jobs. An admin will review your request. Once approved, you get the blue badge next to your name and company posts.", color = BlMuted, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        val card = RoundedCornerShape(16.dp)
        Column(Modifier.fillMaxWidth().background(BlCard, card).border(1.dp, BlEdge, card).padding(12.dp)) {
            Box(Modifier.fillMaxWidth()) {
                Canvas(Modifier.fillMaxWidth().height(48.dp)) {
                    val y = size.height / 2
                    val gap = 28.dp.toPx()
                    drawLine(BlBlue, Offset(size.width / 6 + gap, y), Offset(size.width / 2 - gap, y), 3.dp.toPx())
                    drawLine(
                        if (approved) BlBlue else Color(0xFF2A4580), Offset(size.width / 2 + gap, y), Offset(size.width * 5 / 6 - gap, y), if (approved) 3.dp.toPx() else 2.dp.toPx(),
                        pathEffect = if (approved) null else PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                    )
                }
                Row(Modifier.fillMaxWidth()) {
                    BlStep(Modifier.weight(1f), Icons.Filled.Check, "Submitted", "Done", BlBlue, Color.White, Color.White)
                    if (approved) BlStep(Modifier.weight(1f), Icons.Filled.Check, "Reviewed", "Done", BlBlue, Color.White, Color.White)
                    else BlStep(Modifier.weight(1f), Icons.Outlined.Schedule, "Pending review", "In progress", Color(0xFF3A2A08), BlGold, BlGold)
                    if (approved) BlStep(Modifier.weight(1f), Icons.Filled.Check, "Approved", "Final step", BlBlue, Color.White, Color.White)
                    else BlStep(Modifier.weight(1f), Icons.Filled.Check, "Approved", "Final step", BlCard, BlMuted, BlMuted)
                }
            }
            Spacer(Modifier.height(12.dp))
            val tone = if (approved) Color(0xFF8EE08E) else BlGold
            Row(Modifier.fillMaxWidth().background(tone.copy(alpha = 0.10f), RoundedCornerShape(12.dp)).border(1.dp, tone.copy(alpha = 0.35f), RoundedCornerShape(12.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (approved) Icons.Filled.CheckCircle else Icons.Outlined.Schedule, null, tint = tone, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (approved) "Approved" else "Pending review", color = tone, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(if (approved) "Your badge request was approved" else "Your request is under admin review", color = BlMuted, fontSize = 11.sp, modifier = Modifier.weight(1f))
            }
        }
        BlField(Icons.Filled.Apartment, "Company name or store", company)
        BlField(Icons.Filled.Link, "Social media or website link", link)
        BlField(Icons.Filled.Person, "Contact", contact)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().background(BlCard, card).border(1.dp, BlEdge, card).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(Brush.verticalGradient(listOf(Color(0xFF2E6BE6), Color(0xFF0C2C7A))), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Shield, null, tint = Color.White, modifier = Modifier.size(28.dp))
                Icon(Icons.Filled.Lock, null, tint = Color.White, modifier = Modifier.size(12.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Documents submitted.", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("This request is locked and can no longer be edited.", color = BlMuted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().height(48.dp).background(BlCard, RoundedCornerShape(14.dp)).border(1.dp, BlEdge, RoundedCornerShape(14.dp)), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lock, null, tint = Color(0xFF4A6AA8), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Request locked", color = Color(0xFF4A6AA8), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun BlStep(modifier: Modifier, icon: ImageVector, title: String, sub: String, fill: Color, tint: Color, text: Color) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(40.dp).background(fill, CircleShape).border(2.dp, if (tint == BlGold) BlGold else BlEdge, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(title, color = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(sub, color = if (tint == BlGold) BlGold else BlMuted, fontSize = 11.sp)
    }
}

@Composable
private fun BlField(icon: ImageVector, label: String, value: String) {
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp).background(BlCard, RoundedCornerShape(8.dp)).border(1.dp, BlEdge, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = BlMuted, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(label, color = BlMuted, fontSize = 13.sp)
    }
    Spacer(Modifier.height(6.dp))
    Row(Modifier.fillMaxWidth().background(BlCard, RoundedCornerShape(14.dp)).border(1.dp, BlEdge, RoundedCornerShape(14.dp)).padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(value, color = Color.White, fontSize = 15.sp, maxLines = 1, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(32.dp).background(Color(0xFF0A1C45), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Lock, null, tint = Color(0xFF5B7FC7), modifier = Modifier.size(16.dp))
        }
    }
}
