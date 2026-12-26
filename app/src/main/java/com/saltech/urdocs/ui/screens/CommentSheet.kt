package com.saltech.urdocs.ui.screens
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CBg = Color(0xFF000000)
private val CMuted = Color(0xFFC9B3A0)
private val CText = Color(0xFFF3E6DA)
private val CBrown = Color(0xFFD9955F)
private val CBlue = Color(0xFF2E8BFF)
private val CLine = Color(0xFF8A7260)
private val CChip = Color(0xFF1C1C1C)
private val CBar = Color(0xFF111111)
private val CSoft = Color(0xFFE8D5C4)

internal class JobComment(val name: String, val text: String, val id: String = "", val uid: String = "") {
    var at = 0L
    var liked by mutableStateOf(false)
    var likes by mutableStateOf(0)
    var open by mutableStateOf(false)
    var flash by mutableStateOf(false)
    val replies = mutableStateListOf<JobComment>()
}

internal class JobCommentsState {
    val items = mutableStateListOf<JobComment>()
    fun total(): Int = items.sumOf { 1 + it.replies.size }
    fun setAll(rows: List<JobSocial.CommentRow>) {
        items.clear()
        val byId = mutableMapOf<String, JobComment>()
        rows.filter { it.parentId.isEmpty() }.forEach { r ->
            val c = JobComment(r.name, r.text, r.id, r.uid)
            items.add(c)
            byId[r.id] = c
            c.at = r.at
            JobSocial.loadCommentLikes(r.jobId, r.id) { n, m -> c.likes = n; c.liked = m }
        }
        rows.filter { it.parentId.isNotEmpty() }.forEach { r ->
            val rc = JobComment(r.name, r.text, r.id, r.uid)
            rc.at = r.at
            byId[r.parentId]?.replies?.add(rc)
            JobSocial.loadCommentLikes(r.jobId, r.id) { n, m -> rc.likes = n; rc.liked = m }
        }
    }
}

