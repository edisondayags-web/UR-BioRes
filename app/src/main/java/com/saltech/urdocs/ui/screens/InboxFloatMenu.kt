package com.saltech.urdocs.ui.screens

import androidx.compose.ui.draw.paint
import androidx.compose.material.icons.outlined.Policy
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Reply
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.google.firebase.firestore.FirebaseFirestore

private data class IfmRow(val id: String, val title: String, val sub: String)

class UrMenuExtra(val icon: ImageVector, val label: String, val onClick: () -> Unit)

private var ifmCtr = 0

@Composable
fun InboxFloatMenu(modifier: Modifier, onOpenPost: (String) -> Unit, onPost: () -> Unit, onProfile: () -> Unit,
    externalOpen: Boolean? = null, onExternalClose: () -> Unit = {}, showFab: Boolean = true, extras: List<UrMenuExtra> = emptyList()) {
    val ctx = LocalContext.current
    var open by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf("") }
    val isOpen = externalOpen ?: open
    val closeIt: () -> Unit = { if (externalOpen == null) { open = false } else { onExternalClose() } }
    val ctr = remember(isOpen) { ifmCtr = 0; 0 }
    if (externalOpen == true) Box(
        Modifier.fillMaxSize().zIndex(9f).clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onExternalClose() }
    )
    Column(
        modifier.zIndex(10f).navigationBarsPadding().padding(end = 18.dp, bottom = 80.dp),
        horizontalAlignment = Alignment.End
    ) {
        if (showFab) Box(
            Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF06122C))
                .border(2.dp, Color.White, CircleShape).clickable { open = !open },
            contentAlignment = Alignment.Center
        ) {
            Icon(if (open) Icons.Outlined.Close else Icons.Filled.Add, "Menu", tint = Color.White, modifier = Modifier.size(28.dp))
        }
    }
    IfmDrawer(isOpen, closeIt) {
        IfmDrawerHeader(closeIt)
        IfmSection("Activity")
        IfmItem(Icons.Outlined.BookmarkBorder, "Favorites") { closeIt(); page = "favorites" }
        IfmItem(Icons.Outlined.FavoriteBorder, "Liked posts") { closeIt(); page = "liked" }
        IfmItem(Icons.Outlined.Reply, "Shared posts") { closeIt(); page = "shared" }
        IfmItem(Icons.Outlined.History, "Recently viewed") { closeIt(); page = "recent" }
        IfmItem(Icons.Outlined.ShowChart, "Main activity") { closeIt(); page = "main" }
        IfmItem(Icons.Outlined.VerifiedUser, "Community guidelines") { closeIt(); page = "guidelines" }
        IfmSection("Content")
        IfmItem(Icons.Outlined.ListAlt, "My posts") { closeIt(); page = "posts" }
        IfmItem(Icons.Outlined.VisibilityOff, "Not interested") { closeIt(); page = "hidden" }
        IfmSection("Account")
        val xFirst = extras.firstOrNull { it.label == "Edit my info" }
        val xLast = extras.firstOrNull { it.label == "Log out" }
        val xMid = extras.filter { it !== xFirst && it !== xLast }
        if (xFirst != null) IfmItem(xFirst.icon, xFirst.label) { closeIt(); xFirst.onClick() }
        IfmItem(Icons.Outlined.Share, "Share profile") {
            closeIt()
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Check out " + JobSocial.myName() + " on UR JobRes\nhttps://ur-biores-e6db4.web.app/u/" + JobSocial.uid())
            }
            ctx.startActivity(Intent.createChooser(send, "Share profile").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        IfmEarn { closeIt(); page = "invite" }
        if (isJobAdmin()) IfmItem(Icons.Outlined.CardGiftcard, "Invite rewards") { closeIt(); page = "adminreward" }
        xMid.forEach { x -> IfmItem(x.icon, x.label) { closeIt(); x.onClick() } }
        if (xLast != null) IfmItem(xLast.icon, xLast.label, Color(0xFFFF6B6B)) { closeIt(); xLast.onClick() }
    }
    val close = { page = "" }
    val openIt = { id: String -> page = ""; onOpenPost(id) }
    when (page) {
        "favorites" -> IfmAct("Favorites", "favorites", "Remove", true, close, openIt)
        "following" -> IfmAct("Following", "following", "Unfollow", false, close, openIt)
        "liked" -> IfmAct("Liked posts", "liked", null, true, close, openIt)
        "shared" -> IfmAct("Shared posts", "shared", null, true, close, openIt)
        "followers" -> IfmFollowers(close)
        "posts" -> IfmMyPosts(close, openIt)
        "hidden" -> IfmHidden(close)
        "invite" -> InviteChallenge(close)
        "adminreward" -> InviteAdmin(close)
        "main" -> IfmActivityTabs(close, openIt)
        "guidelines" -> androidx.compose.ui.window.Dialog(
            onDismissRequest = close,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) { CommunityGuidelinesScreen(onBack = close) }
        }
        "recent" -> IfmAct("Recently viewed", "viewed", null, true, close, openIt)
    }
}

