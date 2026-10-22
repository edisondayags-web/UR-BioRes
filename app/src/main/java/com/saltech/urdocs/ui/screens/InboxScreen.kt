package com.saltech.urdocs.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class InboxItem(
    val id: Int, val kind: String, val title: String,
    val line1: String, val line2: String, val time: String,
    val unread: Boolean, val starred: Boolean
)

private fun kindColor(k: String) = when (k) {
    "like" -> Color(0xFFD50032)
    "comment" -> Color(0xFF8E24AA)
    "share" -> Color(0xFF00796B)
    "contact" -> Color(0xFF2E7D32)
    else -> Color(0xFF1E5BFF)
}

private fun kindIcon(k: String): ImageVector = when (k) {
    "like" -> Icons.Outlined.FavoriteBorder
    "comment" -> Icons.Outlined.ChatBubbleOutline
    "share" -> Icons.Outlined.Share
    "contact" -> Icons.Outlined.Phone
    else -> Icons.Outlined.Person
}

@Composable
private fun InboxPill(
    label: String, count: Int, icon: ImageVector, on: Boolean,
    modifier: Modifier, onClick: () -> Unit
) {
    val fg = if (on) Color.White else Color(0xFF8FA3C7)
    Row(
        modifier.height(46.dp).clip(RoundedCornerShape(23.dp))
            .then(
                if (on) Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF0A62FF), Color(0xFF2E8BFF))))
                else Modifier.background(Color(0xFF08122B)).border(1.dp, Color(0xFF16264A), RoundedCornerShape(23.dp))
            )
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        if (count > 0) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.size(22.dp).clip(CircleShape)
                    .background(if (on) Color(0x33FFFFFF) else Color(0xFF16264A)),
                contentAlignment = Alignment.Center
            ) { Text("$count", color = Color.White, fontSize = 12.sp) }
        }
    }
}

@Composable
fun InboxScreen(onHome: () -> Unit, onPost: () -> Unit, onChat: () -> Unit) {
    BackHandler { onHome() }
    val all = remember {
        mutableStateListOf(
            InboxItem(1, "system", "System", "Welcome to URJobRes!", "Dito mo makikita ang likes, comments at shares.", "11:38 AM", true, false),
            InboxItem(2, "like", "New like", "Someone liked your post", "Your job post is getting attention.", "10:24 AM", true, false),
            InboxItem(3, "comment", "New comment", "Someone commented on your post", "Tingnan kung ano ang sinabi nila.", "Yesterday", true, false),
            InboxItem(4, "share", "Post shared", "Your post was shared", "Mas maraming makakakita nito.", "Yesterday", true, false),
            InboxItem(5, "contact", "Contact", "Someone tapped Contact", "May interesado sa trabaho mo.", "Mon", true, false)
        )
    }
    var tab by remember { mutableStateOf(0) }
    var q by remember { mutableStateOf("") }
    val shown = all.filter {
        (tab == 0 || (tab == 1 && it.unread) || (tab == 2 && it.starred)) &&
            (q.isBlank() || (it.title + " " + it.line1).contains(q, true))
    }
    fun upd(id: Int, f: (InboxItem) -> InboxItem) {
        val i = all.indexOfFirst { it.id == id }
        if (i >= 0) all[i] = f(all[i])
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF030A1E))) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, null, tint = Color(0xFF2E8BFF), modifier = Modifier.size(44.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Inbox", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Your conversations, all in one place", color = Color(0xFF8FA3C7), fontSize = 14.sp)
                }
                Icon(Icons.Outlined.Edit, null, tint = Color(0xFF2E8BFF), modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF08122B))
                    .border(1.dp, Color(0xFF16264A), RoundedCornerShape(26.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, null, tint = Color(0xFF8FA3C7), modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                    cursorBrush = SolidColor(Color(0xFF2E8BFF)),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        Box {
                            if (q.isEmpty()) Text("Search messages...", color = Color(0xFF55607A), fontSize = 16.sp)
                            inner()
                        }
                    }
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InboxPill("All", all.size, Icons.Outlined.ChatBubbleOutline, tab == 0, Modifier.weight(1f)) { tab = 0 }
                InboxPill("Unread", all.count { it.unread }, Icons.Outlined.People, tab == 1, Modifier.weight(1.2f)) { tab = 1 }
                InboxPill("Starred", 0, Icons.Outlined.Star, tab == 2, Modifier.weight(1.1f)) { tab = 2 }
            }
            Spacer(Modifier.height(12.dp))
            if (shown.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Wala pa dito luv.", color = Color(0xFF8FA3C7), fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { it ->
                        val c = kindColor(it.kind)
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF08122B))
                                .border(1.dp, Color(0xFF16264A), RoundedCornerShape(18.dp))
                                .clickable { upd(it.id) { x -> x.copy(unread = false) } }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(54.dp).clip(CircleShape)
                                    .background(c.copy(alpha = 0.25f))
                                    .border(2.dp, c, CircleShape),
                                contentAlignment = Alignment.Center
                            ) { Icon(kindIcon(it.kind), null, tint = Color.White, modifier = Modifier.size(26.dp)) }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(it.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f), maxLines = 1)
                                    Text(it.time, color = Color(0xFF8FA3C7), fontSize = 12.sp)
                                }
                                Text(it.line1, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(it.line2, color = Color(0xFF6F8AC4), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(10.dp))
                            if (it.unread) {
                                Box(
                                    Modifier.size(26.dp).clip(CircleShape).background(Color(0xFF0A62FF)),
                                    contentAlignment = Alignment.Center
                                ) { Text("1", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                            } else {
                                Icon(
                                    if (it.starred) Icons.Outlined.Star else Icons.Outlined.StarBorder, null,
                                    tint = Color(0xFF2E8BFF),
                                    modifier = Modifier.size(26.dp).clickable { upd(it.id) { x -> x.copy(starred = !x.starred) } }
                                )
                            }
                        }
                    }
                }
            }
        }
        AppBottomBar(
            selected = "inbox",
            modifier = Modifier.align(Alignment.BottomCenter),
            onPost = onPost, onChat = onChat, onHome = onHome
        )
    }
}
