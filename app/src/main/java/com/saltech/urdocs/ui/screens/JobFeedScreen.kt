package com.saltech.urdocs.ui.screens

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.asImageBitmap

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material.icons.outlined.Reply
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.SolidColor

import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.outlined.ChevronRight
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.ArrowBackIosNew
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.ColumnScope
import kotlinx.coroutines.delay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query

internal const val JOB_ADMIN_EMAIL = "edisondayags@gmail.com"

internal object FeedUi { var clear by mutableStateOf(false) }

internal fun isFounder(): Boolean =
    FirebaseAuth.getInstance().currentUser?.email.equals(JOB_ADMIN_EMAIL, ignoreCase = true)

internal fun isJobAdmin(): Boolean =
    isFounder() || FirebaseAuth.getInstance().currentUser?.email.equals("edisondayaguit@gmail.com", ignoreCase = true)

internal val JobBgColors = listOf(
    listOf(Color(0xFF0A5CFF), Color(0xFF7A5CFF)),
    listOf(Color(0xFFD50032), Color(0xFFFF4DA6)),
    listOf(Color(0xFF8E24AA), Color(0xFFE040FB)),
    listOf(Color(0xFF0B0B0B), Color(0xFF2A2A2A)),
    listOf(Color(0xFFEF6C00), Color(0xFFFFA000)),
    listOf(Color(0xFF00796B), Color(0xFF00ACC1)),
    listOf(Color(0xFF2E7D32), Color(0xFF7CB342))
)

internal data class JobPost(
    val id: String, val title: String, val nick: String, val loc: String,
    val contact: String, val body: String, val bg: Int, val daysLeft: Int, val ownerUid: String = "", val ownerBadge: Boolean = false,
    val likeCount: Int = 0, val commentCount: Int = 0, val shareCount: Int = 0, val postedMs: Long = 0L, val imageUrl: String = "",
    val targetTags: List<String> = emptyList()
)

private fun loadJobPosts(onDone: (List<JobPost>?) -> Unit) {
    FirebaseFirestore.getInstance().collection("jobs")
        .whereGreaterThan("expiresAt", Timestamp.now())
        .orderBy("expiresAt", Query.Direction.DESCENDING)
        .limit(40)
        .get()
        .addOnSuccessListener { snap ->
            val now = System.currentTimeMillis()
            val list = snap.documents.mapNotNull { d ->
                if (d.getBoolean("verified") != true) return@mapNotNull null
                if (d.getBoolean("active") == false) return@mapNotNull null
                val title = d.getString("title") ?: return@mapNotNull null
                val exp = d.getTimestamp("expiresAt")?.toDate()?.time ?: return@mapNotNull null
                if (!FeedRanker.ageOk(d.getLong("ageMin") ?: 18L, d.getLong("ageMax") ?: 65L, d.getString("ownerUid") ?: "")) return@mapNotNull null
                JobPost(
                    id = d.id,
                    title = title,
                    nick = d.getString("nick") ?: d.getString("company") ?: "",
                    loc = d.getString("locationLabel") ?: d.getString("location") ?: "",
                    contact = d.getString("contact") ?: d.getString("applyUrl") ?: "",
                    body = d.getString("body") ?: d.getString("description") ?: "",
                    bg = (d.getLong("bg") ?: 0L).toInt(),
                    ownerUid = d.getString("ownerUid") ?: "", ownerBadge = d.getBoolean("ownerBadge") == true, imageUrl = d.getString("imageUrl") ?: "", targetTags = (d.get("targetTags") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                    daysLeft = (((exp - now) / 86400000L).toInt() + 1).coerceAtLeast(1)
                )
            }
            onDone(list)
        }
        .addOnFailureListener { onDone(null) }
}

internal fun docToPost(d: DocumentSnapshot, now: Long): JobPost? {
    if (d.getBoolean("verified") != true) return null
    if (d.getBoolean("active") == false) return null
    if (HiddenPosts.has(d.id)) return null
    val title = d.getString("title") ?: return null
    val exp = d.getTimestamp("expiresAt")?.toDate()?.time ?: return null
    if (exp < now) return null
    if (!FeedRanker.ageOk(d.getLong("ageMin") ?: 18L, d.getLong("ageMax") ?: 65L, d.getString("ownerUid") ?: "")) return null
    val created = d.getTimestamp("createdAt")?.toDate()?.time ?: (exp - 10L * 86400000L)
    return JobPost(
        id = d.id,
        title = title,
        nick = d.getString("nick") ?: d.getString("company") ?: "",
        loc = d.getString("locationLabel") ?: d.getString("location") ?: "",
        contact = d.getString("contact") ?: d.getString("applyUrl") ?: "",
        body = d.getString("body") ?: d.getString("description") ?: "",
        bg = (d.getLong("bg") ?: 0L).toInt(),
        ownerUid = d.getString("ownerUid") ?: "", ownerBadge = d.getBoolean("ownerBadge") == true, imageUrl = d.getString("imageUrl") ?: "", targetTags = (d.get("targetTags") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
        daysLeft = (((exp - now) / 86400000L).toInt() + 1).coerceAtLeast(1),
        likeCount = (d.getLong("likeCount") ?: 0L).toInt(),
        commentCount = (d.getLong("commentCount") ?: 0L).toInt(),
        shareCount = (d.getLong("shareCount") ?: 0L).toInt(),
        postedMs = created
    )
}

internal object FeedRefreshTrigger { var tick by mutableStateOf(0) }

internal object AutoScroll { var on by mutableStateOf(false) }

internal object HiddenPosts {
    private var set = mutableSetOf<String>()
    private var prefs: android.content.SharedPreferences? = null
    fun init(c: Context) {
        if (prefs == null) {
            prefs = c.getSharedPreferences("hidden_posts", Context.MODE_PRIVATE)
            set = (prefs!!.getStringSet("ids", emptySet()) ?: emptySet()).toMutableSet()
        }
    }
    fun has(id: String) = set.contains(id)
    fun add(id: String) { set.add(id); prefs?.edit()?.putStringSet("ids", HashSet(set))?.apply() }
    fun ids(): List<String> = set.toList()
    fun remove(id: String) { set.remove(id); prefs?.edit()?.putStringSet("ids", HashSet(set))?.apply() }
}

private class JobPage(val posts: List<JobPost>, val last: DocumentSnapshot?, val end: Boolean)

private fun loadJobPage(after: DocumentSnapshot?, onDone: (JobPage?) -> Unit) {
    var q: Query = FirebaseFirestore.getInstance().collection("jobs")
        .whereGreaterThan("expiresAt", Timestamp.now())
        .orderBy("expiresAt", Query.Direction.DESCENDING)
        .limit(FeedRanker.BATCH.toLong())
    if (after != null) q = q.startAfter(after)
    q.get()
        .addOnSuccessListener { snap ->
            val now = System.currentTimeMillis()
            val list = snap.documents.mapNotNull { docToPost(it, now) }
            onDone(JobPage(list, snap.documents.lastOrNull(), snap.size() < FeedRanker.BATCH))
        }
        .addOnFailureListener { onDone(null) }
}

internal fun jobOpenUrl(ctx: Context, url: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        Toast.makeText(ctx, "Couldn't open the link luv", Toast.LENGTH_SHORT).show()
    }
}

private fun jobOpenContact(ctx: Context, c: String) {
    if (c.trim().startsWith("http", true)) { openTab(ctx, c.trim()); return }
    val t = c.trim()
    val intent = when {
        t.startsWith("http", true) -> Intent(Intent.ACTION_VIEW, Uri.parse(t))
        t.startsWith("www.", true) -> Intent(Intent.ACTION_VIEW, Uri.parse("https://$t"))
        t.contains("@") && !t.contains(" ") -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$t"))
        t.any { it.isDigit() } -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + t.filter { it.isDigit() || it == '+' }))
        else -> null
    }
    if (intent == null) {
        Toast.makeText(ctx, if (t.isBlank()) "No contact info luv" else t, Toast.LENGTH_LONG).show()
        return
    }
    try {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        Toast.makeText(ctx, t, Toast.LENGTH_LONG).show()
    }
}

