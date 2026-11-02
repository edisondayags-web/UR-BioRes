package com.saltech.urdocs.ui.screens

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.drawWithContent
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import com.saltech.urdocs.BuildConfig
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DBlue = Color(0xFF4C8DFF)
private val DBg = Color(0xFF050A16)
private val DText = Color(0xFFE8ECF5)
private val DDim = Color(0xFFA9B4CC)
private val ROW = 32.dp

data class DrawerChat(val id: Long, val title: String)

@Composable
fun HomeDrawerContent(
    email: String?,
    loggedIn: Boolean,
    chats: List<DrawerChat>,
    recents: List<String>,
    isOpen: Boolean = true,
    onNavigate: (String) -> Unit,
    onNewChat: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onUpgrade: () -> Unit,
    onFeedback: () -> Unit = {},
    onDashboard: () -> Unit = {},
    onLogout: () -> Unit
) {
    val pfCtx = androidx.compose.ui.platform.LocalContext.current
    val pfBmpState = androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, isOpen) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val path = pfCtx.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE).also { ProfileSwap.ensureOwner(pfCtx, it) }.getString("photo_path", null)
                if (path != null) {
                    val o = android.graphics.BitmapFactory.Options().apply { inSampleSize = 2 }
                    android.graphics.BitmapFactory.decodeFile(path, o)?.asImageBitmap()
                } else null
            } catch (e: Exception) { null }
        }
    }
    val pfBmp = pfBmpState.value
    val pfLabel = androidx.compose.runtime.remember(isOpen) {
        val pp = pfCtx.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE)
        val nn = pp.getString("nickname", "") ?: ""
        val fn = pp.getString("full_name", "") ?: ""
        if (nn.isNotBlank()) nn else fn
    }
    val shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
    val trace = rememberTrace(isOpen)
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp).traceBorder(trace),
        drawerShape = shape,
        drawerContainerColor = DBg,
        drawerTonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(DBg, Color(0xFF07122B))))
        ) {
            val enterProfile = rememberEnter(isOpen, 0)
            val enterChats = rememberEnter(isOpen, 9)
            val enterLogin = rememberEnter(isOpen, 10)
            val enterCard = rememberEnter(isOpen, 11)
            val enterFooter = rememberEnter(isOpen, 12)
            // ---- Profile (fixed) ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .enter(enterProfile)
                    .clickable { onNavigate("my_profile") }
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShineAvatarBox(isOpen) {
                    if (pfBmp != null) {
                        androidx.compose.foundation.Image(bitmap = pfBmp, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.size(50.dp))
                    } else {
                        Icon(Icons.Outlined.Person, null, tint = DDim, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("𝐏𝐑𝐎𝐅𝐈𝐋𝐄 ✦", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        if (pfLabel.isNotBlank()) pfLabel else if (email.isNullOrBlank()) "Guess" else email,
                        color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                Modifier.enter(enterProfile).fillMaxWidth().height(1.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, DBlue, Color.Transparent)))
            )
            Spacer(Modifier.height(6.dp))

            // ---- Menu (fixed, hindi scroll) ----
            val draftsCtx = androidx.compose.ui.platform.LocalContext.current
            DrawerItem(Icons.Outlined.Settings, "SETTINGS", large = true, index = 1, isOpen = isOpen) { onNavigate("settings") }
            DrawerItem(Icons.Outlined.Description, "RESUME", index = 2, isOpen = isOpen) { onNavigate("resume") }
            DrawerItem(Icons.Outlined.Badge, "BIODATA", index = 3, isOpen = isOpen) { onNavigate("biodata") }
            DrawerItem(Icons.Outlined.Mail, "LETTERS", index = 4, isOpen = isOpen) { onNavigate("letters") }
            DrawerItem(Icons.Outlined.Mic, "INTERVIEW", index = 5, isOpen = isOpen) { onNavigate("interview") }
            DrawerItem(Icons.Outlined.AutoAwesome, "AUTO APPLY FOR WORK", index = 7, isOpen = isOpen) { android.widget.Toast.makeText(pfCtx, "Coming soon luv \uD83E\uDE75 Stay tuned!", android.widget.Toast.LENGTH_SHORT).show() }
            DrawerItem(Icons.Outlined.Campaign, "POST A JOB HERE", index = 8, isOpen = isOpen) { onNavigate("postjob") }
            

            Spacer(Modifier.height(6.dp))

            // ---- YOUR CHATS (auto-shrink, max 4 rows, scroll sa loob lang) ----
            Column(Modifier.weight(1f).enter(enterChats)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "RECENTS", color = Color.White, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 3.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        modifier = Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(Color.White).clickable { onNewChat() }.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Outlined.Add, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New chat", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
                if (chats.isEmpty()) {
                    Text("No chat yet luv", color = DDim.copy(alpha = 0.6f), fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                } else {
                    LazyColumn(Modifier.weight(1f)) {
                        items(chats, key = { it.id }) { chat ->
                            Row(
                                modifier = Modifier.fillMaxWidth().height(ROW)
                                    .clickable { onOpenChat(chat.id) }
                                    .padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.ChatBubbleOutline, null, tint = DBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(14.dp))
                                Text(chat.title, color = DText, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // ---- Log in / Log out (maliit na text) ----
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .enter(enterLogin)
                    .clickable { if (loggedIn) onLogout() else onNavigate("login") }
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = DDim, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (loggedIn) "Log Out" else "Log in", color = DDim, fontSize = 11.sp)
            }

            // ---- Upgrade (fixed, may umiikot na scan line) ----
            ScanBorderCard(isOpen = isOpen, enter = enterCard, onClick = onUpgrade) {
                Box(
                    Modifier.size(36.dp).border(1.5.dp, DBlue, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Outlined.Star, null, tint = DBlue, modifier = Modifier.size(24.dp)) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Upgrade to Pro", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Unlock templates like resume ✦ biodata ✦ letter ✦ etc",
                        color = Color.White, fontSize = 10.sp, lineHeight = 13.sp)
                }
            }

            // ---- Footer: Terms / Privacy / Restore, version, developer ----
            Column(
                modifier = Modifier.fillMaxWidth().enter(enterFooter).padding(top = 8.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (email.equals(AdminConfig.EMAIL, ignoreCase = true)) {
                    androidx.compose.material3.TextButton(onClick = { onDashboard() }) {
                        Text("Admin Dashboard", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private typealias EnterAnim = Animatable<Float, androidx.compose.animation.core.AnimationVector1D>

@Composable
private fun rememberEnter(isOpen: Boolean, order: Int): EnterAnim {
    val p = remember { Animatable(0f) }
    LaunchedEffect(isOpen) {
        if (isOpen) {
            if (p.value > 0f) p.snapTo(0f)
            delay(80L + order * 40L)
            p.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        } else {
            delay(450L)
            p.snapTo(0f)
        }
    }
    return p
}

@Composable
private fun rememberTrace(isOpen: Boolean): EnterAnim {
    val t = remember { Animatable(0f) }
    LaunchedEffect(isOpen) {
        if (isOpen) {
            if (t.value > 0f) t.snapTo(0f)
            delay(80L)
            t.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
        } else {
            delay(450L)
            t.snapTo(0f)
        }
    }
    return t
}

private fun Modifier.enter(p: EnterAnim): Modifier = this.graphicsLayer {
    val v = p.value
    alpha = v
    translationX = -18.dp.toPx() * (1f - v)
    scaleX = 0.94f + 0.06f * v
    scaleY = 0.94f + 0.06f * v
}

private fun Modifier.traceBorder(trace: EnterAnim): Modifier = this.drawWithContent {
    drawContent()
    val sw = 1.2.dp.toPx()
    val r = 24.dp.toPx()
    val e = sw / 2f
    val w = size.width
    val h = size.height
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(0f, e)
        lineTo(w - r - e, e)
        arcTo(androidx.compose.ui.geometry.Rect(w - 2f * r - e, e, w - e, e + 2f * r), -90f, 90f, false)
        lineTo(w - e, h - r - e)
        arcTo(androidx.compose.ui.geometry.Rect(w - 2f * r - e, h - 2f * r - e, w - e, h - e), 0f, 90f, false)
        lineTo(0f, h - e)
    }
    val tv = trace.value
    val color = DBlue.copy(alpha = 0.6f)
    if (tv >= 0.999f) {
        drawPath(path, color = color, style = Stroke(width = sw))
    } else if (tv > 0f) {
        val pm = androidx.compose.ui.graphics.PathMeasure()
        pm.setPath(path, false)
        val seg = androidx.compose.ui.graphics.Path()
        pm.getSegment(0f, pm.length * tv, seg, true)
        drawPath(seg, color = color, style = Stroke(width = sw))
    }
}

@Composable
private fun DrawerItem(icon: ImageVector, title: String, subtitle: String? = null, large: Boolean = false, index: Int = 0, isOpen: Boolean = true, onClick: () -> Unit) {
    val p = rememberEnter(isOpen, index + 1)
    val pill = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .enter(p)
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(pill)
                .clickable { onClick() }
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = DBlue, modifier = Modifier.size(if (large) 26.dp else 22.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = Color.White, fontSize = if (large) 17.sp else 14.sp, fontWeight = FontWeight.Medium)
                if (subtitle != null) Text(subtitle, color = Color.White, fontSize = if (large) 12.sp else 10.sp)
            }
        }
    }
}

@Composable
private fun ScanBorderCard(isOpen: Boolean, enter: EnterAnim? = null, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val zero = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0f) }
    val inf = if (isOpen) rememberInfiniteTransition(label = "scan") else null
    val angle: androidx.compose.runtime.State<Float> = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "scanAngle"
    ) ?: zero
    val breathe: androidx.compose.runtime.State<Float> = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1300, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "scanBreathe"
    ) ?: zero
    val shimmer: androidx.compose.runtime.State<Float> = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart),
        label = "scanShimmer"
    ) ?: zero
    val outer = RoundedCornerShape(14.dp)
    val inner = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .then(if (enter != null) Modifier.enter(enter) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(outer)
            .drawWithCache {
                val c = Offset(size.width / 2f, size.height / 2f)
                val radius = kotlin.math.hypot(size.width, size.height) / 2f
                val base = Color(0xFF12306B)
                val brush = Brush.sweepGradient(
                    0f to base,
                    0.30f to base,
                    0.62f to DBlue.copy(alpha = 0.45f),
                    0.88f to DBlue,
                    0.97f to Color(0xFFBFD9FF),
                    0.99f to Color(0xFFEAF2FF),
                    1f to base,
                    center = c
                )
                onDrawBehind {
                    rotate(angle.value, pivot = c) {
                        drawCircle(brush = brush, radius = radius, center = c)
                    }
                    drawRect(DBlue.copy(alpha = breathe.value * 0.22f))
                }
            }
            .padding(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(inner)
                .background(Brush.horizontalGradient(listOf(Color(0xFF0B1B44), Color(0xFF07122B))))
                .drawWithContent {
                    drawContent()
                    val t = (shimmer.value / 0.62f).coerceIn(0f, 1f)
                    if (shimmer.value > 0f && t < 1f) {
                        val e = t * t * (3f - 2f * t)
                        val bw = size.width * 0.45f
                        val x = -bw + e * (size.width + bw)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent),
                                startX = x,
                                endX = x + bw
                            ),
                            topLeft = Offset(x, 0f),
                            size = androidx.compose.ui.geometry.Size(bw, size.height)
                        )
                    }
                }
                .clickable { onClick() }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}


