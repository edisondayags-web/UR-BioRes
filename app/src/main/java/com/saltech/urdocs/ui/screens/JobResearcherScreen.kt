package com.saltech.urdocs.ui.screens

import androidx.compose.material.icons.filled.Menu
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import com.saltech.urdocs.ui.components.PremiumThinkingIndicator
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.saltech.urdocs.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saltech.urdocs.data.GeminiRepository
import com.saltech.urdocs.data.JobResult
import com.saltech.urdocs.data.SerperRepository
import com.saltech.urdocs.data.JobsFirestoreRepository
import androidx.compose.ui.platform.LocalUriHandler
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

private val JrBlue = Color(0xFF4C8DFF)
private val JrBlueDeep = Color(0xFF16255E)
private val JrBlueDark = Color(0xFF060B18)
private val JrGray = Color(0xFF9A9A9A)
private val JrUserBubble = Color(0xFF1E4FD6)

data class JrChatMessage(
    val text: String,
    val isUser: Boolean,
    val time: String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()),
    val jobs: List<JobResult> = emptyList()
)

@Composable
fun JobResearcherScreen(
    onBack: () -> Unit,
    repository: GeminiRepository = remember { GeminiRepository() }
) {
    JobResearcherScreenOriginal(onBack = onBack, repository = repository)
}