private fun jobShare(ctx: Context, p: JobPost) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "${p.title} - ${p.loc}\n${p.body}\n\nhttps://ur-biores-e6db4.web.app/p/${p.id}")
    }
    ctx.startActivity(Intent.createChooser(send, "Share").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

internal fun jobLinkify(text: String): AnnotatedString = buildAnnotatedString {
    val re = Regex("(https?://\\S+|www\\.\\S+)")
    var last = 0
    for (m in re.findAll(text)) {
        append(text.substring(last, m.range.first))
        val raw = m.value
        val url = raw.trimEnd('.', ',', ')', '!', '?', ';')
        pushStringAnnotation("URL", if (url.startsWith("http", true)) url else "https://$url")
        withStyle(SpanStyle(color = Color(0xFF1A5CFF), background = Color.White, textDecoration = TextDecoration.Underline)) {
            append(url)
        }
        pop()
        append(raw.substring(url.length))
        last = m.range.last + 1
    }
    append(text.substring(last))
}

@Composable
private fun JobCenterMsg(t: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(t, color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FeedAction(icon: ImageVector, label: String, tint: Color = Color.White, scale: Float = 1f, index: Int = 0, outlined: Boolean = false, mirror: Boolean = false, divider: Boolean = false, onClick: () -> Unit) {
    var taps by remember { mutableStateOf(0) }
    val color by androidx.compose.runtime.rememberUpdatedState(tint)
    val pop = remember { androidx.compose.animation.core.Animatable(1f) }
    val shine = remember { androidx.compose.animation.core.Animatable(1f) }
    androidx.compose.runtime.LaunchedEffect(taps) {
        if (taps > 0) {
            if (color != Color.White) launch {
                shine.snapTo(0f)
                shine.animateTo(1f, androidx.compose.animation.core.tween(550, delayMillis = 120))
            }
            pop.snapTo(0.7f)
            pop.animateTo(1.28f, androidx.compose.animation.core.tween(180))
            pop.animateTo(0.92f, androidx.compose.animation.core.tween(130))
            pop.animateTo(1f, androidx.compose.animation.core.tween(140))
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp).clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            indication = null
        ) { taps++; onClick() }.padding(vertical = 0.dp)
    ) {
        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
            val sc = scale * pop.value
            val sx = sc * (if (mirror) -1f else 1f)
            Icon(icon, null, tint = Color.Black.copy(alpha = 0.45f), modifier = Modifier.size(32.dp)
                .offset(y = 1.5.dp).graphicsLayer(scaleX = sx * 1.08f, scaleY = sc * 1.08f))
            Icon(icon, label, tint = tint, modifier = Modifier.size(32.dp)
                .graphicsLayer {
                    scaleX = sx; scaleY = sc
                    compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    if (shine.value < 1f) {
                        val start = size.width * (shine.value * 2.6f - 0.8f)
                        drawRect(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.9f), Color.Transparent),
                                start = androidx.compose.ui.geometry.Offset(start, 0f),
                                end = androidx.compose.ui.geometry.Offset(start + size.width * 0.6f, size.height * 0.4f)
                            ),
                            blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
                        )
                    }
                })
        }
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black, androidx.compose.ui.geometry.Offset(0f, 1f), 6f)))
    }
}