@Composable
private fun IfmItem(icon: ImageVector, label: String, tint: Color = Color.White, onClick: () -> Unit) {
    val idx = remember { ifmCtr++ }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(minOf(idx, 18) * 45L); shown = true }
    val ifmA by animateFloatAsState(if (shown) 1f else 0f, tween(240), label = "ifm")
    Row(
        Modifier.fillMaxWidth().graphicsLayer { alpha = ifmA; translationX = (1f - ifmA) * 60f }.clickable { onClick() }.padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF06153A)).border(1.dp, Color(0xFF12285C), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, color = tint, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, null, tint = Color(0xFF5A6E99), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun IfmEarn(onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).clip(shape)
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF0B2270), Color(0xFF25206E), Color(0xFF5A2360))))
            .border(1.dp, androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF1D4FC4), Color(0xFFB0609A))), shape)
            .clickable { onClick() }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x33FFFFFF)), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.CardGiftcard, null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Earn ₱500 challenge", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("Complete tasks & claim reward", color = Color(0xFF9DB6E8), fontSize = 11.sp)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun IfmDialog(title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxSize().background(Color(0xFF030A1E)).statusBarsPadding().navigationBarsPadding()) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.Close, "Close", tint = Color.White, modifier = Modifier.size(28.dp).clip(CircleShape).clickable { onClose() })
                }
                Spacer(Modifier.height(12.dp))
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) { content() }
            }
        }
    }
}

@Composable
private fun IfmNoteOld(t: String) {
    Text(t, color = Color(0xFF8FA3C7), fontSize = 14.sp, modifier = Modifier.padding(8.dp))
}

@Composable
private fun IfmRowViewOld(r: IfmRow, action: String?, onTap: (() -> Unit)?, onAction: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF08122B)).border(1.dp, Color(0xFF16264A), RoundedCornerShape(14.dp))
            .then(if (onTap != null) Modifier.clickable { onTap() } else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(r.title, color = Color.White, fontSize = 15.sp, maxLines = 2)
            if (r.sub.isNotBlank()) Text(r.sub, color = Color(0xFF8FA3C7), fontSize = 12.sp, maxLines = 1)
        }
        if (action != null) TextButton(onClick = onAction) { Text(action, color = Color.White) }
    }
}