@Composable
private fun JobResearcherScreenOriginal(
    onBack: () -> Unit,
    repository: GeminiRepository = remember { GeminiRepository() }
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var messages by remember { mutableStateOf(listOf<JrChatMessage>()) }
    var history by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var inputText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }
    var searchPlace by remember { mutableStateOf("") }
    var started by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("jr_moderation", android.content.Context.MODE_PRIVATE) }
    var strikeCount by remember { mutableStateOf(prefs.getInt("strike_count", 0)) }
    var blockedUntil by remember { mutableStateOf(prefs.getLong("blocked_until", 0L)) }
    var moderationNotice by remember { mutableStateOf<String?>(null) }

    var rateWindowStart by remember { mutableStateOf(prefs.getLong("rate_window_start", 0L)) }
    var rateMessageCount by remember { mutableStateOf(prefs.getInt("rate_message_count", 0)) }
    val maxMessagesPerWindow = 10
    val rateWindowDurationMillis = 24 * 60 * 60 * 1000L

    fun formatUnblockTime(millis: Long): String {
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        return sdf.format(java.util.Date(millis))
    }

    val badWords = listOf(
        "putangina", "putang ina", "tangina", "pakshet", "pakyu", "gago", "gaga",
        "tarantado", "ulol", "bobo", "inutil", "hayop", "hayup", "leche",
        "puta", "kupal", "peste", "bwisit", "punyeta", "letse",
        "fuck", "shit", "bitch", "asshole", "bastard", "cunt", "dick", "slut"
    )

    fun containsProfanity(text: String): Boolean {
        val lower = text.lowercase()
        return badWords.any { lower.contains(it) }
    }

    fun isCurrentlyBlocked(): Boolean {
        return System.currentTimeMillis() < blockedUntil
    }

    fun addMessage(text: String, isUser: Boolean, jobs: List<JobResult> = emptyList()) {
        messages = messages + JrChatMessage(text = text, isUser = isUser, jobs = jobs)
    }

    fun handleUserInput(text: String) {
        if (text.isBlank() || isTyping) return

        if (isCurrentlyBlocked()) {
            moderationNotice = "Naka-block ka pa hanggang ${formatUnblockTime(blockedUntil)}. Balik ka na lang dito luv pagdating ng oras na 'yan 🩵"
            return
        }

        if (containsProfanity(text)) {
            strikeCount += 1
            prefs.edit().putInt("strike_count", strikeCount).apply()

            when {
                strikeCount == 1 -> {
                    moderationNotice = "Mag-ingat sa pananalita luv. Ito ang unang warning mo."
                }
                strikeCount == 2 -> {
                    moderationNotice = "Pangalawang warning na 'to. Kapag inulit mo pa, ma-block ka ng 2 araw."
                }
                strikeCount >= 3 -> {
                    val blockDurationMillis = 2 * 24 * 60 * 60 * 1000L
                    blockedUntil = System.currentTimeMillis() + blockDurationMillis
                    prefs.edit()
                        .putLong("blocked_until", blockedUntil)
                        .putInt("strike_count", 0)
                        .apply()
                    strikeCount = 0
                    moderationNotice = "Balik ka na lang dito luv ng ${formatUnblockTime(blockedUntil)}, baka sa oras na 'yan ay maganda na ulit ang mood mo 🩵"
                }
            }
            inputText = ""
            return
        }

        val now = System.currentTimeMillis()
        if (now - rateWindowStart > rateWindowDurationMillis) {
            rateWindowStart = now
            rateMessageCount = 0
            prefs.edit().putLong("rate_window_start", rateWindowStart).putInt("rate_message_count", 0).apply()
        }
        if (rateMessageCount >= maxMessagesPerWindow) {
            val resetTime = rateWindowStart + rateWindowDurationMillis
            moderationNotice = "Marami ka nang tinatanong luv! Balik ka na lang dito ng ${formatUnblockTime(resetTime)} 🩵"
            inputText = ""
            return
        }
        rateMessageCount += 1
        prefs.edit().putInt("rate_message_count", rateMessageCount).apply()

        moderationNotice = null
        addMessage(text, isUser = true)
        val updatedHistory = history + ("user" to text)
        history = updatedHistory
        inputText = ""
        searchPlace = text.trim()
        isTyping = true
        scope.launch {
            val place = text.trim()
            val jobs = JobsFirestoreRepository.searchJobs(place)
            val reply = if (jobs.isEmpty()) {
                "Wala akong makita para sa \"$place\" luv. Subukan mo ang ibang province, hal. Bukidnon, Cebu o Davao del Sur \uD83E\uDE75"
            } else {
                "May nakita ako para sa $place luv. \uD83E\uDE75"
            }
            addMessage(reply, isUser = false, jobs = jobs)
            history = history + ("model" to reply)
            isTyping = false
        }
    }

    LaunchedEffect(Unit) {
        if (!started) {
            started = true
            addMessage("Hi luv! Anong province mo? Hal. Bukidnon, Cebu o Davao del Sur, para mahanapan kita ng hiring \uD83E\uDE75", isUser = false)
        }
    }

    LaunchedEffect(messages.size, isTyping) {
        val lastIndex = messages.size - 1 + if (isTyping) 1 else 0
        if (lastIndex >= 0) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PremiumWaveBackground()

        AnimatedVisibility(
            visible = messages.isEmpty() && !isTyping,
            enter = fadeIn(animationSpec = tween(500)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(painter = painterResource(R.drawable.ic_brain_thinking), contentDescription = null, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    "Hello luv have\nA great day",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 110.dp, bottom = 72.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(messages, key = { it.time + it.text.hashCode() }) { msg ->
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { visible = true }
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = tween(400, easing = LinearOutSlowInEasing))
                ) {
                    JrChatBubble(msg)
                }
            }
            if (isTyping) {
                item { JrThinkingBubble(searchPlace) }
            }
        }

        Box(
            modifier = Modifier
                .padding(16.dp)
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Brush.verticalGradient(listOf(JrBlue, Color.Black)), RoundedCornerShape(12.dp))
                .clickable { DrawerSignal.openRequested = true; onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = JrBlue)
        }

        moderationNotice?.let { notice ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 78.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFB00020).copy(alpha = 0.92f))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    notice,
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .shadow(18.dp, RoundedCornerShape(28.dp), ambientColor = JrBlue, spotColor = JrBlue)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF0C0F16))
                .border(BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(JrBlue, JrBlueDeep))), RoundedCornerShape(28.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.AttachFile, contentDescription = null, tint = JrBlue, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                enabled = !isCurrentlyBlocked(),
                placeholder = { Text(if (isCurrentlyBlocked()) "Naka-block ka pansamantala..." else "Type your city or province...", color = JrGray, fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrentlyBlocked()) Brush.verticalGradient(listOf(Color.Gray, Color.DarkGray))
                        else Brush.verticalGradient(listOf(JrBlue, JrBlueDeep))
                    )
                    .clickable(enabled = !isCurrentlyBlocked()) { handleUserInput(inputText) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun JrChatBubble(msg: JrChatMessage) {
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!msg.isUser) {
            JrAssistantAvatar()
            Spacer(Modifier.width(10.dp))
        }
        Column(
            modifier = if (msg.isUser) {
                Modifier.widthIn(max = 260.dp).clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(JrUserBubble, Color(0xFF0D1440))))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            } else {
                Modifier.widthIn(max = 280.dp).padding(vertical = 4.dp)
            }
        ) {
            Text(msg.text, color = Color.White, fontSize = 14.sp)
            JrJobList(msg.jobs)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(msg.time, color = if (msg.isUser) Color(0xFFB9CBFF).copy(alpha = 0.7f) else JrGray, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun JrThinkingBubble(place: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        JrAssistantAvatar()
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier) {
            Text(
                if (place.isBlank()) "Searching for jobs..." else "Searching for jobs in " + place.split(" ").joinToString(" ") { w -> w.replaceFirstChar { ch -> ch.uppercase() } } + "...",
                color = JrGray, fontSize = 14.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}

@Composable
private fun JrAnimatedChatBackground(isTyping: Boolean) {
    val transition = rememberInfiniteTransition(label = "bgPulse")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isTyping) 1400 else 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgPulseValue"
    )
    val baseIntensity = if (isTyping) 0.25f else 0.12f
    val intensity = baseIntensity + pulse * 0.08f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black,
                        JrBlueDark,
                        JrBlueDeep.copy(alpha = intensity),
                        JrBlue.copy(alpha = intensity * 0.9f)
                    )
                )
            )
    )
}