@Composable
internal fun JobCard(p: JobPost, onCreate: () -> Unit, onDeleted: (String) -> Unit, lowBar: Boolean = false, autoScrollOk: Boolean = false) {
    var pEdited by remember(p) { mutableStateOf(p) }
    val p = pEdited
    var showOwner by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var editText by remember { mutableStateOf("") }
    var shownBody by remember(p.id, p.body) { mutableStateOf(p.body) }
    var ownerMenu by remember { mutableStateOf(false) }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var showOpts by remember { mutableStateOf(false) }
    var clearMode by remember { mutableStateOf(false) }
    var zScale by remember(p.id) { mutableStateOf(1f) }
    var zOff by remember(p.id) { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    val zScope = androidx.compose.runtime.rememberCoroutineScope()
    val uiA by androidx.compose.animation.core.animateFloatAsState(if (clearMode || showOpts || zScale > 1.02f) 0f else 1f, androidx.compose.animation.core.tween(250), label = "uiA")
    androidx.compose.runtime.DisposableEffect(clearMode) {
        if (clearMode) FeedUi.clear = true
        onDispose { FeedUi.clear = false }
    }
    if (showOwner) UserProfileFullDialog(p.ownerUid, p.nick.ifBlank { "User" }, onClose = { showOwner = false })
    val ctx = LocalContext.current
    val myUid = FirebaseAuth.getInstance().currentUser?.uid
    val isOwner = !myUid.isNullOrBlank() && myUid == p.ownerUid
    var liked by remember { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    val cs = remember { JobCommentsState() }
    LaunchedEffect(p.id) { if (JobSocial.pendingCommentJobId == p.id) { JobSocial.pendingCommentJobId = null; showComments = true; JobSocial.loadComments(p.id) { cs.setAll(it) } } }
    var likeCount by remember(p.id) { mutableStateOf(p.likeCount) }
    var shareCount by remember(p.id) { mutableStateOf(p.shareCount) }
    LaunchedEffect(p.id) {
        JobSocial.isLiked(p.id) { liked = it }
        
        
    }
    val heartScale by animateFloatAsState(if (liked) 1.25f else 1f, spring(dampingRatio = 0.35f), label = "heart")
    val colors = JobBgColors[p.bg.coerceIn(0, JobBgColors.lastIndex)]
    val body = remember(shownBody) { jobLinkify(shownBody) }
    val bodySize = when { shownBody.length > 300 -> 15.sp; shownBody.length > 140 -> 17.sp; else -> 20.sp }
    val fx = rememberInfiniteTransition(label = "feedFx")
    val glowA = 0.7f
    Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(p.id) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (clearMode) down.consume()
            var longPressed = false
            var tapped = false
            try {
                withTimeout(300L) {
                    while (true) {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: return@withTimeout
                        if (ev.changes.count { it.pressed } > 1) return@withTimeout
                        if (!ch.pressed) { tapped = true; return@withTimeout }
                        if ((ch.position - down.position).getDistance() > viewConfiguration.touchSlop) return@withTimeout
                    }
                }
            } catch (e: PointerEventTimeoutCancellationException) { longPressed = true }
            if (longPressed) {
                if (!editing && !clearMode) { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); showOpts = true }
                do {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                    ev.changes.forEach { it.consume() }
                } while (ev.changes.any { it.pressed })
            } else if (tapped && clearMode) clearMode = false
        }
    }) {
        if (p.imageUrl.isNotBlank()) {
            androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().statusBarsPadding().padding(top = 68.dp, bottom = 140.dp).clipToBounds()) {
                Box(Modifier.fillMaxSize().background(Color.Black))
                coil.compose.AsyncImage(model = p.imageUrl, contentDescription = null, contentScale = FeedZoomFit(feedLiftPx()), modifier = Modifier.fillMaxSize().graphicsLayer { translationY = 0f }
                    .pointerInput(p.id) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            var multi = false
                            do {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                if (ev.changes.count { it.pressed } >= 2) multi = true
                                if (multi && ev.changes.any { it.pressed }) {
                                    val z = ev.calculateZoom()
                                    val pn = ev.calculatePan()
                                    zScale = (zScale * z).coerceIn(1f, 4f)
                                    zOff = if (zScale <= 1f) androidx.compose.ui.geometry.Offset.Zero else zOff + pn
                                    ev.changes.forEach { it.consume() }
                                }
                            } while (ev.changes.any { it.pressed })
                            if (zScale != 1f || zOff != androidx.compose.ui.geometry.Offset.Zero) {
                                val s0 = zScale; val o0 = zOff
                                zScope.launch {
                                    androidx.compose.animation.core.animate(0f, 1f, animationSpec = androidx.compose.animation.core.spring(stiffness = 300f)) { t, _ ->
                                        zScale = s0 + (1f - s0) * t
                                        zOff = o0 * (1f - t)
                                    }
                                }
                            }
                        }
                    }
                    .graphicsLayer { scaleX = zScale; scaleY = zScale; translationX = zOff.x; translationY = zOff.y })
            }
            Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent, Color(0xB3000000)))))
        }
        if (showOpts) PostOptionsSheet(
            showMine = isOwner, canAuto = autoScrollOk, autoOn = AutoScroll.on, canReport = !rememberIsProtected(p.ownerUid),
            onDismiss = { showOpts = false },
            onNotInterested = {
                showOpts = false
                HiddenPosts.add(p.id)
                Toast.makeText(ctx, "Got it. We'll hide this post.", Toast.LENGTH_SHORT).show()
                onDeleted(p.id)
            },
            onReport = {
                showOpts = false
                val u = FirebaseAuth.getInstance().currentUser
                if (u == null || u.isAnonymous) {
                    Toast.makeText(ctx, "Please log in first", Toast.LENGTH_SHORT).show()
                } else {
                    FirebaseFirestore.getInstance().collection("post_reports").document("${p.id}_${u.uid}")
                        .set(hashMapOf("jobId" to p.id, "ownerUid" to p.ownerUid, "reporterUid" to u.uid, "title" to p.title, "createdAt" to Timestamp.now()))
                        .addOnSuccessListener { Toast.makeText(ctx, "Thanks, we'll review this post.", Toast.LENGTH_SHORT).show() }
                        .addOnFailureListener { Toast.makeText(ctx, "You already reported this post, or it failed.", Toast.LENGTH_SHORT).show() }
                }
            },
            onEdit = { showOpts = false; editText = shownBody; editing = true },
            onDelete = {
                showOpts = false
                run { PostStats.keepMine(p.id); FirebaseFirestore.getInstance().collection("jobs").document(p.id).delete() }
                    .addOnSuccessListener { Toast.makeText(ctx, "Deleted luv", Toast.LENGTH_SHORT).show(); onDeleted(p.id) }
                    .addOnFailureListener { Toast.makeText(ctx, "Delete failed: ${it.message}", Toast.LENGTH_LONG).show() }
            },
            onCopy = {
                showOpts = false
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("post", "${p.title} - ${p.loc}\n${p.body}\n\nvia UR JobRes"))
                Toast.makeText(ctx, "Link copied", Toast.LENGTH_SHORT).show()
            },
            onClear = { showOpts = false; clearMode = true },
            onAuto = { AutoScroll.on = !AutoScroll.on; showOpts = false; Toast.makeText(ctx, if (AutoScroll.on) "Auto scroll on" else "Auto scroll off", Toast.LENGTH_SHORT).show() }
        )
        if (p.nick.isNotBlank()) {
            Column(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp).graphicsLayer { alpha = uiA },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(0.86f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) { PingPongText(p.nick, modifier = Modifier.weight(1f, fill = false), fontSize = 22.sp); var nb by remember(p.ownerUid) { mutableStateOf(p.ownerBadge) }; androidx.compose.runtime.LaunchedEffect(p.ownerUid) { if (p.ownerUid.isNotBlank()) com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(p.ownerUid).get().addOnSuccessListener { nb = BadgeUtil.on(it) } }; if (nb) VerifiedBadge(22.dp, gold = rememberIsGold(p.ownerUid)) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.width(48.dp).height(1.dp).background(Color.White))
                    Icon(Icons.Filled.Favorite, null, tint = Color(0xFF3D8BFF), modifier = Modifier.size(16.dp))
                    Box(Modifier.width(48.dp).height(1.dp).background(Color.White))
                }
            }
        }
        if (editing) { EditPostDialog(p, shownBody, { editing = false }) { n, t, l, c, b -> pEdited = pEdited.copy(nick = n, title = t, loc = l.split(" ").joinToString(" ") { w -> w.replaceFirstChar { ch -> ch.uppercase() } }, contact = c, body = b); shownBody = b } }
        if (false && editing) {
            Column(
                Modifier.align(Alignment.Center).padding(start = 70.dp, end = 70.dp, top = 110.dp, bottom = 190.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.material3.OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF3D8BFF), unfocusedBorderColor = Color(0xFF14336E),
                        cursorColor = Color(0xFF3D8BFF)
                    )
                )
                Spacer(Modifier.height(10.dp))
                androidx.compose.material3.Button(
                    onClick = {
                        val t = editText.trim()
                        if (t.isBlank()) {
                            Toast.makeText(ctx, "Post can't be empty", Toast.LENGTH_SHORT).show()
                        } else {
                            FirebaseFirestore.getInstance().collection("jobs").document(p.id).update("body", t)
                                .addOnSuccessListener { shownBody = t; editing = false; Toast.makeText(ctx, "Post updated", Toast.LENGTH_SHORT).show() }
                                .addOnFailureListener { Toast.makeText(ctx, "Couldn't save: ${it.message}", Toast.LENGTH_LONG).show() }
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5CFF), contentColor = Color.White)
                ) { Text("Done") }
            }
        } else if (p.imageUrl.isBlank()) ClickableText(
            text = body,
            style = TextStyle(
                color = Color.White, fontSize = bodySize, lineHeight = bodySize * 1.4f,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center
            ),
            modifier = Modifier.align(Alignment.Center).padding(start = 70.dp, end = 70.dp, top = 110.dp, bottom = 190.dp).verticalScroll(rememberScrollState()),
            onClick = { off ->
                body.getStringAnnotations("URL", off, off).firstOrNull()?.let { jobOpenUrl(ctx, it.item) }
            }
        )
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 2.dp).graphicsLayer { alpha = uiA },
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isOwner && p.ownerUid.isNotBlank()) {
                FeedOwnerAvatar(p.ownerUid, p.nick.ifBlank { "User" })
                Spacer(Modifier.height(8.dp))
            }
            FeedAction(if (liked) Icons.Filled.Favorite else Icons.Filled.Favorite, if (likeCount > 0) "$likeCount" else "Like", if (liked) Color(0xFFFF3040) else Color.White, heartScale, 0) {
                if (JobSocial.uid() == null) {
                    Toast.makeText(ctx, "Please log in with Google first", Toast.LENGTH_SHORT).show()
                } else {
                    liked = !liked
                    likeCount = (likeCount + (if (liked) 1 else -1)).coerceAtLeast(0)
                    JobSocial.setLike(p.id, p.ownerUid, p.title, liked)
                    if (liked) UserActivity.add("liked", p.id, p.title, p.nick) else UserActivity.remove("liked", p.id)
                }
            }
            FeedAction(TikBubble, if (maxOf(p.commentCount, cs.total()) > 0) "${maxOf(p.commentCount, cs.total())}" else "Comment", tint = Color.White, index = 1) { showComments = true; JobSocial.loadComments(p.id) { cs.setAll(it) } }
            if (showComments) JobCommentSheet(cs, p.id, p.ownerUid, p.title) { showComments = false }
            FeedAction(TikShare, if (shareCount > 0) "$shareCount" else "Share", tint = Color.White, index = 2) {
                jobShare(ctx, p)
                if (JobSocial.uid() != null) {
                    JobSocial.addShare(p.id) { JobSocial.shareCountOf(p.id) { shareCount = it } }
                    UserActivity.add("shared", p.id, p.title, p.nick)
                    JobSocial.sendNotif(p.ownerUid, "share", p.id, "shared your post: ${p.title}")
                }
            }
            var fav by remember(p.id) { mutableStateOf(false) }
            androidx.compose.runtime.LaunchedEffect(p.id) { UserActivity.has("favorites", p.id) { fav = it } }
            FeedAction(if (fav) Icons.Filled.Bookmark else Icons.Filled.Bookmark, "Favorite", tint = if (fav) Color(0xFFFFC107) else Color.White, index = 3) {
                if (JobSocial.uid() == null) {
                    Toast.makeText(ctx, "Please log in with Google first", Toast.LENGTH_SHORT).show()
                } else {
                    fav = !fav
                    if (fav) UserActivity.add("favorites", p.id, p.title, p.nick) else UserActivity.remove("favorites", p.id)
                }
            }
            FeedAction(Icons.Filled.Work, "Apply", tint = Color.White, index = 3) {
                jobOpenContact(ctx, p.contact)
                FeedRanker.bump(p.ownerUid, 3)
                JobSocial.sendNotif(p.ownerUid, "contact", p.id, "contacted you about: ${p.title}")
            }
        }
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = 26.dp, end = 84.dp, bottom = if (lowBar) 28.dp else 96.dp).graphicsLayer { alpha = uiA }
        ) {
            val hasImg = p.imageUrl.isNotBlank()
            val sh = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.75f), androidx.compose.ui.geometry.Offset(0f, 2f), 4f))
            val ell = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            Text(p.title, color = Color.White, fontSize = if (hasImg) 15.sp else 17.sp, fontWeight = FontWeight.Bold, style = sh, maxLines = 1, overflow = ell)
            val sub = if (p.loc.isBlank()) p.nick else p.nick + " \u2022 " + p.loc
            if (sub.isNotBlank()) Text(sub, color = Color(0xFFE3E9F7), fontSize = 12.sp, style = sh, maxLines = 1, overflow = ell,
                modifier = Modifier.clickable(enabled = p.ownerUid.isNotBlank()) { showOwner = true })
            if (hasImg && shownBody.isNotBlank()) {
                var more by remember(p.id) { mutableStateOf(false) }
                val short = shownBody.replace("\n", " ").trim().let { if (it.length > 24) it.take(24) + "..." else it }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(short, color = Color(0xFFD0D9EE), fontSize = 12.sp, style = sh, maxLines = 1)
                    Text("See more", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, style = sh,
                        modifier = Modifier.clickable { more = true }.padding(start = 6.dp, top = 4.dp, bottom = 4.dp))
                }
                if (more) {
                    val cx = androidx.compose.ui.platform.LocalContext.current
                    FeedBodySheet(p.title, sub, shownBody, "Expires in ${p.daysLeft} days", onContact = {
                        jobOpenContact(cx, p.contact)
                        FeedRanker.bump(p.ownerUid, 3)
                        JobSocial.sendNotif(p.ownerUid, "contact", p.id, "contacted you about: ${p.title}")
                    }) { more = false }
                }
            }
        }
        Text("Expires in ${p.daysLeft} days", color = Color(0xFFFF4D4D), fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 26.dp, bottom = if (lowBar) 8.dp else 74.dp).graphicsLayer { alpha = uiA })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun JobFeedScreen(onBack: () -> Unit, onCreate: () -> Unit, onChat: () -> Unit, onPost: () -> Unit, onInbox: () -> Unit, onProfile: () -> Unit = {}) {
    rememberSheetBg()
    BackHandler { onBack() }
    var posts by remember { mutableStateOf<List<JobPost>?>(null) }
    var failed by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val pager = rememberPagerState(pageCount = { val n0 = posts?.size ?: 0; if (n0 > 0) n0 + (n0 - 1) / 5 else 0 })
    val pool = remember { mutableListOf<JobPost>() }
    var cursor by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var ended by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var jumpId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(jumpId, posts) {
        val t = jumpId ?: return@LaunchedEffect
        val l = posts ?: return@LaunchedEffect
        val i = l.indexOfFirst { it.id == t }
        if (i >= 0) { pager.scrollToPage(i + i / 5); jumpId = null }
    }
    var busy by remember { mutableStateOf(false) }
    fun reveal() {
        val cur = posts ?: emptyList()
        val next = FeedRanker.pick(pool, cur, FeedRanker.PAGE)
        if (next.isNotEmpty()) posts = cur + next
        else if (posts == null) posts = emptyList()
    }
    fun more() {
        if (busy) return
        if (pool.size >= FeedRanker.PAGE || ended) { reveal(); return }
        busy = true
        loadJobPage(cursor) { r ->
            busy = false
            if (r == null) { if (posts == null) failed = true; return@loadJobPage }
            cursor = r.last ?: cursor
            ended = r.end
            pool.addAll(r.posts)
            if (pool.isEmpty() && !ended) { more(); return@loadJobPage }
            reveal()
        }
    }
    var refreshing by remember { mutableStateOf(false) }
    var pullPx by remember { mutableStateOf(0f) }
    var scrollTop by remember { mutableStateOf(0) }
    val refreshThresholdPx = with(LocalDensity.current) { 80.dp.toPx() }
    fun refresh() {
        if (refreshing) return
        refreshing = true
        pullPx = 0f
        val t0 = System.currentTimeMillis()
        loadJobPage(null) { r ->
            val wait = (300L - (System.currentTimeMillis() - t0)).coerceAtLeast(0L)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                refreshing = false
                if (r == null) {
                    Toast.makeText(ctx, "No connection luv. Try again.", Toast.LENGTH_SHORT).show()
                } else {
                    pool.clear()
                    cursor = r.last
                    ended = r.end
                    busy = false
                    pool.addAll(r.posts)
                    val first = FeedRanker.pick(pool, emptyList(), FeedRanker.PAGE)
                    posts = first
                    failed = false
                    scrollTop += 1
                }
            }, wait)
        }
    }
    val refreshConn = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (pullPx > 0f && available.y < 0f && !refreshing) {
                    val d = maxOf(available.y, -pullPx)
                    pullPx += d
                    return Offset(0f, d)
                }
                return Offset.Zero
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.Drag && available.y > 0f && !refreshing && pager.currentPage == 0) {
                    pullPx = (pullPx + available.y * 0.5f).coerceAtMost(refreshThresholdPx * 1.5f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!refreshing) { if (pullPx >= refreshThresholdPx) refresh() else pullPx = 0f }
                return Velocity.Zero
            }
        }
    }
    var seenTick by remember { mutableStateOf(FeedRefreshTrigger.tick) }
    LaunchedEffect(FeedRefreshTrigger.tick) {
        if (FeedRefreshTrigger.tick != seenTick) { seenTick = FeedRefreshTrigger.tick; refresh() }
    }
    LaunchedEffect(scrollTop) { if (scrollTop > 0) pager.scrollToPage(0) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { AutoScroll.on = false } }
    LaunchedEffect(AutoScroll.on) {
        while (AutoScroll.on) {
            val start = pager.currentPage
            delay(8000)
            if (!AutoScroll.on) break
            if (pager.currentPage != start) continue
            val n = posts?.size ?: 0
            if (pager.currentPage < pager.pageCount - 1) pager.animateScrollToPage(pager.currentPage + 1) else AutoScroll.on = false
        }
    }
    LaunchedEffect(pager.currentPage, posts?.size) {
        if (!isAdPage(pager.currentPage)) posts?.getOrNull(adPostIndex(pager.currentPage))?.id?.let { PostStats.countView(it) }
    }
    LaunchedEffect(pager.currentPage, posts?.size) {
        val n = posts?.size ?: return@LaunchedEffect
        if (n > 0 && n - adPostIndex(pager.currentPage) <= 3) more()
    }
    LaunchedEffect(Unit) {
        FeedRanker.init(ctx.applicationContext); HiddenPosts.init(ctx.applicationContext)
        more()
    }
    val list = posts
    var linkUid by remember { mutableStateOf(JobSocial.pendingProfileUid) }
    LaunchedEffect(Unit) { JobSocial.pendingProfileUid = null }
    linkUid?.let { UserProfileFullDialog(it, "User", onClose = { linkUid = null }) }
    LaunchedEffect(posts, failed) {
        val target = JobSocial.pendingJobId ?: return@LaunchedEffect
        val l = posts
        if (l == null && !failed) return@LaunchedEffect
        JobSocial.pendingJobId = null
        val idx = l?.indexOfFirst { it.id == target } ?: -1
        if (idx >= 0) pager.scrollToPage(idx + idx / 5)
        else FirebaseFirestore.getInstance().collection("jobs").document(target).get()
            .addOnSuccessListener { d ->
                val jp = if (d.exists()) docToPost(d, System.currentTimeMillis()) else null
                if (jp == null) Toast.makeText(ctx, "Sorry, this post is not available.", Toast.LENGTH_SHORT).show()
                else posts = listOf(jp) + (posts ?: emptyList()).filter { it.id != jp.id }
            }
            .addOnFailureListener { Toast.makeText(ctx, "Sorry, this post is not available.", Toast.LENGTH_SHORT).show() }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        if (failed) {
            JobCenterMsg("No connection luv. Please try again.")
        } else if (list == null) {
            JobCenterMsg("Loading...")
        } else if (list.isEmpty()) {
            JobCenterMsg("No posts yet luv. Come back later.")
        } else {
            
            androidx.compose.runtime.LaunchedEffect(pager.currentPage) { AdCache.preload(ctx) }
            VerticalPager(state = pager, modifier = Modifier.fillMaxSize().nestedScroll(refreshConn), flingBehavior = androidx.compose.foundation.pager.PagerDefaults.flingBehavior(state = pager, snapAnimationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioLowBouncy, stiffness = androidx.compose.animation.core.Spring.StiffnessMedium))) { page ->
                if (isAdPage(page)) FeedNativeAd() else JobCard(list[adPostIndex(page)], onCreate = onCreate, onDeleted = { id -> posts = posts?.filter { it.id != id } }, autoScrollOk = true)
            }
        }
        val showPull by remember { androidx.compose.runtime.derivedStateOf { refreshing || pullPx > 0f } }
        if (showPull) {
            Box(
                Modifier.align(Alignment.TopCenter)
                    .padding(top = 48.dp)
                    .offset { IntOffset(0, ((if (refreshing) refreshThresholdPx else pullPx) * 0.5f).toInt()) }
                    .size(40.dp).clip(CircleShape).background(Color(0xFF0B1B3F)),
                contentAlignment = Alignment.Center
            ) {
                if (refreshing) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                else Text("↻", color = Color.White, fontSize = 22.sp, modifier = Modifier.graphicsLayer { rotationZ = (pullPx / refreshThresholdPx).coerceAtMost(1f) * 270f })
            }
        }
        androidx.compose.runtime.LaunchedEffect(SearchTrigger.pending) { if (SearchTrigger.pending) { showSearch = true; SearchTrigger.pending = false } }
        val barA by androidx.compose.animation.core.animateFloatAsState(if (TopViewIntro.active && !TopViewIntro.barOn) 0f else 1f, androidx.compose.animation.core.tween<Float>(700), label = "bar")
        if (!FeedUi.clear) AppBottomBar(selected = "home", transparent = true, onProfile = onProfile, modifier = Modifier.align(Alignment.BottomCenter).graphicsLayer { alpha = barA }, onChat = onChat, onPost = onPost, onInbox = onInbox)
        androidx.compose.animation.AnimatedVisibility(
            visible = showSearch,
            enter = androidx.compose.animation.slideInVertically(androidx.compose.animation.core.tween<androidx.compose.ui.unit.IntOffset>(320)) { it },
            exit = androidx.compose.animation.slideOutVertically(androidx.compose.animation.core.tween<androidx.compose.ui.unit.IntOffset>(250)) { it }
        ) {
            JobSearchOverlay(onClose = { showSearch = false }, onPick = { jp ->
                if (posts?.none { it.id == jp.id } == true) posts = listOf(jp) + (posts ?: emptyList())
                jumpId = jp.id
                showSearch = false
            }, onAskAi = onChat)
        }
    }
}


