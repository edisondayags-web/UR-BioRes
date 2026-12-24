package com.saltech.urdocs.ui.screens

import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material.icons.outlined.DoneAll
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material.icons.outlined.Notifications

private data class InboxItem(
    val id: String, val kind: String, val title: String,
    val line1: String, val label: String, val time: String,
    val unread: Boolean, val jobId: String, val commentId: String = ""
)

private fun kindColor(k: String) = when (k) {
    "like" -> Color(0xFFD50032)
    "comment", "reply" -> Color(0xFF9C27B0)
    "share" -> Color(0xFF00796B)
    "contact" -> Color(0xFF2E7D32)
    "expired" -> Color(0xFFC62828)
    "mention" -> Color(0xFFEF6C00)
    "badge_approved" -> Color(0xFF1A5CFF)
    "badge_declined", "badge_revoked", "badge_expired", "badge_warning" -> Color(0xFFE53935)
    else -> Color(0xFF1E5BFF)
}

private fun kindIcon(k: String): ImageVector = when (k) {
    "like" -> Icons.Outlined.FavoriteBorder
    "comment", "reply" -> Icons.Outlined.ChatBubbleOutline
    "share" -> Icons.Outlined.Share
    "contact" -> Icons.Outlined.Phone
    "expired" -> Icons.Outlined.Info
    "mention" -> Icons.Outlined.AlternateEmail
    "founder_follow" -> Icons.Outlined.Notifications
    "badge_approved" -> Icons.Outlined.CheckCircle
    "badge_declined", "badge_revoked", "badge_expired", "badge_warning" -> Icons.Outlined.Warning
    else -> Icons.Outlined.Person
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.icCardGlow(c: Color, unread: Boolean) {
    val k = if (unread) 1f else 0.65f
    val w = size.width
    val h = size.height
    drawRect(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(c.copy(alpha = 0.40f * k), Color.Transparent), startX = 0f, endX = w * 0.22f))
    drawRect(brush = androidx.compose.ui.graphics.Brush.radialGradient(listOf(c.copy(alpha = 0.50f * k), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w, h), radius = w * 0.32f))
    drawRoundRect(
        brush = androidx.compose.ui.graphics.Brush.linearGradient(
            0f to c.copy(alpha = 0.95f * k), 0.28f to Color.Transparent, 0.6f to Color.Transparent, 1f to c.copy(alpha = 0.95f * k),
            start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(w, h)
        ),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx())
    )
}

@Composable
private fun StaggerIn(delayMs: Long, play: Boolean = true, content: @Composable () -> Unit) {
    val a = remember { Animatable(if (play) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (play) {
            delay(delayMs)
            a.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
        }
    }
    Box(Modifier.graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 48f }) { content() }
}

@Composable
private fun InboxPill(
    label: String, count: Int, icon: ImageVector, on: Boolean,
    modifier: Modifier, onClick: () -> Unit
) {
    val fg = if (on) Color.White else Color(0xFF8FA3C7)
    Row(
        modifier.height(46.dp).clip(RoundedCornerShape(23.dp))
            .then(
                if (on) Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF0A62FF), Color(0xFF2E8BFF))))
                else Modifier.background(Color(0xFF08122B)).border(1.dp, Color(0xFF16264A), RoundedCornerShape(23.dp))
            )
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        if (count > 0) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.size(22.dp).clip(CircleShape)
                    .background(if (on) Color(0x33FFFFFF) else Color(0xFF16264A)),
                contentAlignment = Alignment.Center
            ) { Text("$count", color = Color.White, fontSize = 12.sp) }
        }
    }
}

