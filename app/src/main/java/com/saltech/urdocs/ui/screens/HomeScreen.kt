package com.saltech.urdocs.ui.screens

import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.saltech.urdocs.data.GeminiRepository
import com.saltech.urdocs.model.LetterType
import com.saltech.urdocs.ui.components.PremiumThinkingIndicator
import com.saltech.urdocs.ui.components.centerScanLine
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.Close
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.platform.LocalContext

private val HcBlue = Color(0xFF4C8DFF)
private val HcBlueDeep = Color(0xFF16255E)
private val HcGray = Color(0xFF9A9A9A)
private val HcInputBg = Color(0xFF0C0F16)

private data class SavedChat(
    val id: Long,
    val title: String,
    val messages: List<ChatMessage>,
    val history: List<Pair<String, String>>
)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var recents by remember { mutableStateOf(listOf<String>()) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val listState = rememberLazyListState()
    val repository = remember { GeminiRepository() }

    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var history by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    val inputState = remember { mutableStateOf("") }
    var inputText by inputState
    var isTyping by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    val resumeCtx = androidx.compose.ui.platform.LocalContext.current
    var showDashboard by remember { mutableStateOf(false) }
    var attached by remember { mutableStateOf<android.net.Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) attached = uri
    }
    val chatCtx = LocalContext.current
    var authUser by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    val chatUid = authUser?.takeIf { !it.isAnonymous }?.uid
    var chats by remember(chatUid) { mutableStateOf(if (chatUid == null) listOf<SavedChat>() else loadSavedChats(chatCtx, chatUid)) }
    LaunchedEffect(chatUid) {
        val id = chatUid ?: return@LaunchedEffect
        val prefs = chatCtx.getSharedPreferences("home_chats_$id", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("restored", false)) return@LaunchedEffect
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("users").document(id).collection("chats").get()
            .addOnSuccessListener { snap ->
                if (snap.metadata.isFromCache) return@addOnSuccessListener
                val arr = org.json.JSONArray()
                snap.documents.forEach { d -> d.getString("data")?.let { arr.put(org.json.JSONObject(it)) } }
                val temp = chatCtx.getSharedPreferences("home_chats_restore_$id", android.content.Context.MODE_PRIVATE)
                temp.edit().putString("data", arr.toString()).commit()
                val cloud = loadSavedChats(chatCtx, "restore_$id")
                chats = (chats + cloud).distinctBy { it.id }.sortedByDescending { it.id }.take(20)
                prefs.edit().putBoolean("restored", true).apply()
            }
    }
    var currentId by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(chatUid) { messages = emptyList(); history = emptyList(); currentId = System.currentTimeMillis() }
    LaunchedEffect(chatUid) { if (chatUid != null) FounderFollow.run() }

    DisposableEffect(Unit) {
        val l = FirebaseAuth.AuthStateListener { authUser = it.currentUser }
        FirebaseAuth.getInstance().addAuthStateListener(l)
        onDispose { FirebaseAuth.getInstance().removeAuthStateListener(l) }
    }
    val u = authUser
    val loggedIn = u != null && !u.isAnonymous
    LaunchedEffect(chatUid) {
        val pp = chatCtx.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE)
        val nn = pp.getString("nickname", "") ?: ""
        val fn = pp.getString("full_name", "") ?: ""
        UrAiRepo.userNick = if (nn.isNotBlank()) nn else fn
    }
    val email = u?.email


    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }
    LaunchedEffect(Unit) {
        if (DrawerSignal.openRequested) {
            DrawerSignal.openRequested = false
            drawerState.open()
        }
    }

    fun go(route: String) {
        scope.launch { drawerState.close() }
        onNavigate(route)
    }

    fun stash() {
        val title = messages.firstOrNull { it.isUser }?.text?.take(30) ?: return
        val saved = SavedChat(currentId, title, messages, history)
        chats = listOf(saved) + chats.filter { it.id != currentId }
    }

    LaunchedEffect(messages.size, isTyping) {
        if (!isTyping && messages.any { it.isUser }) stash()
    }
    LaunchedEffect(chats) { if (chatUid != null) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { persistChats(chatCtx, chatUid, chats) } }

    val abuseTag = "\u200B"
    val chatLocked = false

    fun newChat() {
        if (isTyping) return
        stash()
        messages = emptyList()
        history = emptyList()
        inputText = ""
        currentId = System.currentTimeMillis()
        scope.launch { drawerState.close() }
    }

    fun openChat(id: Long) {
        if (isTyping) return
        if (id != currentId) {
            stash()
            chats.firstOrNull { it.id == id }?.let {
                messages = it.messages
                history = it.history
                currentId = it.id
            }
        }
        scope.launch { drawerState.close() }
    }

    fun send(text: String) {
        val img = attached
        if ((text.isBlank() && img == null) || isTyping) return
        val clean = text.trim()
        if (chatLocked) return
        messages = messages + ChatMessage(clean, true, imageUri = img?.toString())
        attached = null
        inputText = ""
        if (!loggedIn) {
            scope.launch {
                isTyping = true
                kotlinx.coroutines.delay(500)
                isTyping = false
                messages = messages + ChatMessage("Please log in first luv", false, showLogin = true)
            }
            return
        }
        if (clean.isBlank() && img == null) {
            scope.launch {
                isTyping = true
                kotlinx.coroutines.delay(700)
                isTyping = false
                messages = messages + ChatMessage("Down Server I'm sorry, try again any time you want", false)
            }
            return
        }
        history = history + ("user" to (if (clean.isBlank()) "(nagpadala ako ng picture)" else clean))
        scope.launch {
            isTyping = true
            val aiMaintenance = true // ibalik sa false kapag may budget na sa AI
            val reply = if (aiMaintenance) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { UrAiRepo.ask(history, img?.let { UrAiRepo.loadImage(chatCtx, it) }, chatCtx) }
            } else try {
                repository.chat(history, LetterType.CUSTOM)
            } catch (e: Exception) {
                "Something went wrong luv, please try again."
            }
            history = history + ("model" to reply)
            isTyping = false
            val shown = reply
                .replace("###LETTER_START###", "")
                .replace("###LETTER_END###", "")
                .replace("###ASK_LANGUAGE###", "")
                .replace("###ABUSE###", "")
                .trim()
            val abusive = reply.contains("###ABUSE###")
            val fullText = (if (shown.isBlank()) "..." else shown) + (if (abusive) abuseTag else "")
            val chunk = (fullText.length / 18).coerceAtLeast(2)
            var n = chunk.coerceAtMost(fullText.length)
            messages = messages + ChatMessage(fullText.take(n), false)
            while (n < fullText.length) {
                kotlinx.coroutines.delay(15)
                n = (n + chunk).coerceAtMost(fullText.length)
                messages = messages.dropLast(1) + ChatMessage(fullText.take(n), false)
            }
            messages = messages.dropLast(1) + ChatMessage(fullText, false, sources = UrAiRepo.lastSources)
            ResumeFillStore.takeReady(resumeCtx.assets.list("templates")?.toSet() ?: emptySet())?.let { f ->
                kotlinx.coroutines.delay(900)
                onNavigate(if (f.startsWith("route:")) f.removePrefix("route:") else "ai_template/$f")
            }
        }
    }

    LaunchedEffect(messages.size, isTyping) {
        val last = messages.size - 1 + if (isTyping) 1 else 0
        if (last >= 0) listState.animateScrollToItem(last)
    }


    if (showFeedback) FeedbackDialog(onDismiss = { showFeedback = false })
    if (showDashboard) DashboardDialog(onDismiss = { showDashboard = false })

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HomeDrawerContent(
                email = email,
                isOpen = drawerState.targetValue == DrawerValue.Open,
                loggedIn = loggedIn,
                chats = chats.map { DrawerChat(it.id, it.title) },
                recents = recents,
                onNavigate = { go(it) },
                onNewChat = { newChat() },
                onOpenChat = { openChat(it) },
                onDashboard = {
                    scope.launch { drawerState.close() }
                    showDashboard = true
                },
                onFeedback = {
                    scope.launch { drawerState.close() }
                    showFeedback = true
                },
                onLogout = {
                    scope.launch { drawerState.close() }
                    LogoutUi.confirm(context) {
                        FirebaseAuth.getInstance().signOut()
                        FirebaseAuth.getInstance().signInAnonymously()
                    }
                }
            )
        }
    ) {
        val drawerP by animateFloatAsState(
            targetValue = if (drawerState.targetValue == DrawerValue.Open) 1f else 0f,
            animationSpec = tween(600, easing = FastOutSlowInEasing),
            label = "drawerParallax"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = size.width * 0.08f * drawerP
                    scaleX = 1f - 0.06f * drawerP
                    scaleY = 1f - 0.06f * drawerP
                    shape = RoundedCornerShape((16f * drawerP).dp)
                    clip = drawerP > 0f
                }
                .background(Color.Black)
        ) {
            val bgP by androidx.compose.animation.core.animateFloatAsState(if (messages.isEmpty() && !isTyping) 0f else 1f, androidx.compose.animation.core.tween(700, easing = androidx.compose.animation.core.FastOutSlowInEasing), label = "chatBg")
            if (bgP < 1f) PremiumWaveBackground()
            if (bgP > 0f) androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(com.saltech.urdocs.R.drawable.chat_ai), null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize().drawWithContent {
                val c = androidx.compose.ui.geometry.Offset(size.width - 45.dp.toPx(), size.height - 45.dp.toPx())
                val circle = androidx.compose.ui.graphics.Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, kotlin.math.hypot(c.x, c.y) * bgP)) }
                clipPath(circle) { this@drawWithContent.drawContent() }
            })

            if (messages.isEmpty() && !isTyping) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(bottom = 90.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(44.dp, Alignment.CenterVertically)
                ) {
                    HomeChip(Icons.Outlined.Search, "Search a job near me", Color(0xFF4C8DFF), Color(0xFF5B7CFF), 0, drawerState.targetValue == DrawerValue.Open) { val chipUser = authUser; messages = messages + ChatMessage(if (chipUser == null || chipUser.isAnonymous) "You need to log in first luv🩵" else "What job and place are you looking for luv? Example: cashier in Cebu.", false) }
                    HomeChip(Icons.Outlined.Description, "Make a resume", Color(0xFF5B7CFF), Color(0xFF9B5BFF), 1, drawerState.targetValue == DrawerValue.Open) { messages = messages + ChatMessage("Just tap the 3 bars at the top luv, then find what you want, like Biodata, Resume, Letter, or Interview.", false) }
                    HomeChip(Icons.Outlined.Badge, "Make me a biodata", Color(0xFFA855D6), Color(0xFFE0508F), 2, drawerState.targetValue == DrawerValue.Open) { messages = messages + ChatMessage("Just tap the 3 bars at the top luv, then find what you want, like Biodata, Resume, Letter, or Interview.", false) }
                    HomeChip(Icons.Outlined.Mail, "Make me a letter", Color(0xFFE0508F), Color(0xFFFF3B5C), 3, drawerState.targetValue == DrawerValue.Open) { messages = messages + ChatMessage("Just tap the 3 bars at the top luv, then find what you want, like Biodata, Resume, Letter, or Interview.", false) }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 100.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(messages) { i, msg ->
                        HomeChatBubble(msg, onLogin = { onNavigate("login") })
                        if (!msg.isUser && !isTyping && i == messages.lastIndex && i > 0 && messages[i - 1].isUser) {
                            AiActionRow(
                                answer = msg.text,
                                question = messages[i - 1].text,
                                onRetry = {
                                    scope.launch {
                                        messages = messages.dropLast(1)
                                        if (history.isNotEmpty() && history.last().first == "model") history = history.dropLast(1)
                                        isTyping = true
                                        val r = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { UrAiRepo.ask(history, null, resumeCtx) }
                                        history = history + ("model" to r)
                                        isTyping = false
                                        val s = r.replace("###LETTER_START###", "").replace("###LETTER_END###", "").replace("###ASK_LANGUAGE###", "").replace("###ABUSE###", "").trim()
                                        messages = messages + ChatMessage((if (s.isBlank()) "..." else s) + (if (r.contains("###ABUSE###")) abuseTag else ""), false, sources = UrAiRepo.lastSources)
            ResumeFillStore.takeReady(resumeCtx.assets.list("templates")?.toSet() ?: emptySet())?.let { f ->
                kotlinx.coroutines.delay(900)
                onNavigate(if (f.startsWith("route:")) f.removePrefix("route:") else "ai_template/$f")
            }
                                    }
                                }
                            )
                        }
                    }
                    if (isTyping) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                HomeAvatar()
                                Spacer(Modifier.width(10.dp))
                                PremiumThinkingIndicator()
                            }
                        }
                    }
                }
            }

            val hbSource = remember { MutableInteractionSource() }

            val hbPressed by hbSource.collectIsPressedAsState()

            val hbScale by animateFloatAsState(if (hbPressed) 0.85f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium), label = "hbScale")

            // Hamburger
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 6.dp, top = 0.dp)
                    .size(48.dp)
                    .graphicsLayer { scaleX = hbScale; scaleY = hbScale }
                    .clip(CircleShape)
                    .clickable(interactionSource = hbSource, indication = LocalIndication.current) { scope.launch { drawerState.open() } },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = HcBlue, modifier = Modifier.size(28.dp))
            }

            attached?.let { uri ->
                Box(modifier = Modifier.align(Alignment.BottomStart).padding(start = 26.dp, bottom = 84.dp)) {
                    PickedThumb(uri, 68)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-6).dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2A2A2A))
                            .clickable { attached = null },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(14.dp)) }
                }
            }

            // Input bar
            HomeInputBar(
                input = inputState,
                hasAttach = attached != null,
                isTyping = isTyping,
                chatLocked = chatLocked,
                onAttach = { picker.launch("image/*") },
                onSend = { send(inputText) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

        }
    }
}