@Composable
private fun OptGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF141414)), content = content)
}

@Composable
private fun OptRow(icon: ImageVector, label: String, tint: Color = Color.White, trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = tint, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

@Composable
private fun ProOpt(
    icon: ImageVector, label: String, red: Boolean = false, top: Boolean = true,
    trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit
) {
    val tileBg = if (red) Color(0xFF3A1222) else Color(0xFF1A2160)
    val tileFg = if (red) Color(0xFFFF7A7A) else Color(0xFFAAB6FF)
    val txt = if (red) Color(0xFFFF7A7A) else Color(0xFFE9EBFF)
    Column(Modifier.fillMaxWidth()) {
        if (top) Box(Modifier.fillMaxWidth().padding(start = 60.dp).height(0.5.dp).background(Color(0xFF1D2456)))
        Row(
            Modifier.fillMaxWidth().height(54.dp).clickable(onClick = onClick).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tileBg), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = tileFg, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(label, color = txt, fontSize = 15.sp, modifier = Modifier.weight(1f))
            if (trailing != null) trailing()
        }
    }
}

@Composable
private fun PostOptionsSheet(
    showMine: Boolean, canAuto: Boolean, autoOn: Boolean,
    onDismiss: () -> Unit, onNotInterested: () -> Unit, onReport: () -> Unit, onClear: () -> Unit, onAuto: () -> Unit,
    onEdit: () -> Unit = {}, onDelete: () -> Unit = {}, onCopy: (() -> Unit)? = null, canReport: Boolean = true
) {
    val vis = remember { androidx.compose.animation.core.MutableTransitionState(false).apply { targetState = true } }
    androidx.activity.compose.BackHandler(onBack = onDismiss)
    Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onDismiss() }) {
        androidx.compose.animation.AnimatedVisibility(
            visibleState = vis,
            modifier = Modifier.align(Alignment.BottomCenter).padding(start = 14.dp, end = 14.dp, bottom = 74.dp),
            enter = androidx.compose.animation.slideInVertically(
                androidx.compose.animation.core.spring<androidx.compose.ui.unit.IntOffset>(dampingRatio = 0.55f, stiffness = 380f)
            ) { it / 2 } + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween<Float>(160))
        ) {
            Box(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF5B7CFF), Color(0xFFA846FF))))
                    .padding(1.5.dp)
                    .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { }
            ) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF0B0F26)).padding(top = 10.dp, bottom = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.width(40.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF3A4170)))
                    Spacer(Modifier.height(8.dp))
                    if (showMine) ProOpt(Icons.Outlined.Edit, "Edit post", top = false, onClick = onEdit)
                    else ProOpt(Icons.Outlined.VisibilityOff, "Not interested", top = false, onClick = onNotInterested)
                    ProOpt(Icons.Outlined.Fullscreen, "Clear display", onClick = onClear)
                    if (canAuto) ProOpt(Icons.Filled.KeyboardArrowDown, "Auto scroll", trailing = {
                        androidx.compose.material3.Switch(
                            checked = autoOn, onCheckedChange = { onAuto() },
                            colors = androidx.compose.material3.SwitchDefaults.colors(checkedTrackColor = Color(0xFF1A5CFF), checkedThumbColor = Color.White)
                        )
                    }, onClick = onAuto)
                    if (onCopy != null) ProOpt(Icons.Outlined.Link, "Copy link", onClick = onCopy)
                    if (showMine) ProOpt(Icons.Outlined.DeleteOutline, "Delete post", red = true, onClick = onDelete)
                    else if (canReport) ProOpt(Icons.Outlined.Flag, "Report", red = true, onClick = onReport)
                }
            }
        }
    }
}


