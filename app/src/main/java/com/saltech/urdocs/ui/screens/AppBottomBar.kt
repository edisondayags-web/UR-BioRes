package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

private data class BarTab(val key: String, val label: String, val icon: ImageVector)

@Composable
fun AppBottomBar(
    selected: String,
    modifier: Modifier = Modifier,
    onPost: () -> Unit = {},
    onChat: () -> Unit = {},
    onHome: () -> Unit = {},
    onInbox: () -> Unit = {},
    onProfile: () -> Unit = {},
    transparent: Boolean = false
) {
    val barBg = if (transparent) Color.Transparent else Color(0xFF030A1E)
    val scanPhase by rememberInfiniteTransition(label = "scan").animateFloat(0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "phase")
    val tabs = listOf(
        BarTab("post", "Post a Job", Icons.Outlined.WorkOutline),
        BarTab("chat", "Chat AI", Icons.Outlined.ChatBubbleOutline),
        BarTab("home", "Home", Icons.Outlined.Home),
        BarTab("templates", "Templates", Icons.Outlined.GridView),
        BarTab("inbox", "Inbox", Icons.Outlined.Inbox),
        BarTab("profile", "Profile", Icons.Outlined.Person)
    )
    var showTpl by remember { mutableStateOf(false) }
    var unread by remember { mutableStateOf(0) }
    val myUid = JobSocial.uid()
    DisposableEffect(myUid) {
        val reg = JobSocial.listenUnread { unread = it }
        onDispose { reg?.remove() }
    }
    if (showTpl) TemplatesMenu(onDismiss = { showTpl = false }, onPick = { r -> showTpl = false; BarNav.go(r) })
    Row(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(barBg)
            .navScanLine { scanPhase }
            .navigationBarsPadding()
            .height(56.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { t ->
            val on = t.key == selected
            val c = if (on) Color(0xFF2E8BFF) else Color(0xFF8FA3C7)
            val src = remember { MutableInteractionSource() }
            val pressed by src.collectIsPressedAsState()
            val sc by animateFloatAsState(if (pressed) 0.88f else 1f, spring(dampingRatio = 0.4f, stiffness = 500f), label = "tab")
            Column(
                Modifier.weight(1f).fillMaxHeight().graphicsLayer(scaleX = sc, scaleY = sc).clickable(
                    interactionSource = src,
                    indication = LocalIndication.current
                ) {
                    when (t.key) {
                        "post" -> onPost()
                        "chat" -> onChat()
                        "home" -> onHome()
                        "templates" -> showTpl = true
                        "inbox" -> onInbox()
                        else -> onProfile()
                    }
                },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    Icon(t.icon, null, tint = c, modifier = Modifier.size(22.dp))
                    if (t.key == "inbox" && unread > 0) {
                        Box(
                            Modifier.align(Alignment.TopEnd)
                                .offset(x = 9.dp, y = (-5).dp)
                                .defaultMinSize(minWidth = 16.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE53935))
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (unread > 15) "15+" else "$unread",
                                color = Color.White, fontSize = 9.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1
                            )
                        }
                    }
                }
                Text(t.label, color = c, fontSize = 11.sp, maxLines = 1,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                Box(Modifier.padding(top = 3.dp).width(28.dp).height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (on) c else Color.Transparent))
            }
        }
    }
}

private fun Modifier.navScanLine(phase: () -> Float): Modifier = drawWithCache {
    val w = size.width
    val h = size.height
    val r = 20.dp.toPx()
    val sw = 2.dp.toPx()
    val inset = sw * 0.75f + 0.5f
    val rr = r - inset
    val path = Path().apply {
        moveTo(inset, h)
        lineTo(inset, r)
        arcTo(Rect(inset, inset, inset + 2 * rr, inset + 2 * rr), 180f, 90f, false)
        lineTo(w - r, inset)
        arcTo(Rect(w - inset - 2 * rr, inset, w - inset, inset + 2 * rr), 270f, 90f, false)
        lineTo(w - inset, h)
    }
    val pm = PathMeasure()
    pm.setPath(path, false)
    val len = pm.length
    val tail = len * 0.55f
    val seg = Path()
    val n = 24
    val gn = 12
    onDrawWithContent {
        drawContent()
        drawPath(path, Color(0x2E8FA3C7), style = Stroke(width = 1.5.dp.toPx()))
        val p = phase()
        val head = p * (len + tail)
        val fade = kotlin.math.sin(Math.PI * p).toFloat().coerceIn(0f, 1f)
        for (i in gn - 1 downTo 0) {
            val a = (head - tail * (i + 1) / gn).coerceIn(0f, len)
            val b = (head - tail * i / gn).coerceIn(0f, len)
            if (b - a <= 0.5f) continue
            seg.rewind()
            pm.getSegment(a, b, seg, true)
            val k = 1f - i.toFloat() / gn
            drawPath(seg, Color(0xFF2E8BFF).copy(alpha = k * k * fade * 0.3f),
                style = Stroke(width = sw * (1.5f + 4f * k), cap = StrokeCap.Round))
        }
        for (i in n - 1 downTo 0) {
            val a = (head - tail * (i + 1) / n).coerceIn(0f, len)
            val b = (head - tail * i / n).coerceIn(0f, len)
            if (b - a <= 0.5f) continue
            seg.rewind()
            pm.getSegment(a, b, seg, true)
            val k = 1f - i.toFloat() / n
            drawPath(seg, Color(0xFF5AA9FF).copy(alpha = k * k * fade),
                style = Stroke(width = sw * (0.4f + 1.3f * k), cap = StrokeCap.Round))
        }
        if (head > 0f && head < len && fade > 0.02f) {
            val pos = pm.getPosition(head)
            val rad = 14.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f * fade),
                        Color(0xFF78BEFF).copy(alpha = 0.6f * fade),
                        Color.Transparent
                    ),
                    center = pos,
                    radius = rad
                ),
                radius = rad,
                center = pos
            )
        }
    }
}