@Composable
private fun JrThinkingIndicator() {
    PremiumThinkingIndicator()
}

@Composable
private fun JrWavingText(text: String, color: Color) {
    val transition = rememberInfiniteTransition(label = "wave")
    Row {
        text.forEachIndexed { i, ch ->
            val offsetY by transition.animateFloat(
                initialValue = 0f, targetValue = -4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, delayMillis = i * 60, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ), label = "wave$i"
            )
            Text(
                ch.toString(),
                color = color,
                fontSize = 12.sp,
                modifier = Modifier.offset(y = offsetY.dp)
            )
        }
    }
}

@Composable
private fun JrTypingDots() {
    val transition = rememberInfiniteTransition(label = "typing")
    Row {
        repeat(3) { i ->
            val scaleAnim by transition.animateFloat(
                initialValue = 0.6f, targetValue = 1.3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, delayMillis = i * 120),
                    repeatMode = RepeatMode.Reverse
                ), label = "dot$i"
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .size(6.dp)
                    .scale(scaleAnim)
                    .clip(CircleShape)
                    .background(JrBlue)
            )
        }
    }
}

@Composable
private fun JrAssistantAvatar() {
    Box(
        modifier = Modifier.size(34.dp).clip(CircleShape)
            .border(1.dp, Brush.verticalGradient(listOf(JrBlue, Color.Black)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.WorkOutline, contentDescription = null, tint = JrBlue, modifier = Modifier.size(16.dp))
    }
}



private data class JrItem(
    val job: JobResult, val place: String,
    val phones: List<String>, val emails: List<String>, val bullets: List<String>
)

@Composable
private fun JrJobList(jobs: List<JobResult>) {
    val uriHandler = LocalUriHandler.current
    val junk = listOf("survey", "clubshop", "surveoo", "earn daily", "passive income", "crypto", "forex")
    val emailRx = Regex("[\\w.+-]+@[\\w-]+\\.[\\w.-]+")
    val phoneRx = Regex("(\\+?63|0)\\s?9\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{4}")
    val items = jobs
        .filter { j -> val t = (j.title + " " + j.snippet).lowercase(); junk.none { t.contains(it) } }
        .map { j ->
            val lines = j.snippet.split("\n").map { it.replace(Regex("[*_#]+"), "").trim() }.filter { it.isNotBlank() }
            val place = lines.firstOrNull { it.startsWith("Lugar:") }?.removePrefix("Lugar:")?.trim() ?: ""
            val emails = emailRx.findAll(j.snippet).map { it.value }.distinct().toList()
            val phones = phoneRx.findAll(j.snippet).map { it.value.trim() }.distinct().toList()
            val bullets = lines
                .filter { l -> !l.startsWith("Lugar:") && !l.startsWith("Posted:") && !l.startsWith("Contact:") &&
                    !emailRx.containsMatchIn(l) && !phoneRx.containsMatchIn(l) }
                .map { it.replace(Regex("^[^\\p{L}\\p{N}₱]+"), "").trim() }
                .filter { it.length > 3 }
                .take(5)
                .map { if (it.length > 110) it.take(110).trimEnd() + "..." else it }
            JrItem(j, place, phones, emails, bullets)
        }
        .sortedByDescending { it.phones.isNotEmpty() || it.emails.isNotEmpty() }
        .take(8)
    Column(modifier = Modifier.fillMaxWidth()) {
        items.forEachIndexed { i, item ->
            Spacer(Modifier.height(14.dp))
            val head = (i + 1).toString() + ". " + (if (item.place.isNotBlank()) item.place + " - " else "") + item.job.title
            Text(head, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            item.bullets.forEach { b ->
                Text("• " + b, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            }
            item.phones.forEach { Text("• contact: " + it, color = Color(0xFF7CE0A3), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)) }
            item.emails.forEach { Text("• email: " + it, color = Color(0xFF7CE0A3), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)) }
            if (item.job.link.isNotBlank()) {
                Text("Apply", color = JrBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp).clickable { uriHandler.openUri(item.job.link) })
            }
        }
        if (items.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text("Tawagan muna bago ka mag-tap ng Apply para di masayang ang pera at oras mo.", color = JrGray, fontSize = 11.sp)
        }
    }
}