@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun FeedBodySheet(title: String, sub: String, body: String, expires: String, onContact: () -> Unit = {}, onClose: () -> Unit) {
    val uh = androidx.compose.ui.platform.LocalUriHandler.current
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        val slide = remember { androidx.compose.animation.core.Animatable(1f) }
        androidx.compose.runtime.LaunchedEffect(Unit) {
            androidx.compose.runtime.withFrameNanos { }
            slide.animateTo(0f, androidx.compose.animation.core.tween(220))
        }
        Box(Modifier.fillMaxSize().clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { onClose() }, contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.fillMaxWidth().graphicsLayer { translationY = slide.value * size.height }
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).background(Color.Black)
            .clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { }) {
        FeedSheetBg(Modifier.matchParentSize())
        Box(Modifier.align(Alignment.TopCenter).padding(top = 10.dp).width(36.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF3A3A3A)))
        Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 30.dp)) {
            Column(Modifier.fillMaxWidth().heightIn(max = 340.dp).verticalScroll(rememberScrollState())) {
                Box {
                    Column {
                        Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        if (sub.isNotBlank()) Text(sub, color = Color(0xFF8FA3CC), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box {
                    ClickableText(text = sheetLinkify(body), style = androidx.compose.ui.text.TextStyle(color = Color(0xFFB8C4E0), fontSize = 14.sp, lineHeight = 21.sp), onClick = { off -> sheetLinkify(body).getStringAnnotations("URL", off, off).firstOrNull()?.let { uh.openUri(it.item) } })
                }
            }
            Spacer(Modifier.height(16.dp))
            Box {
                androidx.compose.material3.Button(
                    onClick = onContact,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5CFF), contentColor = Color.White)
                ) { Text("Contact", fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            }
            Box {
                Text(expires, color = Color(0xFFFF4D4D), fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
            }
            Spacer(Modifier.height(28.dp))
        }
        }
    }
    }
}

