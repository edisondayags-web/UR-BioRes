package com.saltech.urdocs.ui.screens

import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.zIndex
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.delay
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

private val PfBlue = Color(0xFF3D8BFF)
private val PfMuted = Color(0xFF8FA3CC)
private val PfCard = Color(0xFF06122C)
private val PfLine = Color(0xFF14336E)

@Composable
private fun PfStag(i: Int, content: @Composable () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(i * 90L)
        a.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }
    Box(Modifier.graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 40f }) { content() }
}

@Composable
private fun PfStat(label: String, value: Int, modifier: Modifier) {
    val v by animateIntAsState(value, tween(900), label = "stat")
    Column(modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(v.toString(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Text(label, color = PfMuted, fontSize = 11.sp)
    }
}

@Composable
internal fun PfPostCard(p: JobPost, badge: Boolean = false, gold: Boolean = false, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().height(138.dp)
            .clip(RoundedCornerShape(14.dp)).background(Brush.verticalGradient(colorStops = arrayOf(0f to Color(0x142F6BFF), 0.5f to Color(0x142F6BFF), 1f to Color(0x992F6BFF))))
            .clickable { onClick() }.padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) { Text(p.title, color = PfBlue, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)); if (badge) VerifiedBadge(12.dp, gold = gold) }
        Text(
            p.body, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            maxLines = 4, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(p.loc, color = PfMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(if (p.daysLeft <= 0) "Expired" else "${p.daysLeft}d left", color = PfMuted, fontSize = 10.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyProfileScreen(
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onEditInfo: () -> Unit,
    onOpenPost: (String) -> Unit = {},
    onSettings: () -> Unit,
    onCreate: () -> Unit,
    onChat: () -> Unit,
    onPost: () -> Unit,
    onInbox: () -> Unit
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("ur_profile", Context.MODE_PRIVATE) }
    remember(FirebaseAuth.getInstance().currentUser?.uid) { ProfileSwap.ensureOwner(ctx, prefs) }
    var user by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    val loggedIn = user != null && user?.isAnonymous == false
    val uid = user?.uid

    var bio by remember { mutableStateOf("") }
    var posts by remember { mutableStateOf<List<JobPost>?>(null) }
    var likes by remember { mutableStateOf(0) }
    var comments by remember { mutableStateOf(0) }
    var followers by remember { mutableStateOf(0) }
    var followingCount by remember { mutableStateOf(0) }
    var viewsCount by remember { mutableStateOf(0) }
    var fListSub by remember { mutableStateOf<String?>(null) }
    var viewIndex by remember { mutableStateOf(-1) }
    var tab by remember { mutableStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var photoVersion by remember { mutableStateOf(0) }
    var coverVersion by remember { mutableStateOf(0) }
    var showBadge by remember { mutableStateOf(false) }
    var showPref by remember { mutableStateOf(false) }
    var showDash by remember { mutableStateOf(false) }
    var photoMenu by remember { mutableStateOf(false) }
    var coverMenu by remember { mutableStateOf(false) }
    if (showDash) DashboardDialog(onDismiss = { showDash = false })

    val fx = rememberInfiniteTransition(label = "pf")
    val glowA by fx.animateFloat(0.3f, 1f, infiniteRepeatable(tween(2500), RepeatMode.Reverse), label = "glow")

    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val input = ctx.contentResolver.openInputStream(uri)
                val bmp = android.graphics.BitmapFactory.decodeStream(input)
                input?.close()
                if (bmp != null) {
                    val scale = minOf(1f, 512f / maxOf(bmp.width, bmp.height))
                    val out = if (scale < 1f) android.graphics.Bitmap.createScaledBitmap(
                        bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true
                    ) else bmp
                    val f = java.io.File(ctx.filesDir, "profile_photo.jpg")
                    java.io.FileOutputStream(f).use { out.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, it) }
                    prefs.edit().putString("photo_path", f.absolutePath).apply()
                    photoVersion += 1
                    JobSocial.syncMyProfile(prefs)
                }
            } catch (e: Exception) {
            }
        }
    }
    val photoBitmap = remember(photoVersion) {
        prefs.getString("photo_path", null)?.let { path ->
            try { android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap() } catch (e: Exception) { null }
        }
    }

    val coverLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val o1 = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                ctx.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, o1) }
                var ss = 1
                while (o1.outWidth / ss > 2200 || o1.outHeight / ss > 2200) ss *= 2
                val o2 = android.graphics.BitmapFactory.Options().apply { inSampleSize = ss }
                val bmp = ctx.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, o2) }
                if (bmp != null) {
                    val scale = minOf(1f, 1080f / maxOf(bmp.width, bmp.height))
                    val out = if (scale < 1f) android.graphics.Bitmap.createScaledBitmap(
                        bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true
                    ) else bmp
                    val f = java.io.File(ctx.filesDir, "profile_cover.jpg")
                    java.io.FileOutputStream(f).use { out.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, it) }
                    prefs.edit().putString("cover_path", f.absolutePath).apply()
                    JobSocial.syncMyProfile(prefs)
                    coverVersion += 1
                }
            } catch (e: Exception) {
            }
        }
    }
    val coverBitmap = remember(coverVersion) {
        prefs.getString("cover_path", null)?.let { path ->
            try { android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap() } catch (e: Exception) { null }
        }
    }

    var restoring by remember { mutableStateOf(false) }
    LaunchedEffect(uid, loggedIn) {
        if (uid != null && loggedIn) {
            restoring = true
            JobSocial.restoreProfile(ctx) {
                photoVersion += 1
                coverVersion += 1
                restoring = false
            }
        }
    }
    if (restoring) androidx.compose.ui.window.Popup(alignment = Alignment.TopCenter) {
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.padding(top = 24.dp).size(28.dp),
            color = Color.White,
            strokeWidth = 3.dp
        )
    }

    var myBadge by remember { mutableStateOf(false) }
    LaunchedEffect(uid) {
        if (uid != null) com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { myBadge = BadgeUtil.on(it) }
    }
    var refreshTick by remember { mutableStateOf(0) }
    LaunchedEffect(uid, loggedIn, refreshTick) {
        if (uid == null || !loggedIn) { posts = emptyList(); return@LaunchedEffect }
        likes = 0
        comments = 0
        val db = FirebaseFirestore.getInstance()
        JobSocial.syncMyProfile(prefs)
        db.collection("users").document(uid).get().addOnSuccessListener {
            bio = it.getString("bio") ?: ""
            likes += (it.getLong("deletedLikes") ?: 0L).toInt()
            comments += (it.getLong("deletedComments") ?: 0L).toInt()
        }
        db.collection("users").document(uid).collection("followers").get().addOnSuccessListener { followers = it.size() }
        db.collection("users").document(uid).collection("following").get().addOnSuccessListener { followingCount = it.size() }
        db.collection("users").document(uid).get().addOnSuccessListener { viewsCount = (it.getLong("views") ?: 0L).toInt() }
        db.collection("jobs").whereEqualTo("ownerUid", uid).get()
            .addOnSuccessListener { snap ->
                val now = System.currentTimeMillis()
                val rows = snap.documents.mapNotNull { d ->
                    if (d.getBoolean("active") == false) return@mapNotNull null
                    val title = d.getString("title") ?: return@mapNotNull null
                    val exp = d.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
                    exp to JobPost(
                        id = d.id,
                        title = title,
                        nick = d.getString("nick") ?: d.getString("company") ?: "",
                        loc = d.getString("locationLabel") ?: d.getString("location") ?: "",
                        contact = d.getString("contact") ?: d.getString("applyUrl") ?: "",
                        body = d.getString("body") ?: d.getString("description") ?: "",
                        bg = (d.getLong("bg") ?: 0L).toInt(),
                        daysLeft = (((exp - now) / 86400000L).toInt() + 1).coerceAtLeast(0),
                        ownerUid = d.getString("ownerUid") ?: "", imageUrl = d.getString("imageUrl") ?: ""
                    )
                }.sortedByDescending { it.first }.map { it.second }
                posts = rows
                rows.forEach { p ->
                    JobSocial.loadLikes(p.id) { n, _ -> likes += n }
                    JobSocial.loadComments(p.id) { c -> comments += c.size }
                }
            }
            .addOnFailureListener { posts = emptyList() }
    }

    val list = posts ?: emptyList()
    val nickname = prefs.getString("nickname", "")?.takeIf { it.isNotBlank() } ?: JobSocial.myName()
    val username = prefs.getString("username", "")?.trim().orEmpty()
    val gridState = rememberLazyGridState()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val collapse by remember {
        derivedStateOf {
            if (gridState.firstVisibleItemIndex > 0) 1f
            else (gridState.firstVisibleItemScrollOffset / with(density) { 200.dp.toPx() }).coerceIn(0f, 1f)
        }
    }

    val pullThr = with(density) { 80.dp.toPx() }
    var pullPx by remember { mutableStateOf(0f) }
    var pulling by remember { mutableStateOf(false) }
    LaunchedEffect(pulling) { if (pulling) { kotlinx.coroutines.delay(900); pulling = false; pullPx = 0f } }
    val pullConn = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): Offset {
                if (pullPx > 0f && available.y < 0f && !pulling) {
                    val d = maxOf(available.y, -pullPx)
                    pullPx += d
                    return Offset(0f, d)
                }
                return Offset.Zero
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): Offset {
                if (source == androidx.compose.ui.input.nestedscroll.NestedScrollSource.Drag && available.y > 0f && !pulling && gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0) {
                    pullPx = (pullPx + available.y * 0.5f).coerceAtMost(pullThr * 1.5f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                if (!pulling) { if (pullPx >= pullThr) { pulling = true; refreshTick++ } else pullPx = 0f }
                return androidx.compose.ui.unit.Velocity.Zero
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        PullRing({ pullPx }, { pulling }, pullThr, Modifier.align(Alignment.TopCenter).zIndex(10f).padding(top = 48.dp))
        Box(
            Modifier.fillMaxSize().graphicsLayer { alpha = glowA * 0.8f }
                .background(Brush.radialGradient(listOf(Color(0x661A5CFF), Color.Transparent), center = Offset(500f, 0f), radius = 900f))
        )
        if (loggedIn && coverBitmap != null) {
            val coverA = remember(coverVersion) { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(coverVersion) { coverA.animateTo(1f, androidx.compose.animation.core.tween(700)) }
            Box(Modifier.fillMaxWidth().aspectRatio(1f).offset(y = (-72).dp).graphicsLayer { alpha = coverA.value }) {
                Image(bitmap = coverBitmap, contentDescription = null, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(colorStops = arrayOf(0f to Color.Transparent, 0.55f to Color(0x00030A1E), 0.8f to Color(0xB3030A1E), 1f to Color(0xFF030A1E)))
                    )
                )
            }
        }

        if (loggedIn) {
            Box(
                Modifier.fillMaxWidth().height(228.dp).clickable(
                    indication = null,
                    interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { coverMenu = true }
            ) { val coverTap = 0 }
        }
        if (!loggedIn) {
            PremiumWaveBackground(Modifier.fillMaxSize())
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Log in to see your profile", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onLogin,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5CFF), contentColor = Color.White)
                ) { Text("Log in") }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                state = gridState,
                modifier = Modifier.fillMaxSize().nestedScroll(pullConn),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp - 222.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        PfStag(0) {
                            Box(Modifier.size(88.dp)) {
Box(
                                Modifier.size(88.dp)
                                    .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                    .padding(5.dp).clip(CircleShape).background(Color(0xFF0A1D4A))
                                    .clickable { photoMenu = true },
                                contentAlignment = Alignment.Center
                            ) {
                                if (photoBitmap != null) {
                                    Image(bitmap = photoBitmap, contentDescription = "Profile photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Text(nickname.take(2).uppercase(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Box(Modifier.offset(62.dp, 62.dp).size(26.dp).clip(CircleShape).background(Color(0xFF06122C))
                                .border(1.5.dp, Color.White, CircleShape).clickable { photoMenu = true },
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Outlined.CameraAlt, "Profile photo", tint = Color.White, modifier = Modifier.size(14.dp)) }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        PfStag(1) { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { Text(nickname, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium); if (myBadge || user?.email.equals("edisondayags@gmail.com", ignoreCase = true)) VerifiedBadge(22.dp, gold = user?.email.equals("edisondayags@gmail.com", ignoreCase = true)) } }
                        run {
                            Spacer(Modifier.height(2.dp))
                            if (username.isBlank()) SalTechSticker() else Text("@" + username.removePrefix("@"), color = PfMuted, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        PfStag(3) {
                            Column(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().statsGlass().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PfStat("Followers", followers, Modifier.weight(1f).clickable { fListSub = "followers" })
                                    Box(Modifier.width(0.5.dp).height(36.dp).background(PfLine))
                                    PfStat("Following", followingCount, Modifier.weight(1f).clickable { fListSub = "following" })
                                    Box(Modifier.width(0.5.dp).height(36.dp).background(PfLine))
                                    PfStat("Likes", likes, Modifier.weight(1f).clickable { fListSub = "likes" })
                                    Box(Modifier.width(0.5.dp).height(36.dp).background(PfLine))
                                    PfStat("Views", viewsCount, Modifier.weight(1f).clickable { fListSub = "views" })
                                    fListSub?.let { s -> JobSocial.uid()?.let { meId -> FollowListDialog(if (s == "followers") "Followers" else "Following", meId, s) { fListSub = null } } }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (!editing) {
                            PfStag(4) {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Row(
                                        Modifier.clip(RoundedCornerShape(50))
                                            .border(1.dp, Color(0xFF1D4FC4), RoundedCornerShape(50))
                                            .clickable { draft = bio; editing = true }
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(Modifier.size(6.dp).clip(CircleShape).background(PfBlue))
                                        Spacer(Modifier.width(8.dp))
                                        BioText(
                                            if (bio.isBlank()) "Add your bio" else bio,
                                            if (bio.isBlank()) Color(0xFF6F86B3) else Color.White,
                                            onOtherTap = { draft = bio; editing = true }
                                        )
                                    }
                                }
                            }
                        } else PfStag(4) {
                            Column(
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp)).background(PfCard)
                                    .border(1.dp, Color(0xFF1D4FC4), RoundedCornerShape(16.dp))
                                    .clickable(enabled = !editing) { draft = bio; editing = true }
                                    .padding(14.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Bio", color = PfMuted, fontSize = 11.sp)
                                    Icon(Icons.Outlined.Edit, "Edit bio", tint = PfBlue, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.height(4.dp))
                                if (!editing) {
                                    BioText(
                                        if (bio.isBlank()) "Tap here to add your bio" else bio,
                                        if (bio.isBlank()) Color(0xFF6F86B3) else Color.White,
                                        onOtherTap = { draft = bio; editing = true }
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = draft,
                                        onValueChange = { draft = it.take(120) },
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text("Tell people who you are and what you're looking for", color = Color(0xFF6F86B3), fontSize = 13.sp) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                            focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent,
                                            cursorColor = PfBlue
                                        )
                                    )
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("${draft.length}/120", color = PfMuted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                        TextButton(onClick = { editing = false }) { Text("Cancel", color = PfMuted) }
                                        Button(
                                            onClick = {
                                                val me = uid
                                                if (me == null) return@Button
                                                val t = draft.trim()
                                                FirebaseFirestore.getInstance().collection("users").document(me)
                                                    .set(mapOf("bio" to t), SetOptions.merge())
                                                    .addOnSuccessListener { bio = t; editing = false }
                                                    .addOnFailureListener {
                                                        Toast.makeText(ctx, "Couldn't save your bio. Try again.", Toast.LENGTH_SHORT).show()
                                                    }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5CFF), contentColor = Color.White)
                                        ) { Text("Save") }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        PfStag(5) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                listOf("Posts", "Photos", "Videos").forEachIndexed { i, t -> Text(t, color = androidx.compose.animation.animateColorAsState(if (tab == i) Color.Black else PfMuted).value, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(end = 8.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).background(if (tab == i) Color.White else Color.Transparent).clickable { tab = i }.padding(horizontal = 14.dp, vertical = 6.dp)) }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                    }
                }
                if (tab == 2) { item(span = { GridItemSpan(maxLineSpan) }) { AdVideosSection("$uid") } } else if (posts == null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("Loading...", color = PfMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
                    }
                } else if (list.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("No posts yet. Tap Post A Job to create one.", color = PfMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
                    }
                } else {
                    itemsIndexed(list.filter { (tab == 0) == it.imageUrl.isBlank() }, span = { _, p -> GridItemSpan(if (p.imageUrl.isBlank()) 3 else 2) }) { _, p ->
                        val ix = list.indexOf(p); if (tab == 1) JwTile("me", p.id) { PhotoWithViews(p.imageUrl, modifier = Modifier.fillMaxWidth().aspectRatio(0.75f).clip(RoundedCornerShape(8.dp)).clickable { viewIndex = ix }) } else PfStag(if (ix < 6) 6 + ix else 0) { JwTile("me", p.id) { PfPostCard(p, badge = myBadge || user?.email.equals("edisondayags@gmail.com", ignoreCase = true), gold = user?.email.equals("edisondayags@gmail.com", ignoreCase = true)) { viewIndex = ix } } }
                    }
                }
            }
        }

        if (viewIndex < 0) {
            if (showPref) JobPrefPopup { showPref = false }
            if (showBadge) BadgeApplyDialog { showBadge = false }
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().graphicsLayer { alpha = collapse }.background(Color(0xFF030A1E)).statusBarsPadding().height(56.dp))
            if (collapse > 0.02f) {
                Box(
                    Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 10.dp)
                        .graphicsLayer { alpha = collapse; scaleX = 0.6f + 0.4f * collapse; scaleY = 0.6f + 0.4f * collapse }
                        .size(36.dp).border(1.5.dp, Color.White, CircleShape).padding(3.dp).clip(CircleShape).background(Color(0xFF0A1D4A)),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoBitmap != null) {
                        Image(bitmap = photoBitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Text(nickname.take(1).uppercase(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(4.dp)) {
                Box {
                    IconButton(
                        onClick = { menu = true },
                        enabled = true,
                        modifier = Modifier.graphicsLayer { alpha = 1f - collapse }
                    ) { androidx.compose.animation.Crossfade(targetState = menu, label = "hb") { o -> Icon(if (o) Icons.Filled.Close else Icons.Filled.Menu, "Menu", tint = PfMuted) } }
                    if (collapse >= 0.5f) IconButton(
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Check out $nickname's profile on UR JobRes\nhttps://ur-biores-e6db4.web.app/u/$uid")
                            }
                            ctx.startActivity(Intent.createChooser(send, "Share profile").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        },
                        enabled = collapse >= 0.5f,
                        modifier = Modifier.graphicsLayer { alpha = collapse }
                    ) { Icon(Icons.Filled.Share, "Share", tint = PfMuted) }
                }
            }
            InboxFloatMenu(
                Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 52.dp),
                onOpenPost = onOpenPost, onPost = onPost, onProfile = {},
                externalOpen = menu, onExternalClose = { menu = false }, showFab = false,
                extras = listOfNotNull(
                    UrMenuExtra(Icons.Outlined.Edit, "Edit my info") { onEditInfo() },
                    if (isJobAdmin()) UrMenuExtra(Icons.Outlined.AdminPanelSettings, "Admin dashboard") { showDash = true } else null,
                    UrMenuExtra(Icons.Outlined.Verified, if (myBadge) "You're already verified" else "Apply for blue badge") { if (!myBadge) showBadge = true },
                    UrMenuExtra(Icons.Outlined.Work, "Job preference") { showPref = true },
                    UrMenuExtra(Icons.Outlined.Settings, "Settings") { onSettings() },
                    if (loggedIn) UrMenuExtra(Icons.Outlined.PowerSettingsNew, "Log out") {
                        LogoutUi.confirm(ctx) { val fa = FirebaseAuth.getInstance(); fa.signOut(); fa.signInAnonymously(); user = null }
                    } else null
                )
            )
            if (loggedIn && collapse < 0.5f) Box(
                Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 16.dp, top = 13.dp)
                    .graphicsLayer { alpha = 1f - collapse }
                    .size(30.dp).clip(CircleShape).background(Color(0xFF06122C))
                    .border(1.5.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                    .clickable { coverMenu = true },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.CameraAlt, "Cover photo", tint = Color.White, modifier = Modifier.size(16.dp)) }
            if (coverMenu) PfChoiceSheet({ coverMenu = false }, listOfNotNull(
                PfChoice(Icons.Outlined.PhotoLibrary, if (coverBitmap != null) "Change cover" else "Add cover") { coverLauncher.launch("image/*") },
                if (coverBitmap != null) PfChoice(Icons.Outlined.Delete, "Remove cover", true) {
                    prefs.edit().remove("cover_path").apply()
                    JobSocial.syncMyProfile(prefs)
                    java.io.File(ctx.filesDir, "profile_cover.jpg").delete()
                    coverVersion += 1
                } else null
            ))
            if (photoMenu) PfChoiceSheet({ photoMenu = false }, listOfNotNull(
                PfChoice(Icons.Outlined.PhotoLibrary, if (photoBitmap != null) "Change photo" else "Upload photo") { photoLauncher.launch("image/*") },
                if (photoBitmap != null) PfChoice(Icons.Outlined.Delete, "Remove photo", true) {
                    prefs.edit().remove("photo_path").apply()
                    JobSocial.syncMyProfile(prefs)
                    java.io.File(ctx.filesDir, "profile_photo.jpg").delete()
                    photoVersion += 1
                } else null
            ))
            ProfilePostFab(showHints = true, onClick = onCreate, modifier = Modifier.align(Alignment.BottomEnd))
            AppBottomBar(
                selected = "profile",
                modifier = Modifier.align(Alignment.BottomCenter),
                onPost = onPost, onChat = onChat, onHome = onBack, onInbox = onInbox
            )
        }

        if (viewIndex < 0) JwButton("me", list.map { it.id }, gridState) { id -> tab = if (list.first { it.id == id }.imageUrl.isBlank()) 0 else 1 }
        if (viewIndex >= 0 && list.isNotEmpty()) {
            BackHandler { viewIndex = -1 }
            val pager = rememberPagerState(initialPage = viewIndex.coerceIn(0, list.lastIndex), pageCount = { list.size })
            androidx.compose.runtime.LaunchedEffect(pager.currentPage) { list.getOrNull(pager.currentPage)?.let { Jw.last["me"] = it.id } }
            Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
                VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                    JobCard(
                        list[page],
                        onCreate = onCreate,
                        onDeleted = { id -> posts = posts?.filter { it.id != id }; viewIndex = -1 }
                    )
                }
                IconButton(onClick = { viewIndex = -1 }, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(4.dp)) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                }
            }
        }
    }
}

private fun pfSeg(t: Float, a: Float, b: Float): Float = ((t - a) / (b - a)).coerceIn(0f, 1f)

@Composable
private fun PfRing(r: Float, on: Boolean) {
    if (on) {
        Box(
            Modifier.size(64.dp)
                .graphicsLayer { val k = 1f + 0.9f * r; scaleX = k; scaleY = k; alpha = 0.6f * (1f - r) }
                .border(2.dp, Color(0xFF60A5FF), CircleShape)
        )
    }
}

@Composable
private fun ProfilePostFab(showHints: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = remember { Animatable(0f) }
    var hintsOn by remember { mutableStateOf(false) }
    LaunchedEffect(showHints) {
        if (showHints) {
            hintsOn = true
            repeat(3) {
                t.snapTo(0f)
                t.animateTo(1f, tween(6000, easing = LinearEasing))
            }
            hintsOn = false
        } else {
            hintsOn = false
        }
    }
    val bob by rememberInfiniteTransition(label = "pfBob").animateFloat(
        0f, -5f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pfBobV"
    )
    val p = if (hintsOn) t.value else 0f
    val out = 1f - pfSeg(p, 0.68f, 0.80f)
    val labelA = if (hintsOn) pfSeg(p, 0.08f, 0.16f) * out else 0f
    val arrowA = if (hintsOn) pfSeg(p, 0.12f, 0.20f) * out else 0f
    val pump = when {
        p < 0.12f -> 1f
        p < 0.18f -> 1f + 0.18f * pfSeg(p, 0.12f, 0.18f)
        p < 0.24f -> 1.18f - 0.22f * pfSeg(p, 0.18f, 0.24f)
        p < 0.30f -> 0.96f + 0.14f * pfSeg(p, 0.24f, 0.30f)
        p < 0.36f -> 1.10f - 0.10f * pfSeg(p, 0.30f, 0.36f)
        else -> 1f
    }
    val fabA = if (hintsOn) 0.8f + 0.2f * pfSeg(p, 0f, 0.12f) - 0.2f * pfSeg(p, 0.70f, 0.85f) else 1f
    Column(
        modifier.navigationBarsPadding().padding(end = 18.dp, bottom = 70.dp).offset(y = bob.dp),
        horizontalAlignment = Alignment.End
    ) {
        Box(
            Modifier.graphicsLayer { alpha = labelA }
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A1A4A))
                .border(1.dp, Color(0xFF2563EB), RoundedCornerShape(12.dp))
                .chaseBorder(RoundedCornerShape(12.dp), ChasePink, ChaseBlue)
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text("Post a Job", color = Color.White, fontSize = 14.sp)
        }
        Canvas(Modifier.padding(end = 15.dp).size(34.dp, 44.dp).graphicsLayer { alpha = arrowA }) {
            val sx = size.width / 34f
            val path = Path().apply {
                moveTo(8f * sx, 4f * sx)
                cubicTo(22f * sx, 10f * sx, 24f * sx, 22f * sx, 20f * sx, 34f * sx)
                moveTo(12f * sx, 30f * sx)
                lineTo(20f * sx, 36f * sx)
                lineTo(26f * sx, 27f * sx)
            }
            drawPath(path, Color.White, style = Stroke(width = 2.2f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        Box(contentAlignment = Alignment.Center) {
            PfRing(pfSeg(p, 0.18f, 0.50f), hintsOn && p >= 0.18f && p <= 0.50f)
            PfRing(pfSeg(p, 0.33f, 0.65f), hintsOn && p >= 0.33f && p <= 0.65f)
            Box(
                Modifier.size(64.dp)
                    .graphicsLayer { scaleX = pump; scaleY = pump; alpha = fabA }
                    .clip(CircleShape)
                    .background(Color(0xFF2547D9))
                    .border(2.dp, Color(0xFFA855F7), CircleShape)
                    .clickable { onClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.WorkOutline, "Post a Job", tint = Color.White, modifier = Modifier.size(28.dp))
                Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(14.dp))
            }
        }
    }
}


private class PfChoice(val icon: androidx.compose.ui.graphics.vector.ImageVector, val label: String, val danger: Boolean = false, val onClick: () -> Unit)

@Composable
private fun PfChoiceSheet(onDismiss: () -> Unit, items: List<PfChoice>) {
    val none = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().clickable(indication = null, interactionSource = none) { onDismiss() }, contentAlignment = Alignment.BottomCenter) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).background(Color(0xFF0B1330))
                    .clickable(indication = null, interactionSource = none) { }.navigationBarsPadding().padding(vertical = 10.dp)
            ) {
                items.forEach { it ->
                    val col = if (it.danger) Color(0xFFFF6B6B) else Color.White
                    Row(Modifier.fillMaxWidth().clickable { onDismiss(); it.onClick() }.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF14336E)), contentAlignment = Alignment.Center) {
                            Icon(it.icon, null, tint = col, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(it.label, color = col, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
