package com.saltech.urdocs.ui.screens

import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class VwRow(val uid: String, val post: String, val title: String, val body: String, val at: Long)

private val vwGrad = Brush.horizontalGradient(listOf(Color(0xFF1D7BFF), Color(0xFFD03CE8)))
private val vwLine = Color(0xFF16264A)
private val vwSoft = Color(0xFF7F9CD0)
private val vwBlue = Color(0xFF2F7BFF)
private val vwGreen = Color(0xFF2EE58A)

@Composable
private fun VwCircle(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(33.dp).clip(CircleShape).border(1.dp, Color(0xFF2A55A0), CircleShape).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun VwStat(icon: ImageVector, value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = vwSoft, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
            Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Text(label, color = vwSoft, fontSize = 10.sp)
    }
}

@Composable
fun UrViewsScreen(uid: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val rows = remember { mutableStateListOf<VwRow>() }
    var total by remember { mutableStateOf(0) }
    var days by remember { mutableStateOf(7) }
    var pick by remember { mutableStateOf(-1) }
    var drop by remember { mutableStateOf(false) }
    var all by remember { mutableStateOf(false) }
    var insights by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(uid) {
        val db = FirebaseFirestore.getInstance()
        rows.clear()
        db.collection("users").document(uid).get().addOnSuccessListener { total = (it.getLong("views") ?: 0L).toInt() }
        db.collection("jobs").whereEqualTo("ownerUid", uid).get().addOnSuccessListener { jobs ->
            jobs.documents.forEach { p ->
                p.reference.collection("views").get()
                    .addOnSuccessListener { sn ->
                        sn.documents.forEach { v ->
                            rows.add(VwRow(v.id, p.id, p.getString("title") ?: "Post", p.getString("body") ?: "", v.getTimestamp("createdAt")?.toDate()?.time ?: 0L))
                        }
                    }
                    .addOnFailureListener { failed = true }
            }
        }.addOnFailureListener { failed = true }
    }
    val day = 86400000L
    val start = remember { Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis }
    val first = start - (days - 1) * day
    val counts = (0 until days).map { i -> rows.count { it.at >= first + i * day && it.at < first + (i + 1) * day } }
    val week = rows.count { it.at >= start - 6 * day }
    val prev = rows.count { it.at >= start - 13 * day && it.at < start - 6 * day }
    val growth = if (prev == 0) (if (week > 0) 100 else 0) else (week - prev) * 100 / prev
    val arrow = if (growth < 0) "▼ " else "▲ "
    val pct = if (prev == 0 && week > 0) "▲ New" else arrow + kotlin.math.abs(growth) + "%"
    val fmt = SimpleDateFormat("MMM d", Locale.US)
    val sorted = rows.sortedByDescending { it.at }
    val logo = remember { ctx.resources.getIdentifier("st_logo", "drawable", ctx.packageName) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().drawBehind {
            drawRect(Color(0xFF020A20))
            val w = size.width
            val h = size.height
            fun glow(c: Color, x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float) {
                val g = Path().apply { moveTo(w * x0, h * y0); quadraticBezierTo(w * x1, h * y1, w * x2, h * y2) }
                listOf(22.dp to 0.06f, 9.dp to 0.14f, 2.dp to 0.8f).forEach { (t, al) -> drawPath(g, c.copy(alpha = al), style = Stroke(t.toPx())) }
            }
            glow(Color(0xFF2F7BFF), 0.6f, 0.12f, 0.8f, 0.05f, 1.05f, 0.04f)
            glow(Color(0xFFD03CE8), -0.05f, 0.21f, 0.05f, 0.18f, 0.2f, 0.11f)
        }.padding(horizontal = 14.dp)) {
            Box(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                VwCircle(Icons.Filled.KeyboardArrowLeft, "Back", onClose)
                Column(Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Views", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Profile Views", color = vwSoft, fontSize = 12.sp)
                }
                Box(Modifier.align(Alignment.TopEnd)) {
                    VwCircle(Icons.Outlined.IosShare, "Share") {
                        ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "My profile has " + total + " views on UR JobRes"), "Share"))
                    }
                }
            }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                item {
                    val shape = RoundedCornerShape(16.dp)
                    Column(Modifier.fillMaxWidth().clip(shape).background(Brush.verticalGradient(listOf(Color(0xFF0A1440), Color(0xFF050B26)))).border(1.5.dp, vwGrad, shape)) {
                        Box(Modifier.fillMaxWidth().height(134.dp).padding(13.dp)) {
                            if (logo != 0) Image(painterResource(logo), null, Modifier.align(Alignment.TopEnd).size(128.dp).graphicsLayer { scaleX = 1.45f; scaleY = 1.45f; translationX = -16.dp.toPx() }.alpha(0.4f))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("TOTAL VIEWS", color = vwSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Outlined.Visibility, null, tint = vwBlue, modifier = Modifier.size(13.dp))
                                }
                                Text(total.toString(), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                                Text("All time", color = vwSoft, fontSize = 11.sp)
                                Text(pct, color = if (growth < 0) Color(0xFFFF6B6B) else vwGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("vs last 7 days", color = vwSoft, fontSize = 10.sp)
                            }
                            Row(Modifier.align(Alignment.BottomEnd).border(1.dp, Color(0xFF2A55A0), RoundedCornerShape(10.dp)).padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Visibility, null, tint = vwBlue, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(total.toString() + " views", color = vwBlue, fontSize = 11.sp)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(vwLine))
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            VwStat(Icons.Outlined.Visibility, total.toString(), "Total", Modifier.weight(1f))
                            Box(Modifier.width(1.dp).height(28.dp).background(vwLine))
                            VwStat(Icons.Outlined.TrendingUp, "+" + week, "This Week", Modifier.weight(1f))
                            Box(Modifier.width(1.dp).height(28.dp).background(vwLine))
                            VwStat(Icons.Outlined.People, rows.map { it.uid }.distinct().size.toString(), "Unique Viewers", Modifier.weight(1f))
                        }
                    }
                }
                item {
                    val shape = RoundedCornerShape(14.dp)
                    Column(Modifier.fillMaxWidth().clip(shape).background(Color(0xFF050E28)).border(1.dp, vwLine, shape).padding(11.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text("Views in the last " + days + " days", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(fmt.format(Date(first)) + " — " + fmt.format(Date(start)), color = vwSoft, fontSize = 10.sp)
                            }
                            Box {
                                Text("Last " + days + " days  ⌄", color = Color.White, fontSize = 11.sp, modifier = Modifier.border(1.dp, vwLine, RoundedCornerShape(9.dp)).clickable { drop = true }.padding(horizontal = 9.dp, vertical = 5.dp))
                                DropdownMenu(expanded = drop, onDismissRequest = { drop = false }) {
                                    listOf(7, 30, 90).forEach { n -> DropdownMenuItem(text = { Text("Last " + n + " days") }, onClick = { days = n; pick = -1; drop = false }) }
                                }
                            }
                        }
                        val top = maxOf(4, (counts.maxOrNull() ?: 0).let { it + it % 2 })
                        val sel = if (pick in counts.indices) pick else counts.indexOf(counts.maxOrNull() ?: 0)
                        val reveal = remember { Animatable(0f) }
                        LaunchedEffect(days, rows.size) { reveal.snapTo(0f); reveal.animateTo(1f, tween(1200)) }
                        val pulse by rememberInfiniteTransition(label = "p").animateFloat(0f, 1f, infiniteRepeatable(tween(1400)), label = "r")
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp).height(122.dp)) {
                            Column(Modifier.width(18.dp).fillMaxHeight().padding(top = 22.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                listOf(top, top / 2, 0).forEach { Text(it.toString(), color = vwSoft, fontSize = 9.sp) }
                            }
                            BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                                val step = maxWidth / days
                                Canvas(Modifier.fillMaxSize().pointerInput(days) { detectTapGestures { pick = (it.x / (size.width.toFloat() / days)).toInt().coerceIn(0, days - 1) } }) {
                                    val hi = 30.dp.toPx()
                                    val lo = size.height - 6.dp.toPx()
                                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                                    drawLine(vwLine, Offset(0f, hi), Offset(size.width, hi), pathEffect = dash)
                                    drawLine(vwLine, Offset(0f, (hi + lo) / 2), Offset(size.width, (hi + lo) / 2), pathEffect = dash)
                                    drawLine(vwLine, Offset(0f, lo), Offset(size.width, lo))
                                    val pts = counts.mapIndexed { i, c -> Offset(size.width * (i + 0.5f) / days, lo - (lo - hi) * c / top) }
                                    val path = Path().apply {
                                        moveTo(pts[0].x, pts[0].y)
                                        for (i in 1 until pts.size) {
                                            val mid = (pts[i - 1].x + pts[i].x) / 2
                                            cubicTo(mid, pts[i - 1].y, mid, pts[i].y, pts[i].x, pts[i].y)
                                        }
                                    }
                                    val fill = Path().apply { addPath(path); lineTo(pts.last().x, lo); lineTo(pts.first().x, lo); close() }
                                    clipRect(right = size.width * reveal.value) {
                                    drawPath(fill, Brush.verticalGradient(listOf(Color(0x885A2CE8), Color(0x000A1A50)), startY = hi, endY = lo))
                                    drawPath(path, vwGrad, style = Stroke(2.dp.toPx()))
                                    pts.forEachIndexed { i, p ->
                                        if (days == 7 || i == sel) {
                                            drawCircle(Color(0xFF6A4CFF), if (i == sel) 6.dp.toPx() else 4.dp.toPx(), p)
                                            drawCircle(Color.White, 2.dp.toPx(), p)
                                            if (i == sel) drawCircle(Color(0xFF9A6CFF).copy(alpha = 1f - pulse), (6f + 10f * pulse).dp.toPx(), p)
                                        }
                                    }
                                    }
                                }
                                val x = (step * (sel + 0.5f) - 25.dp).coerceIn(0.dp, maxWidth - 50.dp)
                                val y = (30.dp + (maxHeight - 36.dp) * (1f - counts[sel].toFloat() / top) - 43.dp).coerceAtLeast(0.dp)
                                Column(Modifier.offset(x = x, y = y).width(50.dp).background(Color(0xFF0B1A4A), RoundedCornerShape(8.dp)).border(1.dp, Color(0xFF2A55A0), RoundedCornerShape(8.dp)).padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(counts[sel].toString(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(fmt.format(Date(first + sel * day)), color = vwSoft, fontSize = 9.sp)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(start = 18.dp)) {
                            if (days == 7) (0 until 7).forEach { i ->
                                Text(SimpleDateFormat("EEE", Locale.US).format(Date(first + i * day)), color = vwSoft, fontSize = 9.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f))
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(Color(0xFF7A4CFF), CircleShape))
                            Text("  Daily views", color = vwSoft, fontSize = 10.sp, modifier = Modifier.weight(1f))
                            Text(pct + " growth", color = vwGreen, fontSize = 10.sp, modifier = Modifier.background(Color(0x3319A05A), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent Viewers", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp))
                        Text(rows.size.toString(), color = Color.White, fontSize = 11.sp, modifier = Modifier.background(Color(0xFF0E2766), CircleShape).padding(horizontal = 7.dp, vertical = 1.dp))
                        Spacer(Modifier.weight(1f))
                        Text(if (all) "Show less" else "See all  ›", color = vwBlue, fontSize = 12.sp, modifier = Modifier.clickable { all = !all })
                    }
                }
                if (rows.isEmpty()) item { Text(if (failed) "Couldn't load viewers" else "No viewers yet", color = vwSoft, fontSize = 12.sp) }
                items(if (all) sorted else sorted.take(5), key = { it.post + it.uid }) { r ->
                    val info by rememberProfile(r.uid)
                    var nm by remember { mutableStateOf("User") }
                    LaunchedEffect(r.uid) { FirebaseFirestore.getInstance().collection("users").document(r.uid).get().addOnSuccessListener { nm = it.getString("nick") ?: it.getString("name") ?: "User" } }
                    val user = (info?.username ?: "").removePrefix("@")
                    val shape = RoundedCornerShape(10.dp)
                    Row(Modifier.fillMaxWidth().clip(shape).background(Color(0xFF06102A)).border(1.dp, vwLine, shape).padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(vwGrad), contentAlignment = Alignment.Center) {
                            val ph = info?.photo
                            if (ph != null) Image(ph, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            else Text(nm.take(2).uppercase(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 7.dp)) {
                            Text(nm, color = Color.White, fontSize = 12.sp, maxLines = 1)
                            if (user.isNotBlank()) Text("@" + user, color = vwSoft, fontSize = 10.sp, maxLines = 1)
                        }
                        Row(Modifier.width(116.dp).border(1.dp, vwLine, RoundedCornerShape(8.dp)).padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(25.dp).background(Color(0xFF0D2568), RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
                                Text(r.title, color = vwBlue, fontSize = 7.sp, maxLines = 1)
                            }
                            Column(Modifier.padding(start = 5.dp)) {
                                Text(r.title, color = vwBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(r.body, color = Color(0xFFD0D9EE), fontSize = 9.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                        }
                        Text(if (r.at > 0) android.text.format.DateUtils.getRelativeTimeSpanString(r.at, System.currentTimeMillis(), 60000L, android.text.format.DateUtils.FORMAT_ABBREV_RELATIVE).toString() + " ›" else "›", color = vwSoft, fontSize = 9.sp, modifier = Modifier.padding(start = 6.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp).height(36.dp).clip(RoundedCornerShape(11.dp)).background(vwGrad).clickable { insights = true }, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Visibility, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(7.dp))
                Text("View Post Insights", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (insights) AlertDialog(onDismissRequest = { insights = false }, confirmButton = { TextButton({ insights = false }) { Text("Close") } }, title = { Text("Post Insights") },
            text = { Column { if (rows.isEmpty()) Text("No views yet") else rows.groupBy { it.post }.values.sortedByDescending { it.size }.take(10).forEach { Text(it[0].title + ": " + it.size + " views") } } })
    }
}