@Composable
private fun FeedStaggerIn(index: Int, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(60L + index * 40L)
        shown = true
    }
    val a by androidx.compose.animation.core.animateFloatAsState(
        if (shown) 1f else 0f,
        androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "feedStagger"
    )
    Box(Modifier.graphicsLayer { alpha = a; translationY = (1f - a) * 24.dp.toPx() }) { content() }
}


@androidx.compose.runtime.Composable
private fun feedLiftPx(): Float = with(androidx.compose.ui.platform.LocalDensity.current) { 74.dp.toPx() }

private class FeedZoomFit(private val lift: Float) : androidx.compose.ui.layout.ContentScale {
    override fun computeScaleFactor(srcSize: androidx.compose.ui.geometry.Size, dstSize: androidx.compose.ui.geometry.Size): androidx.compose.ui.layout.ScaleFactor {
        val f = androidx.compose.ui.layout.ContentScale.Fit.computeScaleFactor(srcSize, dstSize)
        val h = srcSize.height * f.scaleY * 1.0f
        val ny = ((h - lift) / srcSize.height).coerceAtLeast(f.scaleY)
        return androidx.compose.ui.layout.ScaleFactor(f.scaleX, ny)
    }
}


private var sheetBgCache: androidx.compose.ui.graphics.ImageBitmap? = null

