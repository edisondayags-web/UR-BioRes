package com.saltech.urdocs.ui.screens

import android.content.Context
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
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
private fun PfPostCard(p: JobPost, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().height(138.dp)
            .clip(RoundedCornerShape(14.dp)).background(PfCard)
            .border(0.5.dp, PfLine, RoundedCornerShape(14.dp))
            .clickable { onClick() }.padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(p.title, color = PfBlue, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    onSettings: () -> Unit,
    onCreate: () -> Unit,
    onChat: () -> Unit,
    onPost: () -> Unit,
    onInbox: () -> Unit
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("ur_profile", Context.MODE_PRIVATE) }
    var user by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    val loggedIn = user != null && user?.isAnonymous == false
    val uid = user?.uid

    var bio by remember { mutableStateOf("") }
    var posts by remember { mutableStateOf<List<JobPost>?>(null) }
    var likes by remember { mutableStateOf(0) }
    var comments by remember { mutableStateOf(0) }
    var followers by remember { mutableStateOf(0) }
    var viewIndex by remember { mutableStateOf(-1) }
    var menu by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var photoVersion by remember { mutableStateOf(0) }
    var coverVersion by remember { mutableStateOf(0) }
    var coverVersion by remember { mutableStateOf(0) }
    var coverVersion by remember { mutableStateOf(0) }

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

    LaunchedEffect(uid, loggedIn) {
        if (uid == null || !loggedIn) { posts = emptyList(); return@LaunchedEffect }
        val db = FirebaseFirestore.getInstance()
        JobSocial.syncMyProfile(prefs)
        db.collection("users").document(uid).get().addOnSuccessListener { bio = it.getString("bio") ?: "" }
        db.collection("users").document(uid).collection("followers").get().addOnSuccessListener { followers = it.size() }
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
                        ownerUid = d.getString("ownerUid") ?: ""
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

    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        Box(
            Modifier.fillMaxSize().graphicsLayer { alpha = glowA * 0.8f }
                .background(Brush.radialGradient(listOf(Color(0x661A5CFF), Color.Transparent), center = Offset(500f, 0f), radius = 900f))
        )
        if (loggedIn && coverBitmap != null) {
            val coverA = remember(coverVersion) { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(coverVersion) { coverA.animateTo(1f, androidx.compose.animation.core.tween(700)) }
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = coverA.value }) {
                Image(bitmap = coverBitmap, contentDescription = null, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(colorStops = arrayOf(0f to Color(0x66030A1E), 0.4f to Color(0x99030A1E), 1f to Color(0xFF030A1E)))
                    )
                )
            }
        }
        if (loggedIn && coverBitmap != null) {
            val coverA = remember(coverVersion) { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(coverVersion) { coverA.animateTo(1f, androidx.compose.animation.core.tween(700)) }
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = coverA.value }) {
                Image(bitmap = coverBitmap, contentDescription = null, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(colorStops = arrayOf(0f to Color(0x66030A1E), 0.4f to Color(0x99030A1E), 1f to Color(0xFF030A1E)))
                    )
                )
            }
        }
        if (loggedIn && coverBitmap != null) {
            val coverA = remember(coverVersion) { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(coverVersion) { coverA.animateTo(1f, androidx.compose.animation.core.tween(700)) }
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = coverA.value }) {
                Image(bitmap = coverBitmap, contentDescription = null, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(colorStops = arrayOf(0f to Color(0x66030A1E), 0.4f to Color(0x99030A1E), 1f to Color(0xFF030A1E)))
                    )
                )
            }
        }

        if (!loggedIn) {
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
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 72.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        PfStag(0) {
                            Box(
                                Modifier.size(88.dp)
                                    .border(2.dp, PfBlue.copy(alpha = glowA), CircleShape)
                                    .padding(5.dp).clip(CircleShape).background(Color(0xFF0A1D4A))
                                    .clickable { photoLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                if (photoBitmap != null) {
                                    Image(bitmap = photoBitmap, contentDescription = "Profile photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Text(nickname.take(2).uppercase(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        PfStag(1) { Text(nickname, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium) }
                        PfStag(2) { Text(user?.email ?: "", color = PfMuted, fontSize = 12.sp) }
                        Spacer(Modifier.height(12.dp))
                        PfStag(3) {
                            Column(Modifier.fillMaxWidth()) {
                                Box(Modifier.fillMaxWidth().height(0.5.dp).background(PfLine))
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    PfStat("Followers", followers, Modifier.weight(1f))
                                    Box(Modifier.width(0.5.dp).height(36.dp).background(PfLine))
                                    PfStat("Posts", list.size, Modifier.weight(1f))
                                    Box(Modifier.width(0.5.dp).height(36.dp).background(PfLine))
                                    PfStat("Likes", likes, Modifier.weight(1f))
                                    Box(Modifier.width(0.5.dp).height(36.dp).background(PfLine))
                                    PfStat("Comments", comments, Modifier.weight(1f))
                                }
                                Box(Modifier.fillMaxWidth().height(0.5.dp).background(PfLine))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        PfStag(4) {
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
                                    Text(
                                        if (bio.isBlank()) "Tap here to add your bio" else bio,
                                        color = if (bio.isBlank()) Color(0xFF6F86B3) else Color.White,
                                        fontSize = 13.sp, lineHeight = 18.sp
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = draft,
                                        onValueChange = { draft = it.take(120) },
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text("Tell people who you are and what you're looking for", color = Color(0xFF6F86B3), fontSize = 13.sp) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                            focusedBorderColor = PfBlue, unfocusedBorderColor = PfLine,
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
                                Text("Posts", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                if (list.isNotEmpty()) {
                                    Spacer(Modifier.width(6.dp))
                                    Text("(${list.size})", color = PfMuted, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                    }
                }
                if (posts == null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("Loading...", color = PfMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
                    }
                } else if (list.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("No posts yet. Tap Post A Job to create one.", color = PfMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
                    }
                } else {
                    itemsIndexed(list) { idx, p ->
                        PfStag(if (idx < 6) 6 + idx else 0) { PfPostCard(p) { viewIndex = idx } }
                    }
                }
            }
        }

        if (viewIndex < 0) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(4.dp)) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = PfMuted)
            }
            Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(4.dp)) {
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Menu", tint = PfMuted) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, modifier = Modifier.background(Color(0xFF071533))) {
                    DropdownMenuItem(text = { Text("Edit my info", color = Color.White) }, onClick = { menu = false; onEditInfo() })
                    DropdownMenuItem(text = { Text(if (coverBitmap != null) "Change cover" else "Add cover", color = Color.White) }, onClick = { menu = false; coverLauncher.launch("image/*") })
                    if (coverBitmap != null) {
                        DropdownMenuItem(
                            text = { Text("Remove cover", color = Color.White) },
                            onClick = {
                                menu = false
                                prefs.edit().remove("cover_path").apply()
                                java.io.File(ctx.filesDir, "profile_cover.jpg").delete()
                                coverVersion += 1
                            }
                        )
                    }
                    DropdownMenuItem(text = { Text(if (coverBitmap != null) "Change cover" else "Add cover", color = Color.White) }, onClick = { menu = false; coverLauncher.launch("image/*") })
                    if (coverBitmap != null) {
                        DropdownMenuItem(
                            text = { Text("Remove cover", color = Color.White) },
                            onClick = {
                                menu = false
                                prefs.edit().remove("cover_path").apply()
                                java.io.File(ctx.filesDir, "profile_cover.jpg").delete()
                                coverVersion += 1
                            }
                        )
                    }
                    DropdownMenuItem(text = { Text(if (coverBitmap != null) "Change cover" else "Add cover", color = Color.White) }, onClick = { menu = false; coverLauncher.launch("image/*") })
                    if (coverBitmap != null) {
                        DropdownMenuItem(
                            text = { Text("Remove cover", color = Color.White) },
                            onClick = {
                                menu = false
                                prefs.edit().remove("cover_path").apply()
                                java.io.File(ctx.filesDir, "profile_cover.jpg").delete()
                                coverVersion += 1
                            }
                        )
                    }
                    DropdownMenuItem(text = { Text("Settings", color = Color.White) }, onClick = { menu = false; onSettings() })
                    if (loggedIn) {
                        DropdownMenuItem(
                            text = { Text("Log out", color = Color(0xFFFF6B6B)) },
                            onClick = {
                                menu = false
                                val fa = FirebaseAuth.getInstance()
                                fa.signOut()
                                fa.signInAnonymously()
                                user = null
                            }
                        )
                    }
                }
            }
            AppBottomBar(
                selected = "profile",
                modifier = Modifier.align(Alignment.BottomCenter),
                onPost = onPost, onChat = onChat, onHome = onBack, onInbox = onInbox
            )
        }

        if (viewIndex >= 0 && list.isNotEmpty()) {
            BackHandler { viewIndex = -1 }
            val pager = rememberPagerState(initialPage = viewIndex.coerceIn(0, list.lastIndex), pageCount = { list.size })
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