@Composable
private fun CAvatar(name: String, size: Int, photo: androidx.compose.ui.graphics.ImageBitmap? = null, mod: Modifier = Modifier) {
    val pal = listOf(
        Color(0xFF1E3A8A) to Color(0xFFB5D4F4),
        Color(0xFF0F5132) to Color(0xFF9FE1CB),
        Color(0xFF72243E) to Color(0xFFF4C0D1),
        Color(0xFF633806) to Color(0xFFFAC775)
    )
    val p = if (name == "You") CBlue to Color.White else pal[kotlin.math.abs(name.hashCode()) % pal.size]
    Box(mod.size(size.dp).clip(CircleShape).background(p.first), contentAlignment = Alignment.Center) {
        if (photo != null) androidx.compose.foundation.Image(photo, null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize()) else
        Text(name.take(2).uppercase(), color = p.second, fontSize = (size / 3).sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CLike(c: JobComment, jobId: String) {
    val sc by animateFloatAsState(if (c.liked) 1.25f else 1f, spring(dampingRatio = 0.35f), label = "cl")
    val col = if (c.liked) CBlue else CMuted
    Row(
        Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
            c.liked = !c.liked
            c.likes += if (c.liked) 1 else -1
            if (c.id.isNotBlank()) JobSocial.setCommentLike(jobId, c.id, c.liked, c.uid) { c.liked = !c.liked; c.likes += if (c.liked) 1 else -1 }
        }.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(18.dp).graphicsLayer(scaleX = sc, scaleY = sc), contentAlignment = Alignment.Center) {
            if (c.liked) {
                Icon(Icons.Filled.Favorite, "Like", tint = CBlue, modifier = Modifier.size(18.dp))
            } else {
                Icon(Icons.Outlined.FavoriteBorder, "Like", tint = col, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(5.dp))
        Text(if (c.likes > 0) c.likes.toString() else "Like", color = col, fontSize = 12.sp)
    }
}

@Composable
private fun CItem(c: JobComment, reply: Boolean, jobId: String, onReport: () -> Unit, onDelete: () -> Unit, onReply: () -> Unit) {
    val info by rememberProfile(c.uid)
    var showProfile by remember { mutableStateOf(false) }
    var hasBadge by remember(c.uid) { mutableStateOf(false) }
    LaunchedEffect(c.uid) {
        if (c.uid.isNotBlank()) com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(c.uid).get()
            .addOnSuccessListener { hasBadge = BadgeUtil.on(it) }
    }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val shownName = info?.nick?.takeIf { it.isNotBlank() } ?: c.name
    val targetGold = rememberIsProtected(c.uid)
    val ctxC = androidx.compose.ui.platform.LocalContext.current
    val hidePrefs = remember { ctxC.getSharedPreferences("ur_prefs", android.content.Context.MODE_PRIVATE) }
    var hidden by remember(c.id) { mutableStateOf(c.id.isNotBlank() && (hidePrefs.getStringSet("hidden_comments", emptySet()) ?: emptySet()).contains(c.id)) }
    val pulse = if (c.flash) { val p by androidx.compose.animation.core.rememberInfiniteTransition(label = "p").animateFloat(0.2f, 1f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(600), androidx.compose.animation.core.RepeatMode.Reverse), label = "a"); p } else 1f
    if (hidden) return
    if (showProfile) UserProfileFullDialog(c.uid, shownName, onClose = { showProfile = false })
    Row(Modifier.fillMaxWidth().then(if (c.flash) Modifier.border(2.dp, Color.Red.copy(alpha = pulse), RoundedCornerShape(10.dp)) else Modifier).padding(start = if (reply) 60.dp else 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)) {
        CAvatar(shownName, if (reply) 26 else 34, info?.photo, Modifier.clickable { showProfile = true })
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f).pointerInput(c.id, targetGold) {
            detectTapGestures(onLongPress = {
                if (c.uid.isNotBlank() && c.uid != JobSocial.uid() && !targetGold) {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onReport()
                }
            })
        }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(shownName, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { showProfile = true })
                val cGold = rememberIsGold(c.uid) || (c.uid.isNotBlank() && c.uid == JobSocial.uid() && isFounder())
                if (hasBadge || cGold) {
                    Spacer(Modifier.width(4.dp))
                    VerifiedBadge(13.dp, gold = cGold)
                }
                Spacer(Modifier.width(6.dp))
                Text(JobSocial.ago(c.at), color = CMuted, fontSize = 11.sp)
            }
            BioText(c.text, CText, fontSize = 14.sp, lineHeight = 20.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                CLike(c, jobId)
                if (true) {
                    Text(
                        "Reply", color = CMuted, fontSize = 12.sp,
                        modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onReply() }.padding(vertical = 6.dp)
                    )
                }
                var menu by remember { mutableStateOf(false) }
                val mine = c.uid.isNotBlank() && c.uid == JobSocial.uid()
                Box {
                    Icon(
                        Icons.Filled.MoreVert, "More", tint = CMuted,
                        modifier = Modifier.size(20.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { menu = true }
                    )
                    androidx.compose.material3.DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, modifier = Modifier.background(Color(0xFF1C1C1C))) {
                        androidx.compose.material3.DropdownMenuItem(text = { Text("Share comment", color = Color.White) }, onClick = {
                            menu = false
                            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, "$shownName: ${c.text}\n\nvia UR JobRes")
                            }
                            ctxC.startActivity(android.content.Intent.createChooser(send, "Share comment").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                        })
                        if (!mine && c.uid.isNotBlank() && !targetGold) {
                            androidx.compose.material3.DropdownMenuItem(text = { Text("Report comment", color = Color.White) }, onClick = { menu = false; onReport() })
                        }
                        if (mine || isJobAdmin()) {
                            androidx.compose.material3.DropdownMenuItem(text = { Text("Delete comment", color = Color(0xFFFF6B6B)) }, onClick = { menu = false; onDelete() })
                        }
                        if (!mine) {
                            androidx.compose.material3.DropdownMenuItem(text = { Text("Hide comment", color = Color.White) }, onClick = {
                                menu = false
                                val s = (hidePrefs.getStringSet("hidden_comments", emptySet()) ?: emptySet()).toMutableSet()
                                s.add(c.id)
                                hidePrefs.edit().putStringSet("hidden_comments", s).apply()
                                hidden = true
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CStagger(index: Int, settled: Boolean, content: @Composable () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(if (settled) 0L else minOf(index, 5) * 40L)
        a.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
    }
    Box(Modifier.graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 48f }) { content() }
}

@Composable
internal fun JobCommentSheet(state: JobCommentsState, jobId: String, ownerUid: String, postTitle: String, onClose: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val shakeX = remember { androidx.compose.animation.core.Animatable(0f) }
    var badFlash by remember { mutableStateOf(false) }
    var replyTo by remember { mutableStateOf<JobComment?>(null) }
    var replyUid by remember { mutableStateOf("") }
    val follows = remember { mutableStateListOf<Pair<String, String>>() }
    val mentions = remember { androidx.compose.runtime.mutableStateMapOf<String, String>() }
    LaunchedEffect(Unit) {
        val me = JobSocial.uid() ?: return@LaunchedEffect
        val fdb = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        fdb.collection("users").document(me).collection("following").get().addOnSuccessListener { sn ->
            sn.documents.map { it.id }.take(50).forEach { fid ->
                fdb.collection("users").document(fid).get().addOnSuccessListener { d ->
                    val nm = d.getString("nick") ?: d.getString("name") ?: d.getString("displayName")
                    if (nm != null && nm.isNotBlank() && follows.none { it.first == fid }) follows.add(fid to nm)
                }
            }
        }
    }
    val replyFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(replyTo) { if (replyTo != null) { state.items.forEach { p -> p.flash = false; p.replies.forEach { it.flash = false } }; kotlinx.coroutines.delay(100); try { replyFocus.requestFocus() } catch (e: Exception) {} } }
    var reportTarget by remember { mutableStateOf<JobComment?>(null) }
    var deleteTarget by remember { mutableStateOf<JobComment?>(null) }
    var settled by remember { mutableStateOf(false) }
    val vis = remember { MutableTransitionState(false).apply { targetState = true } }
    val listState = rememberLazyListState()
    LaunchedEffect(state.items.size) {
        val tid = JobSocial.pendingCommentId ?: return@LaunchedEffect
        val idx = state.items.indexOfFirst { it.id == tid || it.replies.any { r -> r.id == tid } }
        if (idx < 0) return@LaunchedEffect
        JobSocial.pendingCommentId = null
        val parent = state.items[idx]
        val target = if (parent.id == tid) parent else parent.replies.first { it.id == tid }
        if (target !== parent) parent.open = true
        kotlinx.coroutines.delay(400)
        listState.animateScrollToItem(idx)
        target.flash = true
    }
    val scope = rememberCoroutineScope()
    val none = remember { MutableInteractionSource() }
    LaunchedEffect(Unit) { delay(900); settled = true }
    LaunchedEffect(jobId) { JobSocial.loadComments(jobId) { state.setAll(it) } }
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { val pf = ctx.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE); ProfileSwap.ensureOwner(ctx, pf); JobSocial.syncMyProfile(pf) }

    fun shakeNow() {
        badFlash = true
        scope.launch {
            for (v in floatArrayOf(-12f, 10f, -8f, 6f, -3f, 0f)) shakeX.animateTo(v, androidx.compose.animation.core.tween<Float>(55))
            badFlash = false
        }
    }

    fun send() {
        val t = text.trim()
        if (ModState.muteUntil > System.currentTimeMillis()) { Toast.makeText(ctx, "Your comments are disabled for now. Try again later.", Toast.LENGTH_SHORT).show(); return }
        if (t.isEmpty()) return
        if (ContentFilter.check(t).level == ContentFilter.Level.BLOCK) { shakeNow(); Toast.makeText(ctx, "Please keep it respectful.", Toast.LENGTH_SHORT).show(); return }
        if (JobSocial.uid() == null) {
            Toast.makeText(ctx, "Please log in with Google first", Toast.LENGTH_SHORT).show()
            return
        }
        val r = replyTo
        JobSocial.addComment(jobId, ownerUid, postTitle, t, r?.id ?: "", if (r == null) "" else replyUid) { newId ->
            if (newId == null) {
                Toast.makeText(ctx, "Failed to send luv", Toast.LENGTH_SHORT).show()
            } else {
                val c = JobComment(JobSocial.myName(), t, newId, JobSocial.uid() ?: "")
                JobSocial.sendMentions(jobId, t, mentions.toMap(), newId); mentions.clear()
                c.at = System.currentTimeMillis()
                if (r == null) {
                    state.items.add(c)
                    scope.launch { listState.animateScrollToItem(state.items.lastIndex) }
                } else {
                    r.replies.add(c)
                    r.open = true
                }
            }
        }
        text = ""
        replyTo = null
    }

    reportTarget?.let { rc -> ReportDialog("comment", rc.uid, rc.name, jobId, rc.id, rc.text) { reportTarget = null } }
    deleteTarget?.let { dc ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = Color(0xFF111111),
            title = { Text("Delete comment?", color = Color.White) },
            text = { Text("This can't be undone.", color = CMuted) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    deleteTarget = null
                    JobSocial.deleteComment(jobId, dc.id) { ok ->
                        if (ok) { if (!state.items.remove(dc)) state.items.forEach { p -> p.replies.remove(dc) } }
                        else Toast.makeText(ctx, "Couldn't delete luv", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Delete", color = Color(0xFFFF6B6B)) }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { deleteTarget = null }) { Text("Cancel", color = CMuted) } }
        )
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().background(Color(0x80000000))
                .clickable(interactionSource = none, indication = null) { onClose() }
                .imePadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visibleState = vis,
                enter = slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it }
            ) {
                Column(
                    Modifier.fillMaxWidth().fillMaxHeight(0.72f)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(CBg)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                ) {
                    Box(
                        Modifier.padding(top = 10.dp).width(40.dp).height(4.dp)
                            .clip(RoundedCornerShape(2.dp)).background(Color(0x4DFFFFFF))
                            .align(Alignment.CenterHorizontally)
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Comments", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            if (state.total() > 0) {
                                Spacer(Modifier.width(6.dp))
                                Text(state.total().toString(), color = CMuted, fontSize = 14.sp)
                            }
                        }
                        Box(
                            Modifier.size(30.dp).clip(CircleShape).background(CChip)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClose() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Close, "Close", tint = CSoft, modifier = Modifier.size(16.dp))
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(Color(0x1AFFFFFF)))
                    val kbOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                    BannerAd(Modifier.padding(vertical = if (kbOpen) 0.dp else 6.dp), visible = !kbOpen)

                    if (state.items.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No comments yet. Be the first.", color = CMuted, fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(Modifier.weight(1f), state = listState) {
                            itemsIndexed(state.items) { i, c ->
                                Column {
                                    CStagger(i, settled) { CItem(c, false, jobId, { reportTarget = c }, { deleteTarget = c }) { replyTo = c; replyUid = c.uid } }
                                    if (c.replies.isNotEmpty()) {
                                        Row(
                                            Modifier.padding(start = 60.dp, bottom = 4.dp)
                                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { c.open = !c.open }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(Modifier.width(24.dp).height(1.dp).background(CLine))
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                if (c.open) "Hide replies" else "View ${c.replies.size} " + (if (c.replies.size > 1) "replies" else "reply"),
                                                color = CMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium
                                            )
                                        }
                                        AnimatedVisibility(
                                            visible = c.open,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Column { c.replies.forEach { r -> CItem(r, true, jobId, { reportTarget = r }, { deleteTarget = r }) { replyTo = c; replyUid = r.uid } } }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val rt = replyTo
                    run {
                        val at = text.lastIndexOf('@')
                        val q = if (at >= 0 && (at == 0 || text[at - 1].isWhitespace())) text.substring(at + 1) else null
                        val sug = if (q == null || q.length > 20) emptyList() else follows.filter { it.second.startsWith(q, true) }
                        if (sug.isNotEmpty()) {
                            Column(Modifier.fillMaxWidth().heightIn(max = 200.dp).verticalScroll(rememberScrollState()).background(Color(0xFF111111))) {
                                sug.forEach { f ->
                                    Text(f.second, color = Color.White, fontSize = 15.sp, modifier = Modifier.fillMaxWidth().clickable { text = text.substring(0, at) + f.second + " "; mentions[f.second] = f.first }.padding(horizontal = 16.dp, vertical = 10.dp))
                                }
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(Color(0x1AFFFFFF)))
                    Row(
                        Modifier.fillMaxWidth().graphicsLayer { translationX = shakeX.value }.then(if (badFlash) Modifier.background(Color(0x33FF3B30)) else Modifier).padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        run { val myInfo by rememberProfile(JobSocial.uid() ?: ""); CAvatar(myInfo?.nick?.takeIf { it.isNotBlank() } ?: "You", 32, myInfo?.photo) }
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = text, onValueChange = { text = it },
                            modifier = Modifier.weight(1f).focusRequester(replyFocus),
                            visualTransformation = androidx.compose.ui.text.input.VisualTransformation { tx -> val sb = androidx.compose.ui.text.AnnotatedString.Builder(tx.text); mentions.keys.forEach { n -> var i = tx.text.indexOf(n); while (n.isNotEmpty() && i >= 0) { sb.addStyle(androidx.compose.ui.text.SpanStyle(color = CBlue), i, i + n.length); i = tx.text.indexOf(n, i + n.length) } }; androidx.compose.ui.text.input.TransformedText(sb.toAnnotatedString(), androidx.compose.ui.text.input.OffsetMapping.Identity) },
                            textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                            cursorBrush = SolidColor(CBlue),
                            maxLines = 4,
                            decorationBox = { inner ->
                                Box(Modifier.padding(vertical = 10.dp)) {
                                    if (text.isEmpty()) {
                                        Text(
                                            if (rt != null) "Reply to ${rt.name}..." else "Add a comment...",
                                            color = CMuted, fontSize = 15.sp
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(CBlue)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { send() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Send, "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
