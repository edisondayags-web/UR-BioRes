package com.saltech.urdocs.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun InviteChallenge(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val uid = JobSocial.uid() ?: "guest"
    val prefs = remember { ctx.getSharedPreferences("invite_challenge", Context.MODE_PRIVATE) }
    var start by remember {
        mutableStateOf(prefs.getLong("start_$uid", 0L).let { if (it == 0L) System.currentTimeMillis().also { n -> prefs.edit().putLong("start_$uid", n).apply() } else it })
    }
    val dayMs = 86_400_000L
    val leftMs = start + 30 * dayMs - System.currentTimeMillis()
    val expired = leftMs <= 0
    val days = ((leftMs + dayMs - 1) / dayMs).toInt()
    val urgent = !expired && days <= 3
    var go by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(300); go = true }
    val appear by animateFloatAsState(if (go) 1f else 0f, tween(500), label = "ap")
    val pulse by rememberInfiniteTransition(label = "p").animateFloat(1f, 0.55f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "pa")
    val code = uid.take(6).uppercase()
    val pillBg = when { expired -> Color(0xFF1A1F33); urgent -> Color(0xFF3A0F14); else -> Color(0xFF0A1A4A) }
    val pillBorder = when { expired -> Color(0xFF5A6585); urgent -> Color(0xFFFF4D4D); else -> Color(0xFF2563EB) }
    val pillText = when { expired -> "Expired. Your progress is saved"; urgent -> "$days days left to complete"; else -> "$days days left to complete" }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF050B1E)).statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
            Column(Modifier.graphicsLayer { alpha = appear; translationY = (1f - appear) * 40f }) {
                Icon(Icons.Outlined.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(26.dp).clickable { onClose() })
                Spacer(Modifier.height(14.dp))
                Text("Invite 10 friends,\nearn ₱500", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Medium, lineHeight = 30.sp)
                Spacer(Modifier.height(4.dp))
                Text(if (expired) "Challenge ended" else "Challenge expires in 30 days", color = Color(0xFF8FA3CC), fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.graphicsLayer { alpha = if (urgent) pulse else 1f }
                        .clip(RoundedCornerShape(20.dp)).background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Schedule, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(pillText, color = Color.White, fontSize = 14.sp)
                }
                Spacer(Modifier.height(22.dp))
                Text("Criteria", color = Color(0xFF8FA3CC), fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                IcRow("1. Invite 10 friends", 0, 10, go)
                IcRow("2. 2 buy Blue Badge", 0, 2, go)
                IcRow("3. 5 post a real job", 0, 5, go)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.VerifiedUser, null, tint = Color(0xFF8FA3CC), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("4. No fake or duplicate accounts", color = Color.White, fontSize = 14.sp)
                }
            }
            Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(46.dp)
                    .clip(RoundedCornerShape(23.dp)).background(if (expired) Color(0xFFE0262F) else Color(0xFF2563EB))
                    .clickable {
                        if (expired) {
                            start = System.currentTimeMillis()
                            prefs.edit().putLong("start_$uid", start).apply()
                        } else {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Join me on UR JobRes! Use my invite code: $code")
                            }
                            ctx.startActivity(Intent.createChooser(send, "Invite friends").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                if (!expired) { Icon(Icons.Outlined.Share, null, tint = Color.White, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
                Text(if (expired) "Restart challenge" else "Share invite code", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun IcRow(label: String, cur: Int, max: Int, go: Boolean) {
    val f by animateFloatAsState(if (go) cur.toFloat() / max else 0f, tween(900), label = "bar")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White, fontSize = 14.sp)
        Text("$cur / $max", color = Color.White, fontSize = 14.sp)
    }
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF14336E))) {
        Box(Modifier.fillMaxWidth(f).fillMaxHeight().background(Color(0xFF2563EB)))
    }
    Spacer(Modifier.height(14.dp))
}
