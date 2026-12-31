package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore

@Composable
internal fun UserProfileFullDialog(uid: String, fallbackName: String, onClose: () -> Unit, onRevoke: (() -> Unit)? = null) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        OtherProfileContent(uid, fallbackName, onClose, onRevoke)
    }
}

@Composable
private fun OpStat(label: String, value: Int, modifier: Modifier) {
    Column(modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
        Text(label, color = Color(0xFF8FA3CC), fontSize = 13.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OtherProfileContent(uid: String, fallbackName: String, onBack: () -> Unit, onRevoke: (() -> Unit)? = null) {
    var ob by remember(uid) { mutableStateOf(false) }
    LaunchedEffect(uid) { com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(uid).get().addOnSuccessListener { ob = BadgeUtil.on(it) } }
    val ctx = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val info by rememberProfile(uid)
    val name = info?.nick?.takeIf { it.isNotBlank() } ?: fallbackName
    val me = remember { JobSocial.uid() }
    val isMe = me != null && me == uid
    var followers by remember { mutableStateOf(0) }
    var followingCount by remember { mutableStateOf(0) }
    var viewsCount by remember { mutableStateOf(0) }
    var fListSub by remember { mutableStateOf<String?>(null) }
    var following by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var likes by remember { mutableStateOf(0) }
    var posts by remember { mutableStateOf<List<Pair<String, Int>>?>(null) }
    var jobs by remember { mutableStateOf<List<JobPost>>(emptyList()) }
    var viewIndex by remember { mutableStateOf(-1) }
    var tab by remember { mutableStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var showReport by remember { mutableStateOf(false) }
    var showHold by remember { mutableStateOf(false) }
    var holdReason by remember { mutableStateOf("") }

    LaunchedEffect(uid) {
        db.collection("users").document(uid).collection("following").get().addOnSuccessListener { followingCount = it.size() }
        db.collection("users").document(uid).get().addOnSuccessListener { viewsCount = (it.getLong("views") ?: 0L).toInt() }
        db.collection("users").document(uid).collection("followers").get()
            .addOnSuccessListener { sn ->
                followers = sn.size()
                following = me != null && sn.documents.any { it.id == me }
            }
        db.collection("jobs").whereEqualTo("ownerUid", uid).limit(30).get()
            .addOnSuccessListener { sn ->
                val liveLikes = sn.documents.filter { it.getBoolean("active") != false }.sumOf { (it.getLong("likeCount") ?: 0L).toInt() }
                likes = liveLikes
                db.collection("users").document(uid).get().addOnSuccessListener { likes = liveLikes + (it.getLong("deletedLikes") ?: 0L).toInt() }
                val nowMs = System.currentTimeMillis()
                jobs = sn.documents.filter { it.getBoolean("active") != false }.map { d ->
                    val exp = d.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
                    JobPost(
                        id = d.id,
                        title = d.getString("title") ?: "Job post",
                        nick = d.getString("nick") ?: d.getString("company") ?: "",
                        loc = d.getString("locationLabel") ?: d.getString("location") ?: "",
                        contact = d.getString("contact") ?: d.getString("applyUrl") ?: "",
                        body = d.getString("body") ?: d.getString("description") ?: "",
                        bg = (d.getLong("bg") ?: 0L).toInt(),
                        daysLeft = (((exp - nowMs) / 86400000L).toInt() + 1).coerceAtLeast(0),
                        ownerUid = d.getString("ownerUid") ?: "", imageUrl = d.getString("imageUrl") ?: ""
                    )
                }
                posts = sn.documents.filter { it.getBoolean("active") != false }.map { d ->
                    ((d.getString("description")?.takeIf { it.isNotBlank() } ?: d.getString("title") ?: "Job post") to (d.getLong("bg") ?: 0L).toInt())
                }
            }
            .addOnFailureListener { posts = emptyList() }
    }

    fun toggleFollow() {
        val m = me
        if (m == null) { Toast.makeText(ctx, "Log in to follow", Toast.LENGTH_SHORT).show(); return }
        if (busy) return
        busy = true
        val ref = db.collection("users").document(uid).collection("followers").document(m)
        val was = following
        following = !was
        if (!was) UserActivity.add("following", uid, "") else UserActivity.remove("following", uid)
        FollowMirror.set(uid, !was)
        followers = (followers + if (was) -1 else 1).coerceAtLeast(0)
        val task = if (was) ref.delete() else ref.set(mapOf("at" to System.currentTimeMillis()))
        task.addOnSuccessListener { busy = false }
            .addOnFailureListener {
                following = was
                followers = (followers + if (was) 1 else -1).coerceAtLeast(0)
                busy = false
                Toast.makeText(ctx, "Couldn't update follow. Try again.", Toast.LENGTH_SHORT).show()
            }
    }

    val coverBmp = androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, info?.coverB64) {
        val cs = info?.coverB64 ?: ""
        value = if (cs.isEmpty()) null else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val cb = android.util.Base64.decode(cs, android.util.Base64.DEFAULT)
                val o = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeByteArray(cb, 0, cb.size, o)
                var s = 1
                while (o.outWidth / (s * 2) >= 1080) s *= 2
                val o2 = android.graphics.BitmapFactory.Options().apply { inSampleSize = s }
                android.graphics.BitmapFactory.decodeByteArray(cb, 0, cb.size, o2)?.asImageBitmap()
            } catch (e: Exception) { null }
        }
    }.value
    val listState = rememberLazyListState()
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        if (coverBmp != null) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).offset(y = (-72).dp)) {
                Image(bitmap = coverBmp, contentDescription = null, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops = arrayOf(0f to Color(0x26030A1E), 0.30f to Color(0x4D030A1E), 0.50f to Color(0xB3030A1E), 0.72f to Color(0xFF030A1E)))))
            }
        }
        val coverOpen = remember { mutableStateOf(false) }
        val coverTop = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp - 222.dp + 88.dp
        if (coverOpen.value && coverBmp != null) androidx.compose.ui.window.Dialog(
            onDismissRequest = { coverOpen.value = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize().background(Color(0xE6000000)).clickable { coverOpen.value = false }, contentAlignment = Alignment.Center) {
                Image(bitmap = coverBmp, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
        }
        LazyColumn(
            Modifier.fillMaxSize().pointerInput(coverBmp) {
                detectTapGestures { pos ->
                    if (coverBmp != null && listState.firstVisibleItemIndex == 0 && pos.y < coverTop.toPx() - listState.firstVisibleItemScrollOffset) coverOpen.value = true
                }
            },
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp - 222.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    val photoOpen = remember { mutableStateOf(false) }
                    val bigPhoto = remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
                    androidx.compose.runtime.LaunchedEffect(photoOpen.value) {
                        if (photoOpen.value && bigPhoto.value == null) {
                            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("user_photos").document(uid).get()
                                .addOnSuccessListener { d ->
                                    try {
                                        val b = d.getString("photo") ?: ""
                                        if (b.isNotEmpty()) {
                                            val by = android.util.Base64.decode(b, android.util.Base64.DEFAULT)
                                            bigPhoto.value = android.graphics.BitmapFactory.decodeByteArray(by, 0, by.size)?.asImageBitmap()
                                        }
                                    } catch (_: Exception) {}
                                }
                        }
                    }
                    Box(
                        Modifier.size(88.dp).border(2.dp, Color.White, CircleShape)
                            .padding(5.dp).clip(CircleShape).background(Color(0xFF0A1D4A))
                            .clickable(enabled = info?.photo != null) { photoOpen.value = true },
                        contentAlignment = Alignment.Center
                    ) {
                        val ph = info?.photo
                        if (ph != null && photoOpen.value) androidx.compose.ui.window.Dialog(
                            onDismissRequest = { photoOpen.value = false },
                            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                        ) {
                            Box(
                                Modifier.fillMaxSize().background(Color(0xE6000000)).clickable { photoOpen.value = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(bigPhoto.value ?: ph, null, contentScale = ContentScale.Fit, filterQuality = androidx.compose.ui.graphics.FilterQuality.High, modifier = Modifier.fillMaxSize(0.85f))
                            }
                        }
                        if (ph != null) Image(ph, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        else Text(name.take(2).uppercase(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { Text(name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center); if (ob) { Spacer(Modifier.width(6.dp)); VerifiedBadge(22.dp, gold = rememberIsGold(uid)) } }
                    val un = info?.username ?: ""
                    if (info != null) { Spacer(Modifier.height(2.dp)); if (un.isBlank()) SalTechSticker() else Text("@" + un.removePrefix("@"), color = Color(0xFF8FA3CC), fontSize = 14.sp) }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OpStat("Followers", followers, Modifier.weight(1f).clickable { fListSub = "followers" })
                        OpStat("Following", followingCount, Modifier.weight(1f).clickable { fListSub = "following" })
                        OpStat("Likes", likes, Modifier.weight(1f).clickable { fListSub = "likes" })
                        OpStat("Views", viewsCount, Modifier.weight(1f).clickable { fListSub = "views" })
                                    fListSub?.let { s -> uid.let { meId -> FollowListDialog(if (s == "followers") "Followers" else "Following", meId, s) { fListSub = null } } }
                    }
                    if (!isMe) {
                        Spacer(Modifier.height(14.dp))
                        if (following) {
                            OutlinedButton(onClick = { toggleFollow() }, modifier = Modifier.fillMaxWidth(0.6f)) {
                                Text("Following", color = Color.White)
                            }
                        } else {
                            Button(
                                onClick = { toggleFollow() },
                                modifier = Modifier.fillMaxWidth(0.6f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5CFF), contentColor = Color.White)
                            ) { Text("Follow") }
                        }
                    }
                    val bio = info?.bio ?: ""
                    if (bio.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Row(
                                Modifier.clip(RoundedCornerShape(50))
                                    .border(1.dp, Color(0xFF1D4FC4), RoundedCornerShape(50))
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF2563FF)))
                                Spacer(Modifier.width(8.dp))
                                BioText(bio, Color.White)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.dp)) { listOf("Posts", "Photos", "Videos").forEachIndexed { i, t -> Text(t, color = androidx.compose.animation.animateColorAsState(if (tab == i) Color.Black else Color(0xFF8FA3CC)).value, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(end = 8.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).background(if (tab == i) Color.White else Color.Transparent).clickable { tab = i }.padding(horizontal = 14.dp, vertical = 6.dp)) } }
                    Spacer(Modifier.height(6.dp))
                }
            }
            val pl = posts
            if (tab == 2) { item { AdVideosSection("$uid") } } else if (pl == null) {
                item { Text("Loading...", color = Color(0xFF8FA3CC), fontSize = 12.sp, modifier = Modifier.padding(20.dp)) }
            } else if (pl.isEmpty()) {
                item { Text("No posts yet.", color = Color(0xFF8FA3CC), fontSize = 12.sp, modifier = Modifier.padding(20.dp)) }
            } else {
                itemsIndexed((if (tab == 0) jobs.filter { it.imageUrl.isBlank() } else emptyList()).chunked(2)) { ri, row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEachIndexed { ci, jp ->
                            JwTile("$uid", jp.id, Modifier.weight(1f)) { PfPostCard(jp, badge = ob, gold = rememberIsGold(uid)) { viewIndex = jobs.indexOf(jp) } }
                        }
                        repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (tab == 1) itemsIndexed(jobs.filter { it.imageUrl.isNotBlank() }.chunked(3)) { _, row -> Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) { row.forEach { jp -> JwTile("$uid", jp.id, Modifier.weight(1f)) { PhotoWithViews(jp.imageUrl, modifier = Modifier.fillMaxWidth().aspectRatio(0.75f).clip(RoundedCornerShape(8.dp)).clickable { viewIndex = jobs.indexOf(jp) }) } }; repeat(3 - row.size) { Spacer(Modifier.weight(1f)) } } }
            }
        }
        if (collapsed) {
            Box(Modifier.fillMaxWidth().background(Color(0xFF030A1E)).statusBarsPadding().height(56.dp)) {
                Box(
                    Modifier.align(Alignment.Center).size(36.dp).clip(CircleShape).background(Color(0xFF0A1D4A)),
                    contentAlignment = Alignment.Center
                ) {
                    val ph2 = info?.photo
                    if (ph2 != null) Image(ph2, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    else Text(name.take(2).uppercase(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                if (!isMe) {
                    Button(
                        onClick = { toggleFollow() },
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 56.dp).height(36.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A5CFF), contentColor = Color.White)
                    ) { Text(if (following) "Following" else "Follow", fontSize = 13.sp) }
                }
            }
        }
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(4.dp)) {
            Icon(Icons.Filled.ArrowBack, "Back", tint = Color(0xFF8FA3CC))
        }
        if (onRevoke != null && !isMe && !rememberIsProtected(uid)) {
            Button(
                onClick = onRevoke,
                modifier = Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 28.dp).fillMaxWidth().height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828), contentColor = Color.White)
            ) { Text("Revoke badge", fontSize = 14.sp) }
        }
        if (!isMe && !rememberIsProtected(uid)) {
            Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(4.dp)) {
                IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, "Menu", tint = Color(0xFF8FA3CC)) }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, modifier = Modifier.background(Color(0xFF071533))) {
                    DropdownMenuItem(text = { Text("Report account", color = Color(0xFFFF6B6B)) }, onClick = { menuOpen = false; showReport = true })
                    if (isJobAdmin()) DropdownMenuItem(text = { Text("Hold account", color = Color(0xFFFFB84D)) }, onClick = { menuOpen = false; showHold = true })
                }
            }
        }
        if (showReport) ReportDialog("account", uid, name, "", "", "") { showReport = false }
        if (showHold) androidx.compose.material3.AlertDialog(
            onDismissRequest = { showHold = false },
            containerColor = Color(0xFF071533),
            title = { Text("Hold account", color = Color.White) },
            text = { androidx.compose.material3.OutlinedTextField(value = holdReason, onValueChange = { holdReason = it }, placeholder = { Text("Reason (e.g. malicious)") }, singleLine = true) },
            confirmButton = { androidx.compose.material3.TextButton(onClick = {
                if (holdReason.isNotBlank()) {
                    val ts = com.google.firebase.Timestamp.now().seconds
                    val m = hashMapOf<String, Any>("status" to "held", "heldUntil" to com.google.firebase.Timestamp(ts + 315360000L, 0), "appealBy" to com.google.firebase.Timestamp(ts + 864000L, 0), "holdKind" to "terms", "modReason" to holdReason.trim().take(120), "modAction" to "hold", "modId" to System.currentTimeMillis().toString())
                    FirebaseFirestore.getInstance().collection("users").document(uid).set(m, com.google.firebase.firestore.SetOptions.merge())
                    showHold = false; holdReason = ""
                }
            }) { Text("Hold", color = Color(0xFFFF6B6B)) } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showHold = false }) { Text("Cancel") } }
        )
        if (viewIndex < 0) JwButton("$uid", jobs.map { it.id }, listState) { id -> tab = if (jobs.first { it.id == id }.imageUrl.isBlank()) 0 else 1 }
        if (viewIndex >= 0 && jobs.isNotEmpty()) {
            BackHandler { viewIndex = -1 }
            val pager = rememberPagerState(initialPage = viewIndex.coerceIn(0, jobs.lastIndex), pageCount = { jobs.size })
            androidx.compose.runtime.LaunchedEffect(pager.currentPage) { jobs.getOrNull(pager.currentPage)?.let { Jw.last["$uid"] = it.id } }
            Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
                VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                    JobCard(jobs[page], onCreate = {}, lowBar = true, onDeleted = { id -> jobs = jobs.filter { it.id != id }; viewIndex = -1 })
                }
                IconButton(onClick = { viewIndex = -1 }, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(4.dp)) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                }
            }
        }
    }
}
