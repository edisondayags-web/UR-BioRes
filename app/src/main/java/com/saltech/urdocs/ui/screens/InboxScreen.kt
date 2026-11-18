package com.saltech.urdocs.ui.screens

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

private data class InboxItem(
    val id: String, val kind: String, val title: String,
    val line1: String, val label: String, val time: String,
    val unread: Boolean, val jobId: String
)

private fun kindColor(k: String) = when (k) {
    "like" -> Color(0xFFD50032)
    "comment", "reply" -> Color(0xFF9C27B0)
    "share" -> Color(0xFF00796B)
    "contact" -> Color(0xFF2E7D32)
    "expired" -> Color(0xFFC62828)
    "mention" -> Color(0xFFEF6C00)
    "badge_approved" -> Color(0xFF1A5CFF)
    "badge_declined", "badge_revoked" -> Color(0xFFE53935)
    else -> Color(0xFF1E5BFF)
}

private fun kindIcon(k: String): ImageVector = when (k) {
    "like" -> Icons.Outlined.FavoriteBorder
    "comment", "reply" -> Icons.Outlined.ChatBubbleOutline
    "share" -> Icons.Outlined.Share
    "contact" -> Icons.Outlined.Phone
    "expired" -> Icons.Outlined.Info
    "mention" -> Icons.Outlined.AlternateEmail
    "badge_approved" -> Icons.Outlined.CheckCircle
    "badge_declined", "badge_revoked" -> Icons.Outlined.Warning
    else -> Icons.Outlined.Person
}

@Composable
private fun StaggerIn(delayMs: Long, play: Boolean = true, content: @Composable () -> Unit) {
    val a = remember { Animatable(if (play) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (play) {
            delay(delayMs)
            a.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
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
    var loaded by remember { mutableStateOf(false) }
    val seen = remember { mutableSetOf<String>() }
    LaunchedEffect(Unit) {
        JobSocial.loadNotifs { list ->
            all.clear()
            all.addAll(list.map { n ->
                val lbl = when (n.type) { "like" -> "Like"; "comment" -> "Comment"; "reply" -> "Reply"; "share" -> "Share"; "contact" -> "Contact"; "expired" -> "Expired"; "mention" -> "Mention"; "badge_approved", "badge_declined", "badge_revoked" -> "Blue badge"; else -> "" }
                InboxItem(n.id, n.type, n.fromName, n.text, lbl, JobSocial.ago(n.at), !n.read, n.jobId)
            })
            loaded = true
        }
    }
    var tab by remember { mutableStateOf(0) }
    var q by remember { mutableStateOf("") }
    var badgeMsg by remember { mutableStateOf<InboxItem?>(null) }
    var founderMsg by remember { mutableStateOf(false) }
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
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { badgeMsg = null },
                    containerColor = Color(0xFF0A1630),
                    title = { Text("Congratulations", color = Color.White) },
                    text = { Text("Your blue badge request has been approved.", color = Color(0xFFDCE6FA)) },
                    confirmButton = { androidx.compose.material3.TextButton(onClick = { badgeMsg = null }) { Text("Got it", color = Color(0xFF1A5CFF)) } }
                )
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
                dismissButton = { androidx.compose.material3.TextButton(onClick = { founderMsg = false; FounderFollow.unfollow() }) { Text("Unfollow", color = Color(0xFFE53935)) } }
            )
        }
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
                            .background(Color(0xFF08122B))
                            .border(1.dp, Color(0xFF16264A), RoundedCornerShape(26.dp))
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
                            Icons.Outlined.Edit, "Edit",
                            tint = if (all.isEmpty()) Color(0xFF3A4A6B) else Color(0xFF2E8BFF),
                            modifier = Modifier.size(28.dp).clip(CircleShape).clickable(enabled = all.isNotEmpty()) { selecting = true; picked.clear() }
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            StaggerIn(160) {
                Row(
                    Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InboxPill("All", all.size, Icons.Outlined.ChatBubbleOutline, tab == 0, Modifier.weight(1f)) { tab = 0 }
                    InboxPill("Unread", all.count { it.unread }, Icons.Outlined.Notifications, tab == 1, Modifier.weight(1.2f)) { tab = 1 }
                    InboxPill("Contacts", all.count { it.kind == "contact" }, Icons.Outlined.Phone, tab == 2, Modifier.weight(1.3f)) { tab = 2 }
                }
            }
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
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(shown, key = { _, n -> n.id }) { index, n ->
                        val play = remember { seen.add(n.id) }
                        StaggerIn(delayMs = index.coerceAtMost(8) * 70L, play = play) {
                            val c = kindColor(n.kind)
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                    .background(if (n.unread) Color(0x472E8BFF) else Color(0xB808122B))
                                    .border(1.dp, if (n.unread) Color(0x8C5AA9FF) else Color(0xFF16264A), RoundedCornerShape(18.dp))
                                    .clickable {
                                        if (selecting) {
                                            if (n.id in picked) picked.remove(n.id) else picked.add(n.id)
                                        } else {
                                            if (n.unread) { upd(n.id) { x -> x.copy(unread = false) }; JobSocial.markRead(n.id) }
                                            if (n.kind == "founder_follow") founderMsg = true else if (n.kind == "badge_approved" || n.kind == "badge_declined" || n.kind == "badge_revoked") badgeMsg = n
                                            else if (n.kind == "expired") { if (n.jobId.isNotBlank()) JobSocial.pendingRepostJobId = n.jobId; onPost() } else if (n.jobId.isNotBlank()) { if (n.kind == "comment" || n.kind == "reply") JobSocial.pendingCommentJobId = n.jobId; onOpenPost(n.jobId) }
                                        }
                                    }
                                    .padding(14.dp),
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
                                    Modifier.size(54.dp).clip(CircleShape)
                                        .background(c),
                                    contentAlignment = Alignment.Center
                                ) { Icon(kindIcon(n.kind), null, tint = Color.White, modifier = Modifier.size(26.dp)) }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(n.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f), maxLines = 1)
                                        Text(n.time, color = Color(0xFF8FA3C7), fontSize = 12.sp)
                                    }
                                    Text(when (n.kind) { "badge_approved" -> "Your blue badge request was approved"; "badge_declined" -> "Request declined. Tap to see why"; "badge_revoked" -> "Your blue badge was revoked. Tap to see why"; else -> n.line1 }, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (n.label.isNotBlank()) Box(Modifier.padding(top = 4.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(kindColor(n.kind).copy(alpha = 0.35f)).padding(horizontal = 12.dp, vertical = 4.dp)) { Text(n.label, color = Color.White, fontSize = 13.sp, maxLines = 1) }
                                }
                                Spacer(Modifier.width(10.dp))
                                if (n.unread) {
                                    Box(
                                        Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF2E8BFF))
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