@Composable
private fun ShineAvatarBox(isOpen: Boolean, content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    val zero = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0f) }
    val inf = if (isOpen) rememberInfiniteTransition(label = "avShine") else null
    val angle: androidx.compose.runtime.State<Float> = inf?.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
        label = "avAngle"
    ) ?: zero
    val glow: androidx.compose.runtime.State<Float> = inf?.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1100, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "avGlow"
    ) ?: zero
    val glint: androidx.compose.runtime.State<Float> = inf?.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "avGlint"
    ) ?: zero
    val ripple: androidx.compose.runtime.State<Float> = inf?.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "avRipple"
    ) ?: zero
    Box(
        modifier = Modifier
            .size(50.dp)
            .drawBehind {
                if (ripple.value > 0f) {
                    for (ph in listOf(ripple.value, (ripple.value + 0.5f) % 1f)) {
                        drawCircle(
                            color = DBlue.copy(alpha = (1f - ph) * 0.55f),
                            radius = size.minDimension / 2f * (1f + ph * 0.4f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }
            .clip(CircleShape)
            .drawWithCache {
                val c = Offset(size.width / 2f, size.height / 2f)
                val base = Color(0xFF12306B)
                val brush = Brush.sweepGradient(
                    0f to base,
                    0.30f to base,
                    0.62f to DBlue.copy(alpha = 0.45f),
                    0.88f to DBlue,
                    0.97f to Color(0xFFBFD9FF),
                    0.99f to Color(0xFFEAF2FF),
                    1f to base,
                    center = c
                )
                onDrawBehind {
                    rotate(angle.value, pivot = c) {
                        drawCircle(brush = brush, radius = size.minDimension / 2f, center = c)
                    }
                    drawCircle(DBlue.copy(alpha = glow.value * 0.3f), radius = size.minDimension / 2f)
                }
            }
            .padding(2.5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(DBg)
                .drawWithContent {
                    drawContent()
                    val t = (glint.value / 0.55f).coerceIn(0f, 1f)
                    if (glint.value > 0f && t < 1f) {
                        val e = t * t * (3f - 2f * t)
                        val bw = size.width * 0.4f
                        val x = -bw + e * (size.width + bw)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.5f), Color.Transparent),
                                startX = x,
                                endX = x + bw
                            ),
                            topLeft = Offset(x, 0f),
                            size = androidx.compose.ui.geometry.Size(bw, size.height)
                        )
                    }
                },
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
