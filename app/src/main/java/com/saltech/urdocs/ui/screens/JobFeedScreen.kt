package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Delete

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.outlined.ChevronRight
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.google.firebase.firestore.Query

internal const val JOB_ADMIN_EMAIL = "edisondayags@gmail.com"

internal fun isJobAdmin(): Boolean =
    FirebaseAuth.getInstance().currentUser?.email.equals(JOB_ADMIN_EMAIL, ignoreCase = true)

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
    val contact: String, val body: String, val bg: Int, val daysLeft: Int, val ownerUid: String = ""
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
                JobPost(
                    id = d.id,
                    title = title,
                    nick = d.getString("nick") ?: d.getString("company") ?: "",
                    loc = d.getString("locationLabel") ?: d.getString("location") ?: "",
                    contact = d.getString("contact") ?: d.getString("applyUrl") ?: "",
                    body = d.getString("body") ?: d.getString("description") ?: "",
                    bg = (d.getLong("bg") ?: 0L).toInt(),
                    ownerUid = d.getString("ownerUid") ?: "",
                    daysLeft = (((exp - now) / 86400000L).toInt() + 1).coerceAtLeast(1)
                )
            }
            onDone(list)
        }
        .addOnFailureListener { onDone(null) }
}

internal fun jobOpenUrl(ctx: Context, url: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        Toast.makeText(ctx, "Hindi mabuksan ang link luv", Toast.LENGTH_SHORT).show()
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
        Toast.makeText(ctx, if (t.isBlank()) "Walang contact luv" else t, Toast.LENGTH_LONG).show()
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
        putExtra(Intent.EXTRA_TEXT, "${p.title} - ${p.loc}\n${p.body}\n\nvia UR JobRes")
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
private fun FeedAction(icon: ImageVector, label: String, tint: Color = Color(0xFF3D8BFF), scale: Float = 1f, index: Int = 0, onClick: () -> Unit) {
    val pump by rememberInfiniteTransition(label = "pump").animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1400
                1f at 0
                1.22f at 250
                0.96f at 420
                1f at 630
                1f at 1400
            },
            initialStartOffset = StartOffset(index * 180)
        ),
        label = "pumpScale"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer { scaleX = pump; scaleY = pump }
            .width(84.dp).clip(CircleShape).clickable { onClick() }.padding(vertical = 8.dp)
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(32.dp).graphicsLayer(scaleX = scale, scaleY = scale))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun JobCard(p: JobPost, onCreate: () -> Unit, onDeleted: (String) -> Unit) {
    val ctx = LocalContext.current
    val myUid = FirebaseAuth.getInstance().currentUser?.uid
    val isOwner = !myUid.isNullOrBlank() && myUid == p.ownerUid
    var liked by remember { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    val cs = remember { JobCommentsState() }
    var likeCount by remember { mutableStateOf(0) }
    var shareCount by remember { mutableStateOf(0) }
    LaunchedEffect(p.id) {
        JobSocial.loadLikes(p.id) { n, mine -> likeCount = n; liked = mine }
        JobSocial.loadComments(p.id) { cs.setAll(it) }
        JobSocial.loadShares(p.id) { shareCount = it }
    }
    val heartScale by animateFloatAsState(if (liked) 1.25f else 1f, spring(dampingRatio = 0.35f), label = "heart")
    val colors = JobBgColors[p.bg.coerceIn(0, JobBgColors.lastIndex)]
    val body = remember(p.body) { jobLinkify(p.body) }
    val fx = rememberInfiniteTransition(label = "feedFx")
    val glowA by fx.animateFloat(initialValue = 0.4f, targetValue = 0.4f, animationSpec = infiniteRepeatable(keyframes { durationMillis = 4000; 0.4f at 0; 1f at 2000; 0.4f at 4000 }), label = "glowA")
    val cardA by fx.animateFloat(initialValue = 0.4f, targetValue = 0.4f, animationSpec = infiniteRepeatable(keyframes { durationMillis = 2400; 0.4f at 0; 1f at 1200; 0.4f at 2400 }), label = "cardA")
    val nudge by fx.animateFloat(initialValue = 0f, targetValue = 0f, animationSpec = infiniteRepeatable(keyframes { durationMillis = 1200; 0f at 0; 5f at 600; 0f at 1200 }), label = "nudge")
    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = glowA }.background(Brush.radialGradient(listOf(Color(0x661A5CFF), Color.Transparent), center = Offset(0f, 0f), radius = 900f)))
        if (p.nick.isNotBlank()) {
            Column(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(p.nick, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.width(48.dp).height(1.dp).background(Color.White))
                    Icon(Icons.Filled.Favorite, null, tint = Color(0xFF3D8BFF), modifier = Modifier.size(16.dp))
                    Box(Modifier.width(48.dp).height(1.dp).background(Color.White))
                }
            }
        }
        ClickableText(
            text = body,
            style = TextStyle(
                color = Color.White, fontSize = 20.sp, lineHeight = 28.sp,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center
            ),
            modifier = Modifier.align(Alignment.Center).padding(start = 96.dp, end = 96.dp),
            onClick = { off ->
                body.getStringAnnotations("URL", off, off).firstOrNull()?.let { jobOpenUrl(ctx, it.item) }
            }
        )
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF2F6BFF))
                    .clickable { onCreate() }.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Post", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            FeedAction(Icons.Filled.Favorite, if (likeCount > 0) "$likeCount" else "Like", if (liked) Color(0xFFD9955F) else Color(0xFF3D8BFF), heartScale, 0) {
                if (JobSocial.uid() == null) {
                    Toast.makeText(ctx, "Mag-login ka muna luv", Toast.LENGTH_SHORT).show()
                } else {
                    liked = !liked
                    likeCount = (likeCount + (if (liked) 1 else -1)).coerceAtLeast(0)
                    JobSocial.setLike(p.id, p.ownerUid, p.title, liked)
                }
            }
            FeedAction(Icons.Filled.ChatBubble, if (cs.total() > 0) "${cs.total()}" else "Comment", index = 1) { showComments = true }
            if (showComments) JobCommentSheet(cs, p.id, p.ownerUid, p.title) { showComments = false }
            FeedAction(Icons.Filled.Share, if (shareCount > 0) "$shareCount" else "Share", index = 2) {
                jobShare(ctx, p)
                JobSocial.addShare(p.id) { JobSocial.loadShares(p.id) { shareCount = it } }
                JobSocial.sendNotif(p.ownerUid, "share", p.id, "shared your post: ${p.title}")
            }
            FeedAction(Icons.Filled.Phone, "Contact", index = 3) {
                jobOpenContact(ctx, p.contact)
                JobSocial.sendNotif(p.ownerUid, "contact", p.id, "contacted you about: ${p.title}")
            }
            if (isOwner) {
                Box(Modifier.width(60.dp).height(1.dp).background(Color(0x80FFFFFF)))
                FeedAction(Icons.Filled.Delete, "Delete", index = 4) {
                    FirebaseFirestore.getInstance().collection("jobs").document(p.id).delete()
                        .addOnSuccessListener {
                            Toast.makeText(ctx, "Nabura na luv", Toast.LENGTH_SHORT).show()
                            onDeleted(p.id)
                        }
                        .addOnFailureListener {
                            Toast.makeText(ctx, "Hindi nabura: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).padding(start = 12.dp, end = 12.dp, bottom = 96.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp)).background(Color(0xFF06122C))
                .border(1.dp, Color(0xFF1D4FC4).copy(alpha = cardA), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF1A5CFF)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.WorkOutline, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (p.loc.isBlank()) p.title else "${p.title} \u2022 ${p.loc}", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Expires in ${p.daysLeft} days", color = Color(0xFF8FA3CC), fontSize = 12.sp)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = Color(0xFF8FA3CC), modifier = Modifier.size(22.dp).offset(x = nudge.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun JobFeedScreen(onBack: () -> Unit, onCreate: () -> Unit, onChat: () -> Unit, onPost: () -> Unit, onInbox: () -> Unit, onProfile: () -> Unit = {}) {
    BackHandler { onBack() }
    var posts by remember { mutableStateOf<List<JobPost>?>(null) }
    var failed by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val pager = rememberPagerState(pageCount = { posts?.size ?: 0 })
    LaunchedEffect(Unit) {
        loadJobPosts { r -> if (r == null) failed = true else posts = r }
    }
    val list = posts
    LaunchedEffect(posts, failed) {
        val target = JobSocial.pendingJobId ?: return@LaunchedEffect
        val l = posts
        if (l == null && !failed) return@LaunchedEffect
        JobSocial.pendingJobId = null
        val idx = l?.indexOfFirst { it.id == target } ?: -1
        if (idx >= 0) pager.scrollToPage(idx)
        else Toast.makeText(ctx, "This post is no longer available", Toast.LENGTH_SHORT).show()
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        if (failed) {
            JobCenterMsg("Walang connection luv. Subukan ulit.")
        } else if (list == null) {
            JobCenterMsg("Loading...")
        } else if (list.isEmpty()) {
            JobCenterMsg("Wala pang posts luv. Balik ka mamaya.")
        } else {
            
            VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                JobCard(list[page], onCreate = onCreate, onDeleted = { id -> posts = posts?.filter { it.id != id } })
            }
        }
        AppBottomBar(selected = "home", transparent = true, onProfile = onProfile, modifier = Modifier.align(Alignment.BottomCenter), onChat = onChat, onPost = onPost, onInbox = onInbox)
    }
}