@Composable
private fun rememberSheetBg(): androidx.compose.ui.graphics.ImageBitmap? {
    val res = androidx.compose.ui.platform.LocalContext.current.applicationContext.resources
    var bmp by remember { mutableStateOf(sheetBgCache) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (bmp == null) bmp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val id = com.saltech.urdocs.R.drawable.post_bg
            val o = android.graphics.BitmapFactory.Options().apply { inScaled = false; inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeResource(res, id, o)
            var n = 1
            while (o.outWidth / (n * 2) >= 720) n *= 2
            o.inJustDecodeBounds = false
            o.inSampleSize = n
            android.graphics.BitmapFactory.decodeResource(res, id, o)?.also { it.prepareToDraw() }?.asImageBitmap()
        }.also { sheetBgCache = it }
    }
    return bmp
}

@Composable
private fun FeedSheetBg(modifier: Modifier = Modifier) {
    val bmp = rememberSheetBg()
    if (bmp != null) androidx.compose.foundation.Image(
        bitmap = bmp,
        contentDescription = null,
        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
        modifier = modifier
    )
}

internal fun sheetLinkify(text: String): AnnotatedString = buildAnnotatedString {
    val re = Regex("(https?://\\S+|www\\.\\S+)")
    var last = 0
    for (m in re.findAll(text)) {
        append(text.substring(last, m.range.first))
        val raw = m.value
        val url = raw.trimEnd('.', ',', ')', '!', '?', ';')
        pushStringAnnotation("URL", if (url.startsWith("http", true)) url else "https://$url")
        withStyle(SpanStyle(color = Color(0xFFFF4D4D), textDecoration = TextDecoration.Underline)) { append(url) }
        pop()
        append(raw.substring(url.length))
        last = m.range.last + 1
    }
    append(text.substring(last))
}

