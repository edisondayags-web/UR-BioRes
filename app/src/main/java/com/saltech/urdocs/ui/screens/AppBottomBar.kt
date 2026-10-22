package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class BarTab(val key: String, val label: String, val icon: ImageVector)

@Composable
fun AppBottomBar(
    selected: String,
    modifier: Modifier = Modifier,
    onPost: () -> Unit = {},
    onChat: () -> Unit = {},
    onHome: () -> Unit = {},
    onInbox: () -> Unit = {},
    onProfile: () -> Unit = {}
) {
    val tabs = listOf(
        BarTab("post", "Post A Job", Icons.Outlined.WorkOutline),
        BarTab("chat", "Chat with AI", Icons.Outlined.ChatBubbleOutline),
        BarTab("home", "Home", Icons.Outlined.Home),
        BarTab("inbox", "Inbox", Icons.Outlined.Inbox),
        BarTab("profile", "Profile", Icons.Outlined.Person)
    )
    Row(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color(0xFF030A1E))
            .navigationBarsPadding()
            .height(64.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { t ->
            val on = t.key == selected
            val c = if (on) Color(0xFF2E8BFF) else Color(0xFF8FA3C7)
            Column(
                Modifier.weight(1f).fillMaxHeight().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    when (t.key) {
                        "post" -> onPost()
                        "chat" -> onChat()
                        "home" -> onHome()
                        "inbox" -> onInbox()
                        else -> onProfile()
                    }
                },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(t.icon, null, tint = c, modifier = Modifier.size(24.dp))
                Text(t.label, color = c, fontSize = 11.sp, maxLines = 1,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                Box(Modifier.padding(top = 3.dp).width(28.dp).height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (on) c else Color.Transparent))
            }
        }
    }
}