@Composable
private fun IfmAct(title: String, col: String, action: String?, openable: Boolean, onClose: () -> Unit, onOpen: (String) -> Unit) {
    val rows = remember { mutableStateListOf<IfmRow>() }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(col) {
        UserActivity.list(col) { list ->
            rows.clear()
            list.forEach { rows.add(IfmRow(it.id, it.title, it.sub)) }
            loading = false
            rows.toList().filter { it.title.isBlank() }.forEach { r ->
                FirebaseFirestore.getInstance().collection(if (col == "viewed") "jobs" else "users").document(r.id).get().addOnSuccessListener { d ->
                    val nm = if (col == "viewed") (d.getString("title") ?: "Post") else (d.getString("nick") ?: d.getString("name") ?: d.getString("displayName") ?: "User")
                    val i = rows.indexOfFirst { x -> x.id == r.id }
                    if (i >= 0) rows[i] = IfmRow(r.id, nm, "")
                }
            }
        }
    }
    IfmDialog(title, onClose) {
        if (loading) IfmNote("Loading...")
        else if (rows.isEmpty()) IfmEmpty()
        else rows.toList().forEach { r ->
            val unfollow: () -> Unit = {
                if (col == "following") {
                    FollowMirror.set(r.id, false)
                    JobSocial.uid()?.let { me -> FirebaseFirestore.getInstance().collection("users").document(r.id).collection("followers").document(me).delete() }
                }
                UserActivity.remove(col, r.id)
                rows.remove(r)
            }
            if (col == "following") IfmPersonRow(r, unfollow) {
                JobSocial.uid()?.let { me -> FirebaseFirestore.getInstance().collection("users").document(me).collection("blocked").document(r.id).set(hashMapOf<String, Any>("at" to com.google.firebase.Timestamp.now())) }
                unfollow()
            } else IfmRowView(r, action, if (openable) ({ onOpen(r.id) }) else null) { unfollow() }
        }
    }
}

@Composable
private fun IfmFollowers(onClose: () -> Unit) {
    var rows by remember { mutableStateOf<List<IfmRow>?>(null) }
    LaunchedEffect(Unit) {
        val me = JobSocial.uid()
        if (me == null) { rows = emptyList(); return@LaunchedEffect }
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(me).collection("followers").get()
            .addOnSuccessListener { sn ->
                val ids = sn.documents.map { it.id }.take(50)
                if (ids.isEmpty()) {
                    rows = emptyList()
                } else {
                    val out = mutableListOf<IfmRow>()
                    var left = ids.size
                    ids.forEach { id ->
                        db.collection("users").document(id).get().addOnCompleteListener { t ->
                            val d = if (t.isSuccessful) t.result else null
                            val nm = d?.getString("nick") ?: d?.getString("name") ?: d?.getString("displayName") ?: "User"
                            out.add(IfmRow(id, nm, ""))
                            left--
                            if (left == 0) rows = out.toList()
                        }
                    }
                }
            }
            .addOnFailureListener { rows = emptyList() }
    }
    IfmDialog("Followers", onClose) {
        val r = rows
        if (r == null) IfmNote("Loading...")
        else if (r.isEmpty()) IfmNote("No followers yet")
        else r.forEach { IfmRowView(it, null, null) {} }
    }
}

@Composable
private fun IfmMyPosts(onClose: () -> Unit, onOpen: (String) -> Unit) {
    var rows by remember { mutableStateOf<List<IfmRow>?>(null) }
    LaunchedEffect(Unit) {
        val me = JobSocial.uid()
        if (me == null) { rows = emptyList(); return@LaunchedEffect }
        FirebaseFirestore.getInstance().collection("jobs").whereEqualTo("ownerUid", me).get()
            .addOnSuccessListener { sn ->
                rows = sn.documents.map { IfmRow(it.id, it.getString("title") ?: "Post", it.getString("locationLabel") ?: it.getString("location") ?: "") }
            }
            .addOnFailureListener { rows = emptyList() }
    }
    IfmDialog("My posts", onClose) {
        val r = rows
        if (r == null) IfmNote("Loading...")
        else if (r.isEmpty()) IfmNote("No posts yet")
        else r.forEach { p -> IfmRowView(p, null, { onOpen(p.id) }) {} }
    }
}

