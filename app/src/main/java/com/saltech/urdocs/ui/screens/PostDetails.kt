package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore

@Composable
internal fun FeedBodySheet(title: String, sub: String, body: String, expires: String, nick: String = "", image: String = "", ownerUid: String = "", onContact: () -> Unit = {}, onClose: () -> Unit) {
    val uri = LocalUriHandler.current
    var badge by remember(ownerUid) { mutableStateOf(false) }
    LaunchedEffect(ownerUid) {
        if (ownerUid.isNotBlank()) FirebaseFirestore.getInstance().collection("users").document(ownerUid).get().addOnSuccessListener { badge = BadgeUtil.on(it) }
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF1A1B1F))) {
            Image(painterResource(com.saltech.urdocs.R.drawable.post_bg), null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(nick, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f, fill = false))
                            if (badge) { Spacer(Modifier.width(6.dp)); VerifiedBadge(20.dp, gold = rememberIsGold(ownerUid)) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.width(48.dp).height(1.dp).background(Color.White))
                            Icon(Icons.Filled.Favorite, null, tint = Color(0xFF3D8BFF), modifier = Modifier.size(16.dp))
                            Box(Modifier.width(48.dp).height(1.dp).background(Color.White))
                        }
                    }
                    if (image.isNotBlank()) coil.compose.AsyncImage(model = image, contentDescription = null, contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = 340.dp).clip(RoundedCornerShape(16.dp)))
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                        Box(Modifier.width(60.dp).height(3.dp).background(Brush.horizontalGradient(listOf(Color(0xFF2E8BFF), Color(0xFFA846FF)))))
                        Spacer(Modifier.height(8.dp))
                        Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(sub, color = Color(0xFF9FB0CC), fontSize = 13.sp)
                        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp).height(1.dp).background(Color(0x33FFFFFF)))
                        body.split("\n").forEach { line ->
                            val l = line.lowercase()
                            val icon = when {
                                l.contains("vacancy") -> Icons.Outlined.WorkOutline
                                Regex("(january|february|march|april|may|june|july|august|september|october|november|december)\\s+\\d").containsMatchIn(l) -> Icons.Outlined.DateRange
                                l.contains("office") || l.contains("floor") || l.contains("building") -> Icons.Outlined.LocationOn
                                else -> null
                            }
                            if (line.isBlank()) Spacer(Modifier.height(12.dp))
                            else Row(Modifier.padding(vertical = 3.dp)) {
                                if (icon != null) {
                                    Box(Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF26282F)), contentAlignment = Alignment.Center) {
                                        Icon(icon, null, tint = Color(0xFFAAB6FF), modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(10.dp))
                                }
                                val t = sheetLinkify(line)
                                ClickableText(t, style = TextStyle(color = Color(0xFFE3E9F7), fontSize = 14.sp, lineHeight = 21.sp),
                                    onClick = { o -> t.getStringAnnotations("URL", o, o).firstOrNull()?.let { runCatching { uri.openUri(it.item) } } })
                            }
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(50.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF2E8BFF), Color(0xFF0D55C9)))).clickable { onContact() }, contentAlignment = Alignment.Center) {
                    Text("Contact", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text(expires, color = Color(0xFFFF4D4D), fontSize = 12.sp, modifier = Modifier.padding(vertical = 10.dp))
            }
        }
    }
}