@Composable
private fun EpField(label: String, value: String, onChange: (String) -> Unit, minLines: Int = 1) {
    Text(label, color = Color(0xFF8FA3CC), fontSize = 13.sp, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
    androidx.compose.material3.OutlinedTextField(
        value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(), minLines = minLines,
        textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF3D8BFF), unfocusedBorderColor = Color(0xFF1E3A8A),
            cursorColor = Color(0xFF3D8BFF)
        )
    )
}

@Composable
internal fun EditPostDialog(p: JobPost, body0: String, onClose: () -> Unit, onSaved: (String, String, String, String, String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var nick by remember { mutableStateOf(p.nick) }
    var title by remember { mutableStateOf(p.title) }
    var loc by remember { mutableStateOf(p.loc) }
    var contact by remember { mutableStateOf(p.contact) }
    var body by remember { mutableStateOf(body0) }
    var saving by remember { mutableStateOf(false) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(Color(0xFF050B24)).statusBarsPadding().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Edit post", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            EpField("Your name / Company name", nick, { nick = it.take(40) })
            EpField("Job title", title, { title = it.take(100) })
            EpField("Location", loc, { loc = it })
            EpField("Contact", contact, { contact = it.take(120) })
            EpField("Description", body, { body = it.take(2000) }, 6)
            Spacer(Modifier.height(20.dp))
            androidx.compose.material3.Button(
                onClick = {
                    val n = nick.trim(); val t = title.trim(); val l = loc.trim(); val c = contact.trim(); val b = body.trim()
                    if (n.isBlank() || t.isBlank() || b.isBlank()) {
                        Toast.makeText(ctx, "Name, title and description can't be empty", Toast.LENGTH_SHORT).show()
                    } else {
                        val ch = hashMapOf<String, Any>()
                        if (n != p.nick) ch["nick"] = n
                        if (t != p.title) ch["title"] = t
                        if (l.lowercase() != p.loc.trim().lowercase()) ch["location"] = l.lowercase()
                        if (c != p.contact) ch["contact"] = c
                        if (b != body0.trim()) { ch["body"] = b; ch["description"] = b }
                        if (ch.isEmpty()) { onClose() } else {
                            saving = true
                            FirebaseFirestore.getInstance().collection("jobs").document(p.id).update(ch)
                                .addOnSuccessListener { Toast.makeText(ctx, "Post updated", Toast.LENGTH_SHORT).show(); onSaved(n, t, l, c, b); onClose() }
                                .addOnFailureListener { saving = false; Toast.makeText(ctx, "Couldn't save: ${it.message}", Toast.LENGTH_LONG).show() }
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5CFF), contentColor = Color.White)
            ) { Text(if (saving) "Saving..." else "Save", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

private fun tikIcon(d: String): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(d).toNodes(),
            pathFillType = androidx.compose.ui.graphics.PathFillType.EvenOdd,
            fill = androidx.compose.ui.graphics.SolidColor(Color.Black)
        ).build()

private val TikBubble = tikIcon("M12 3C6.5 3 2 6.6 2 11c0 4.2 4 7.6 9 8v3c6-2.5 11-6 11-11 0-4.4-4.5-8-10-8zM5.6 11a1.4 1.4 0 1 0 2.8 0a1.4 1.4 0 1 0-2.8 0zM10.6 11a1.4 1.4 0 1 0 2.8 0a1.4 1.4 0 1 0-2.8 0zM15.6 11a1.4 1.4 0 1 0 2.8 0a1.4 1.4 0 1 0-2.8 0z")

private val TikShare = tikIcon("M13 3l10 8.5L13 20v-5c-6 0-9 2-11 6 0-7 3-12.5 11-13z")