@Composable
private fun IfmHidden(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val rows = remember { mutableStateListOf<IfmRow>() }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        HiddenPosts.init(ctx.applicationContext)
        val ids = HiddenPosts.ids().take(50)
        if (ids.isEmpty()) {
            loading = false
        } else {
            var left = ids.size
            ids.forEach { id ->
                FirebaseFirestore.getInstance().collection("jobs").document(id).get().addOnCompleteListener { t ->
                    val d = if (t.isSuccessful) t.result else null
                    rows.add(IfmRow(id, d?.getString("title") ?: "Post no longer available", d?.getString("nick") ?: ""))
                    left--
                    if (left == 0) loading = false
                }
            }
        }
    }
    IfmDialog("Not interested", onClose) {
        if (loading) IfmNote("Loading...")
        else if (rows.isEmpty()) IfmNote("No hidden posts")
        else rows.toList().forEach { r -> IfmRowView(r, "Show again", null) { HiddenPosts.remove(r.id); rows.remove(r) } }
    }
}


private data class IfmMainRow(val id: String, val title: String, val kind: String, val at: Long)

@Composable
private fun IfmMain(onClose: () -> Unit, onOpen: (String) -> Unit) {
    val rows = remember { mutableStateListOf<IfmMainRow>() }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val me = JobSocial.uid()
        if (me == null) { loading = false; return@LaunchedEffect }
        val db = FirebaseFirestore.getInstance()
        val kinds = listOf("liked" to "Liked", "shared" to "Shared", "favorites" to "Saved", "following" to "Following", "viewed" to "Viewed")
        val all = mutableListOf<IfmMainRow>()
        var left = kinds.size
        kinds.forEach { (col, label) ->
            db.collection("users").document(me).collection(col)
                .orderBy("at", com.google.firebase.firestore.Query.Direction.DESCENDING).limit(20).get()
                .addOnCompleteListener { t ->
                    if (t.isSuccessful) t.result?.documents?.forEach { d ->
                        all.add(IfmMainRow(d.id, d.getString("title") ?: "", label, (d.get("at").let { v -> if (v is Number) v.toLong() else if (v is com.google.firebase.Timestamp) v.toDate().time else 0L })))
                    }
                    left--
                    if (left == 0) {
                        rows.clear()
                        rows.addAll(all.sortedByDescending { it.at }.take(50))
                        loading = false
                        rows.toList().filter { it.title.isBlank() }.forEach { r ->
                            val c = if (r.kind == "Viewed") "jobs" else "users"
                            db.collection(c).document(r.id).get().addOnSuccessListener { d ->
                                val nm = if (r.kind == "Viewed") (d.getString("title") ?: "Post") else (d.getString("nick") ?: d.getString("name") ?: "User")
                                val i = rows.indexOfFirst { x -> x.id == r.id && x.kind == r.kind }
                                if (i >= 0) rows[i] = r.copy(title = nm)
                            }
                        }
                    }
                }
        }
    }
    IfmDialog("Main activity", onClose) {
        if (loading) IfmNote("Loading...")
        else if (rows.isEmpty()) IfmEmpty()
        else rows.toList().forEach { m ->
            IfmRowView(IfmRow(m.id, m.title, m.kind), null, if (m.kind != "Following") ({ onOpen(m.id) }) else null) {}
        }
    }
}


@Composable
private fun IfmDrawer(visible: Boolean, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    androidx.activity.compose.BackHandler(enabled = visible) { onClose() }
    Box(Modifier.fillMaxSize().zIndex(11f)) {
        androidx.compose.animation.AnimatedVisibility(
            visible = visible,
            enter = androidx.compose.animation.fadeIn(tween(220)),
            exit = androidx.compose.animation.fadeOut(tween(200))
        ) {
            Box(
                Modifier.fillMaxSize().background(Color(0x8C000000))
                    .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClose() }
            )
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.CenterEnd),
            enter = androidx.compose.animation.slideInHorizontally(tween(320)) { it },
            exit = androidx.compose.animation.slideOutHorizontally(tween(260)) { it }
        ) {
            val shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
            Column(
                Modifier.fillMaxHeight().width(300.dp)
                    .clip(shape).paint(androidx.compose.ui.res.painterResource(com.saltech.urdocs.R.drawable.drawer_bg), sizeToIntrinsics = false, contentScale = androidx.compose.ui.layout.ContentScale.Crop, alignment = Alignment.TopStart).border(1.dp, Color(0xFF1D4FC4), shape)
                    .statusBarsPadding().navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) { content() }
        }
    }
}