@Composable
private fun HomeChip(icon: ImageVector, label: String, accent: Color, accent2: Color, order: Int, open: Boolean, onClick: () -> Unit) {
    val p by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(350, delayMillis = order * 90, easing = FastOutSlowInEasing),
        label = "chipShrink"
    )
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth(0.58f)
            .height(56.dp)
            .graphicsLayer { scaleX = 1f - 0.2f * p; scaleY = 1f - 0.2f * p }
            .shadow(16.dp, shape, ambientColor = accent2, spotColor = accent)
            .clip(shape)
            .background(Color(0xFF0E1226))
            .border(1.5.dp, Brush.horizontalGradient(listOf(accent, accent2)), shape)
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun HomeAvatar() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .border(1.dp, Brush.verticalGradient(listOf(HcBlue, Color.Black)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = HcBlue, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun HomeChatBubble(msg: ChatMessage, onLogin: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!msg.isUser) {
            HomeAvatar()
            Spacer(Modifier.width(10.dp))
        }
        Column(
            modifier = if (msg.isUser && msg.imageUri == null) {
                Modifier
                    .widthIn(max = 260.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1E4FD6), Color(0xFF0D1440))))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            } else {
                Modifier.widthIn(max = 280.dp).padding(vertical = 4.dp)
            }
        ) {
            msg.imageUri?.let { TappableThumb(android.net.Uri.parse(it)) }
            if (msg.text.isNotBlank()) {
                if (msg.imageUri != null) Spacer(Modifier.height(6.dp))
                if (msg.isUser && msg.imageUri != null) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF1E4FD6), Color(0xFF0D1440))))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) { Text(msg.text, color = Color.White, fontSize = 14.sp) }
                } else {
                    LinkifiedText(msg.text)
                }
            }
            if (msg.sources.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                val uriHandler = rememberTabUriHandler()
                Text("Sources", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                msg.sources.take(4).forEach { src ->
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable { try { uriHandler.openUri(src.second) } catch (e: Exception) { } }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(src.first, color = Color.White, fontSize = 12.sp, maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
            if (msg.showLogin) {
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable { onLogin() }
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) { Text("Log in", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            }
        }
    }
}

@Composable
private fun PickedThumb(uri: android.net.Uri, sizeDp: Int) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val bmp by produceState<android.graphics.Bitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            }.getOrNull()
        }
    }
    Box(
        Modifier.size(sizeDp.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF16255E))
    ) {
        bmp?.let {
            Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}


private fun formatJobsText(place: String, jobs: List<com.saltech.urdocs.data.JobResult>): String {
    val junk = listOf("survey", "clubshop", "surveoo", "earn daily", "passive income", "crypto", "forex")
    val emailRx = Regex("[\\w.+-]+@[\\w-]+\\.[\\w.-]+")
    val phoneRx = Regex("(\\+?63|0)\\s?9\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{4}")
    val blocks = jobs
        .filter { j -> val t = (j.title + " " + j.snippet).lowercase(); junk.none { t.contains(it) } }
        .map { j ->
            val lines = j.snippet.split("\n").map { it.replace(Regex("[*_#]+"), "").trim() }.filter { it.isNotBlank() }
            val lugar = lines.firstOrNull { it.startsWith("Lugar:") }?.removePrefix("Lugar:")?.trim() ?: ""
            val emails = emailRx.findAll(j.snippet).map { it.value }.distinct().toList()
            val phones = phoneRx.findAll(j.snippet).map { it.value.trim() }.distinct().toList()
            val bullets = lines
                .filter { l -> !l.startsWith("Lugar:") && !l.startsWith("Posted:") && !l.startsWith("Contact:") &&
                    !emailRx.containsMatchIn(l) && !phoneRx.containsMatchIn(l) }
                .map { it.replace(Regex("^[^\\p{L}\\p{N}₱]+"), "").trim() }
                .filter { it.length > 3 }
                .take(5)
                .map { if (it.length > 110) it.take(110).trimEnd() + "..." else it }
            val head = (if (lugar.isNotBlank()) lugar + " - " else "") + j.title
            val sb = StringBuilder(head)
            bullets.forEach { sb.append("\n• ").append(it) }
            phones.forEach { sb.append("\n• contact: ").append(it) }
            emails.forEach { sb.append("\n• email: ").append(it) }
            if (j.link.isNotBlank()) sb.append("\nApply: ").append(j.link)
            Pair(phones.isNotEmpty() || emails.isNotEmpty(), sb.toString())
        }
        .sortedByDescending { it.first }
        .take(8)
        .mapIndexed { i, pr -> (i + 1).toString() + ". " + pr.second }
    if (blocks.isEmpty()) return "I couldn't find anything for " + place + " luv."
    val nice = place.split(" ").joinToString(" ") { w -> w.replaceFirstChar { c -> c.uppercase() } }
    return "Jobs in " + nice + ":\n\n" + blocks.joinToString("\n\n") +
        "\n\nCall first before applying so you don't waste your money and time."
}


private fun loadSavedChats(ctx: android.content.Context, uid: String): List<SavedChat> {
    return try {
        val raw = ctx.getSharedPreferences("home_chats_$uid", android.content.Context.MODE_PRIVATE)
            .getString("data", null) ?: return emptyList()
        val arr = org.json.JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val ms = o.getJSONArray("m")
            val hs = o.getJSONArray("h")
            SavedChat(
                o.getLong("id"),
                o.getString("t"),
                (0 until ms.length()).map { k ->
                    val m = ms.getJSONObject(k)
                    ChatMessage(text = m.getString("x"), isUser = m.getBoolean("u"), time = m.getString("tm"), imageUri = null)
                },
                (0 until hs.length()).map { k ->
                    val h = hs.getJSONArray(k)
                    Pair(h.getString(0), h.getString(1))
                }
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}

private fun persistChats(ctx: android.content.Context, uid: String, chats: List<SavedChat>) {
    try {
        val arr = org.json.JSONArray()
        chats.take(20).forEach { c ->
            val o = org.json.JSONObject()
            o.put("id", c.id)
            o.put("t", c.title)
            val ms = org.json.JSONArray()
            c.messages.forEach { m ->
                val mo = org.json.JSONObject()
                mo.put("x", m.text)
                mo.put("u", m.isUser)
                mo.put("tm", m.time)
                ms.put(mo)
            }
            o.put("m", ms)
            val hs = org.json.JSONArray()
            c.history.forEach { h -> hs.put(org.json.JSONArray().put(h.first).put(h.second)) }
            o.put("h", hs)
            arr.put(o)
        }
        val prefs = ctx.getSharedPreferences("home_chats_$uid", android.content.Context.MODE_PRIVATE)
        val raw = prefs.getString("data", null)
        if (raw == null && chats.isEmpty()) return
        val old = org.json.JSONArray(raw ?: "[]")
        val oldIds = (0 until old.length()).map { old.getJSONObject(it).getLong("id") }
        prefs.edit().putString("data", arr.toString()).apply()
        val cloud = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("users").document(uid).collection("chats")
        (0 until arr.length()).forEach { i ->
            val c = arr.getJSONObject(i)
            cloud.document(c.getLong("id").toString()).set(mapOf("data" to c.toString()))
        }
        val keep = chats.take(20).map { it.id }.toSet()
        oldIds.filter { it !in keep }.forEach { cloud.document(it.toString()).delete() }
    } catch (e: Exception) {
    }
}


@androidx.compose.runtime.Composable
private fun LinkifiedText(text: String) {
    val uriHandler = rememberTabUriHandler()
    val urlRegex = remember { Regex("https?://[^\\s]+") }
    val annotated = remember(text) { androidx.compose.ui.text.buildAnnotatedString {
        var last = 0
        urlRegex.findAll(text).forEach { m ->
            val url = m.value.trimEnd('.', ',', ')', ';', '!', '?')
            val start = m.range.first
            append(text.substring(last, start))
            pushStringAnnotation("URL", url)
            pushStyle(androidx.compose.ui.text.SpanStyle(
                color = Color(0xFF4DA3FF),
                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline))
            append(url)
            pop()
            pop()
            last = start + url.length
        }
        append(text.substring(last))
    } }
    androidx.compose.foundation.text.ClickableText(
        text = annotated,
        style = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp)
    ) { off ->
        annotated.getStringAnnotations("URL", off, off).firstOrNull()?.let { uriHandler.openUri(it.item) }
    }
}

@Composable
private fun TappableThumb(uri: android.net.Uri) {
    var zoom by remember { mutableStateOf(false) }
    Box(Modifier.clickable { zoom = true }) { PickedThumb(uri, 180) }
    if (zoom) androidx.compose.ui.window.Dialog(
        onDismissRequest = { zoom = false },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxWidth().clickable { zoom = false }) { PickedFull(uri) }
    }
}

@Composable
private fun PickedFull(uri: android.net.Uri) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val bmp by produceState<android.graphics.Bitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            }.getOrNull()
        }
    }
    bmp?.let {
        Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun HomeInputBar(
    input: androidx.compose.runtime.MutableState<String>,
    hasAttach: Boolean,
    isTyping: Boolean,
    chatLocked: Boolean,
    onAttach: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canSend = (input.value.isNotBlank() || hasAttach) && !isTyping && !chatLocked
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(HcInputBg)
            .border(1.2.dp, Brush.horizontalGradient(listOf(HcBlue, HcBlueDeep)), RoundedCornerShape(28.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Add, contentDescription = "Attach photo", tint = HcBlue,
            modifier = Modifier.size(28.dp).clip(CircleShape).clickable(enabled = !isTyping && !chatLocked) { onAttach() }
        )
        Spacer(Modifier.width(8.dp))
        TextField(
            value = input.value,
            onValueChange = { input.value = it },
            placeholder = { Text(if (chatLocked) "Chat locked. Start a new chat." else "Ask Anything You Want", color = HcGray, fontSize = 13.sp) },
            modifier = Modifier.weight(1f), enabled = !chatLocked,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences, imeAction = ImeAction.Default),
            
            maxLines = 6,
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (canSend) Brush.verticalGradient(listOf(HcBlue, Color(0xFF1E4FD6)))
                    else Brush.verticalGradient(listOf(Color(0xFF2A2A2A), Color(0xFF2A2A2A)))
                )
                .clickable(enabled = canSend) { onSend() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}