@Composable
fun InboxScreen(
    onHome: () -> Unit, onPost: () -> Unit, onChat: () -> Unit,
    onProfile: () -> Unit = {}, onOpenPost: (String) -> Unit = {}
) {
    val all = remember { mutableStateListOf<InboxItem>() }
    var refreshTick by remember { mutableStateOf(0) }
    var loaded by remember { mutableStateOf(false) }
    val seen = remember { mutableSetOf<String>() }
    LaunchedEffect(refreshTick) {
        JobSocial.loadNotifs { list ->
            all.clear()
            all.addAll(list.map { n ->
                val lbl = when (n.type) { "like" -> "Like"; "comment" -> "Comment"; "reply" -> "Reply"; "share" -> "Share"; "contact" -> "Contact"; "expired" -> "Expired"; "mention" -> "Mention"; "badge_approved", "badge_declined", "badge_revoked" -> "Blue badge"; else -> "" }
                InboxItem(n.id, n.type, n.fromName, n.text, lbl, JobSocial.ago(n.at), !n.read, n.jobId, n.commentId)
            })
            loaded = true
        }
    }
    var tab by remember { mutableStateOf(0) }
    val inboxState = androidx.compose.foundation.lazy.rememberLazyListState()
    val pullThr = with(androidx.compose.ui.platform.LocalDensity.current) { 80.dp.toPx() }
    var pullPx by remember { mutableStateOf(0f) }
    var pulling by remember { mutableStateOf(false) }
    LaunchedEffect(pulling) { if (pulling) { kotlinx.coroutines.delay(900); pulling = false; pullPx = 0f } }
    val pullConn = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(available: androidx.compose.ui.geometry.Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): androidx.compose.ui.geometry.Offset {
                if (pullPx > 0f && available.y < 0f && !pulling) {
                    val d = maxOf(available.y, -pullPx)
                    pullPx += d
                    return androidx.compose.ui.geometry.Offset(0f, d)
                }
                return androidx.compose.ui.geometry.Offset.Zero
            }
            override fun onPostScroll(consumed: androidx.compose.ui.geometry.Offset, available: androidx.compose.ui.geometry.Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): androidx.compose.ui.geometry.Offset {
                if (source == androidx.compose.ui.input.nestedscroll.NestedScrollSource.Drag && available.y > 0f && !pulling && inboxState.firstVisibleItemIndex == 0 && inboxState.firstVisibleItemScrollOffset == 0) {
                    pullPx = (pullPx + available.y * 0.5f).coerceAtMost(pullThr * 1.5f)
                    return androidx.compose.ui.geometry.Offset(0f, available.y)
                }
                return androidx.compose.ui.geometry.Offset.Zero
            }
            override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                if (!pulling) { if (pullPx >= pullThr) { pulling = true; refreshTick++ } else pullPx = 0f }
                return androidx.compose.ui.unit.Velocity.Zero
            }
        }
    }
    var q by remember { mutableStateOf("") }
    var badgeMsg by remember { mutableStateOf<InboxItem?>(null) }
    var founderMsg by remember { mutableStateOf(false) }
    var showFounderProfile by remember { mutableStateOf(false) }
    var showReapply by remember { mutableStateOf(false) }
    var selecting by remember { mutableStateOf(false) }
    val picked = remember { mutableStateListOf<String>() }
    BackHandler { if (selecting) { picked.clear(); selecting = false } else onHome() }
    val shown = all.filter {
        (tab == 0 || (tab == 1 && it.unread) || (tab == 2 && it.kind == "contact")) &&
            (q.isBlank() || (it.title + " " + it.line1).contains(q, true))
    }
    fun upd(id: String, f: (InboxItem) -> InboxItem) {
        val i = all.indexOfFirst { it.id == id }
        if (i >= 0) all[i] = f(all[i])
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        PremiumWaveBackground(Modifier.fillMaxSize())
        badgeMsg?.let { bm ->
            if (bm.kind == "badge_approved") {
                BadgeApprovedScreen(onClose = { badgeMsg = null }, onViewProfile = { badgeMsg = null; onProfile() })
            } else if (bm.kind == "badge_revoked") {
                BadgeRevokedScreen(reason = bm.line1, onClose = { badgeMsg = null })
            } else {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { badgeMsg = null },
                    containerColor = Color(0xFF0A1630),
                    title = { Text(if (bm.kind == "badge_revoked") "Badge revoked" else "SORRY", color = Color.White) },
                    text = { Text(if (bm.kind == "badge_revoked") "Your blue badge was removed due to: " + bm.line1 + "." else "We were unable to approve your blue badge request due to: " + bm.line1 + ". You may correct it and reapply. Thank you!", color = Color(0xFFDCE6FA)) },
                    confirmButton = { androidx.compose.material3.TextButton(onClick = { badgeMsg = null; if (bm.kind != "badge_revoked") showReapply = true }) { Text(if (bm.kind == "badge_revoked") "Got it" else "Reapply", color = Color(0xFF1A5CFF)) } },
                    dismissButton = { androidx.compose.material3.TextButton(onClick = { badgeMsg = null }) { Text("Close", color = Color(0xFF8FA3C7)) } }
                )
            }
        }
        if (founderMsg) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { founderMsg = false },
                containerColor = Color(0xFF0A1630),
                title = { Text("Sal-Tech", color = Color.White) },
                text = { Text("We've added you as a follower so you never miss app updates, like new versions and features. You can unfollow anytime.", color = Color(0xFFDCE6FA)) },
                confirmButton = { androidx.compose.material3.TextButton(onClick = { founderMsg = false }) { Text("Got it", color = Color(0xFF1A5CFF)) } },
                dismissButton = { androidx.compose.material3.TextButton(onClick = { founderMsg = false; showFounderProfile = true }) { Text("View", color = Color(0xFF1A5CFF)) } }
            )
        }
        if (showFounderProfile) UserProfileFullDialog(FounderFollow.FOUNDER_UID, "Sal-Tech", onClose = { showFounderProfile = false })
        if (showReapply) BadgeApplyDialog(onDismiss = { showReapply = false })
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Spacer(Modifier.height(12.dp))
            StaggerIn(0) {
                Row(
                    Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f).height(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color(0xFF0A0D14))
                            .border(1.dp, Color(0xFF1C2230), RoundedCornerShape(26.dp))
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Search, null, tint = Color(0xFF8FA3C7), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = q, onValueChange = { q = it }, singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                            cursorBrush = SolidColor(Color(0xFF2E8BFF)),
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                Box {
                                    if (q.isEmpty()) Text("Search notifications...", color = Color(0xFF55607A), fontSize = 16.sp)
                                    inner()
                                }
                            }
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (selecting) {
                        if (picked.isNotEmpty()) {
                            Text("${picked.size}", color = Color(0xFF8FA3C7), fontSize = 14.sp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Icon(
                            Icons.Outlined.DeleteOutline, "Delete selected",
                            tint = if (picked.isEmpty()) Color(0xFF4A3A45) else Color(0xFFFF5A5F),
                            modifier = Modifier.size(28.dp).clip(CircleShape).clickable(enabled = picked.isNotEmpty()) {
                                picked.toList().forEach { JobSocial.deleteNotif(it) }
                                all.removeAll { x -> x.id in picked }
                                picked.clear()
                                selecting = false
                            }
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            Icons.Outlined.Close, "Cancel", tint = Color(0xFF8FA3C7),
                            modifier = Modifier.size(26.dp).clip(CircleShape).clickable { picked.clear(); selecting = false }
                        )
                    } else {
                        Icon(
                            androidx.compose.ui.graphics.vector.ImageVector.Builder("pen", 24.dp, 24.dp, 24f, 24f).addPath(
                                pathData = androidx.compose.ui.graphics.vector.addPathNodes("M11 4H5a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2h13a2 2 0 0 0 2-2v-6M18.5 2.5a2.1 2.1 0 0 1 3 3L12 15l-4 1 1-4z"),
                                stroke = SolidColor(Color.White), strokeLineWidth = 2f,
                                strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
                                strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round
                            ).build(), "Edit",
                            tint = if (all.isEmpty()) Color(0xFF3A4A6B) else Color.White,
                            modifier = Modifier.size(28.dp).clip(CircleShape).clickable(enabled = all.isNotEmpty()) { selecting = true; picked.clear() }
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            StaggerIn(160) {
                Row(
                    Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0E1422))
                        .border(1.dp, Color(0xFF1F2A40), RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val unread = all.count { it.unread }
                    val marked = remember { mutableStateOf(false) }
                    Box(
                        Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(9.dp))
                            .background(if (tab == 0 && !marked.value) Color.White else Color.Transparent)
                            .clickable { tab = 0; marked.value = false },
                        contentAlignment = Alignment.Center
                    ) { Text("All ${all.size}", color = if (tab == 0 && !marked.value) Color.Black else Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
                    Row(
                        Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(9.dp))
                            .background(if (tab == 1 && !marked.value) Color.White else Color.Transparent)
                            .clickable { tab = 1; marked.value = false },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Unread", color = if (tab == 1 && !marked.value) Color.Black else Color.White, fontSize = 14.sp)
                        if (unread > 0) {
                            Spacer(Modifier.width(6.dp))
                            Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFF2D3A)))
                        }
                    }
                    Box(Modifier.width(1.dp).height(22.dp).background(Color(0xFF2A3550)))
                    Box(
                        Modifier.weight(1.4f).height(36.dp).clip(RoundedCornerShape(9.dp))
                            .background(if (marked.value) Color.White else Color.Transparent)
                            .clickable {
                                marked.value = true
                                for (i in all.indices) {
                                    if (all[i].unread) {
                                        val nid = all[i].id
                                        all[i] = all[i].copy(unread = false)
                                        JobSocial.markRead(nid)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { Text("Mark all as Read", color = if (marked.value) Color.Black else Color.White, fontSize = 14.sp) }
                }
            }
            Spacer(Modifier.height(36.dp))
            Text("Notifications", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(12.dp))
            if (shown.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (loaded) {
                        Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.MailOutline, null, tint = Color(0xFF2E8BFF), modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (all.isEmpty()) "No notifications yet" else "Nothing here",
                                color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (all.isEmpty()) "Likes, comments, and contacts on your posts will show up here."
                                else "Try another filter or clear your search.",
                                color = Color(0xFF8FA3C7), fontSize = 14.sp, textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                if (pulling || pullPx > 0f) {
                    Box(Modifier.fillMaxWidth().height(36.dp), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    }
                }
                LazyColumn(
                    Modifier.weight(1f).nestedScroll(pullConn),
                    state = inboxState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(shown, key = { _, n -> n.id }) { index, n ->
                        val play = remember { seen.add(n.id) }
                        StaggerIn(delayMs = index.coerceAtMost(8) * 40L, play = play) {
                            val c = kindColor(n.kind)
                            val pv = unreadPulse(n.unread)
                            Row(
                                Modifier.fillMaxWidth().graphicsLayer { val k = pv.value; val p = if (k < 0.5f) k * 2f else (1f - k) * 2f; scaleX = 1f + 0.02f * p; scaleY = scaleX }.clip(RoundedCornerShape(16.dp)).background(Color(0xFF05070C)).drawBehind { icCardGlow(c, n.unread) }
                                    .clickable {
                                        if (selecting) {
                                            if (n.id in picked) picked.remove(n.id) else picked.add(n.id)
                                        } else {
                                            if (n.unread) { upd(n.id) { x -> x.copy(unread = false) }; JobSocial.markRead(n.id) }
                                            if (n.kind == "founder_follow") founderMsg = true else if (n.kind == "badge_expired" || n.kind == "badge_warning") showReapply = true else if (n.kind == "badge_approved" || n.kind == "badge_declined" || n.kind == "badge_revoked") badgeMsg = n
                                            else if (n.kind == "expired") { if (n.jobId.isNotBlank()) JobSocial.pendingRepostJobId = n.jobId; onPost() } else if (n.jobId.isNotBlank()) { if (n.kind == "comment" || n.kind == "reply" || n.commentId.isNotBlank()) JobSocial.pendingCommentJobId = n.jobId; JobSocial.pendingCommentId = n.commentId.takeIf { it.isNotBlank() }; onOpenPost(n.jobId) }
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (selecting) {
                                    val on = n.id in picked
                                    Box(
                                        Modifier.size(24.dp).clip(CircleShape)
                                            .background(if (on) Color(0xFF2E8BFF) else Color.Transparent)
                                            .border(2.dp, if (on) Color(0xFF2E8BFF) else Color(0xFF4A5B80), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) { if (on) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                                    Spacer(Modifier.width(10.dp))
                                }
                                Box(
                                    Modifier.size(40.dp).clip(CircleShape)
                                        .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(c.copy(alpha = 0.85f), c.copy(alpha = 0.45f))))
                                        .border(2.dp, c, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Icon(kindIcon(n.kind), null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                                Spacer(Modifier.width(10.dp))
                                Box(Modifier.width(1.dp).height(36.dp).background(Color(0x22FFFFFF)))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(n.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f), maxLines = 1)
                                        Text(n.time, color = Color(0xFF8FA3C7), fontSize = 11.sp)
                                    }
                                    Text(when (n.kind) { "badge_approved" -> "Your blue badge request was approved"; "badge_declined" -> "Request declined. Tap to see why"; "badge_revoked" -> "Your blue badge was revoked. Tap to see why"; else -> n.line1 }, color = Color.White, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (n.label.isNotBlank() || n.kind == "founder_follow") Box(Modifier.padding(top = 3.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(kindColor(n.kind).copy(alpha = 0.35f)).padding(horizontal = 10.dp, vertical = 2.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(kindIcon(n.kind), null, tint = Color.White, modifier = Modifier.size(12.dp)); Spacer(Modifier.width(4.dp)); Text(if (n.kind == "founder_follow") "Updates" else n.label, color = Color.White, fontSize = 11.sp, maxLines = 1) } }
                                }
                                Spacer(Modifier.width(10.dp))
                                if (n.unread) {
                                    Box(
                                        Modifier.size(12.dp).graphicsLayer { val k = pv.value; val p = if (k < 0.5f) k * 2f else (1f - k) * 2f; scaleX = 1f + 0.3f * p; scaleY = scaleX }.drawBehind { val k = pv.value; drawCircle(Color(0xFF2E8BFF).copy(alpha = 0.7f * (1f - k)), radius = size.minDimension / 2f * (1f + 1.8f * k)) }.clip(CircleShape).background(Color(0xFF2E8BFF))
                                    )
                                } else if (!selecting) {
                                    Icon(Icons.Outlined.ChevronRight, null, tint = Color(0xFF4A5B80), modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        AppBottomBar(
            selected = "inbox",
            modifier = Modifier.align(Alignment.BottomCenter),
            onPost = onPost, onChat = onChat, onHome = onHome, onProfile = onProfile
        )
    }
}


@androidx.compose.runtime.Composable
private fun unreadPulse(on: Boolean): androidx.compose.runtime.State<Float> {
    if (!on) return androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0f) }
    return androidx.compose.animation.core.rememberInfiniteTransition(label = "urPulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1200, easing = androidx.compose.animation.core.LinearEasing)),
        label = "urPulse"
    )
}