@Composable
private fun IfmDrawerHeader(onClose: () -> Unit) {
    val meUid = JobSocial.uid() ?: ""
    val info by rememberProfile(meUid)
    val nm = LocalContext.current.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE).getString("nickname", "")?.takeIf { it.isNotBlank() } ?: JobSocial.myName()
    val saved = LocalContext.current.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE).getString("username", "") ?: ""
    val user = saved.ifBlank { info?.username ?: "" }.removePrefix("@")
    Row(
        Modifier.fillMaxWidth()
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color.Transparent, Color(0x330D47C9), Color(0x445A1E78))))
            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(50.dp).clip(CircleShape).background(Color(0xFF0A1D4A))
                .border(2.dp, androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF3D8BFF), Color(0xFFA45CFF))), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val ph = info?.photo
            if (ph != null) androidx.compose.foundation.Image(bitmap = ph, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text(nm.take(1).uppercase(), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(nm, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            if (user.isNotBlank()) Text("@" + user, color = Color(0xFF7FA6E8), fontSize = 12.sp, maxLines = 1) else SalTechSticker()
        }
        Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF0A1A44)).border(1.dp, Color(0xFF1D3566), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Close, "Close", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF12224D)))
}

@Composable
private fun IfmSection(t: String) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(t.uppercase(), color = Color(0xFF5B7FC7), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Color(0xFF12285C)))
    }
}

@Composable
private fun IfmEmpty() {
    Column(Modifier.fillMaxWidth().padding(top = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(Color(0xFF08122B)).border(1.dp, Color(0xFF16264A), CircleShape), contentAlignment = Alignment.Center) {
            Text("+", color = Color(0xFF8FB4FF), fontSize = 30.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text("Nothing here yet", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text("Things you add will show up here.", color = Color(0xFF8FA3C7), fontSize = 13.sp)
    }
}

@Composable
private fun IfmPersonRow(r: IfmRow, onUnfollow: () -> Unit, onBlock: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF08122B)).border(1.dp, Color(0xFF16264A), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF1A5CFF)), contentAlignment = Alignment.Center) {
            Text(r.title.take(2).uppercase(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Text(r.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, modifier = Modifier.weight(1f))
        Text("Following", color = Color(0xFF8FB4FF), fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, Color(0xFF3A5BB5), RoundedCornerShape(12.dp)).clickable { onUnfollow() }.padding(horizontal = 14.dp, vertical = 8.dp))
        Box {
            Text("⋮", color = Color.White, fontSize = 22.sp, modifier = Modifier.clickable { menu = true }.padding(horizontal = 10.dp, vertical = 4.dp))
            androidx.compose.material3.DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                androidx.compose.material3.DropdownMenuItem(text = { Text("Block") }, onClick = { menu = false; onBlock() })
            }
        }
    }
}

@Composable
private fun IfmRowView(r: IfmRow, action: String?, onTap: (() -> Unit)?, onAction: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF08122B)).border(1.dp, Color(0xFF16264A), RoundedCornerShape(16.dp))
            .then(if (onTap != null) Modifier.clickable { onTap() } else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF1A5CFF)), contentAlignment = Alignment.Center) {
            Text(r.title.take(1).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(r.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 2)
            if (r.sub.isNotBlank()) Text(r.sub, color = Color(0xFF8FA3C7), fontSize = 12.sp, maxLines = 1)
        }
        if (action != null) Text(action, color = Color(0xFFFF8A80), fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, Color(0xFF5A2A3A), RoundedCornerShape(12.dp)).clickable { onAction() }.padding(horizontal = 14.dp, vertical = 8.dp))
    }
}

@Composable
private fun IfmNote(t: String) {
    if (t.startsWith("Loading")) {
        Text(t, color = Color(0xFF8FA3C7), fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 60.dp))
    } else IfmEmpty()
}
