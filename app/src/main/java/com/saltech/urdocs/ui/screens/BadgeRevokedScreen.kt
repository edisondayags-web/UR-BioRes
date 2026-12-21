package com.saltech.urdocs.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val RvRed = Color(0xFFFF5A64)
private val RvMuted = Color(0xFF8A9BC0)

private fun rvMail(ctx: Context, subject: String) {
    val uri = Uri.parse("mailto:edisondayags@gmail.com,edisondayaguit@gmail.com?subject=" + Uri.encode(subject))
    try { ctx.startActivity(Intent(Intent.ACTION_SENDTO, uri)) }
    catch (e: Exception) { Toast.makeText(ctx, "Email us: edisondayags@gmail.com or edisondayaguit@gmail.com", Toast.LENGTH_LONG).show() }
}

@Composable
internal fun BadgeRevokedScreen(reason: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF02040C))) {
            Canvas(Modifier.fillMaxSize()) {
                for (i in 0..5) {
                    drawCircle(Color(0x22FF3344), size.width * 0.5f + i * 8.dp.toPx(), Offset(size.width * 0.1f, -size.width * 0.3f), style = Stroke(1.dp.toPx()))
                }
            }
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF0A1228)).border(1.dp, Color(0xFF1B2A4F), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SAL-TECH", color = RvMuted, fontSize = 11.sp, letterSpacing = 2.sp)
                        Text("Badge Status", color = Color.White, fontSize = 19.sp)
                    }
                    Spacer(Modifier.width(42.dp))
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(140.dp).background(Brush.radialGradient(listOf(Color(0x99C2182B), Color.Transparent))), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(90.dp).background(Color(0xFF2A0710), CircleShape).border(5.dp, Color(0x66A01826), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.GppMaybe, null, tint = RvRed, modifier = Modifier.size(54.dp))
                        }
                    }
                    Text("Badge revoked", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Your blue badge was removed\nfrom your account.", color = RvMuted, fontSize = 15.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFF26080F)).border(1.dp, Color(0xFF6E1C26), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = RvRed, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Blue Badge • Verified Status", color = RvRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(18.dp))
                    val card = RoundedCornerShape(18.dp)
                    Column(Modifier.fillMaxWidth().clip(card).background(Brush.linearGradient(listOf(Color(0xFF2A0A16), Color(0xFF07122A), Color(0xFF07122A)))).border(1.dp, Color(0xFF3A1C30), card).padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(34.dp).background(Color(0xFF3A0E18), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.VisibilityOff, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text("REASON FOR REMOVAL", color = RvMuted, fontSize = 12.sp, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
                            Text("Removed", color = Color(0xFFFFB3B8), fontSize = 12.sp, modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFF3A0E18)).padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(reason.ifBlank { "No reason given" }, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.width(40.dp).height(3.dp).background(RvRed))
                        Spacer(Modifier.height(8.dp))
                        Text("An admin removed your badge for this reason.", color = RvMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth().border(1.dp, Color(0xFF16264A), RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Shield, null, tint = RvMuted, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Badge removed effective immediately", color = Color.White, fontSize = 13.sp)
                                Text("You will no longer appear as verified.", color = RvMuted, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Column(Modifier.fillMaxWidth().clip(card).background(Color(0xFF07122A)).border(1.dp, Color(0xFF16264A), card)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, null, tint = Color(0xFF3D8BFF))
                            Spacer(Modifier.width(12.dp))
                            Text("What happens next", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        }
                        RvStep("1", "Loss of verified badge", "Your profile will no longer show the blue badge.")
                        RvStep("2", "No badge on posts", "Your posts will no longer show the blue badge.")
                        RvStep("3", "You may appeal", "If you believe this was a mistake, you can email us for review.")
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, null, tint = RvMuted, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("This action helps keep Sal-Tech safe\nand trusted for everyone.", color = RvMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val btn = RoundedCornerShape(14.dp)
                    Row(Modifier.fillMaxWidth()) {
                        Box(Modifier.weight(1f).height(48.dp).clip(btn).background(Color(0xFF060C1E)).border(1.dp, Color(0xFF1B2A4F), btn).clickable { onClose() }, contentAlignment = Alignment.Center) {
                            Text("Close", color = RvMuted, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Row(Modifier.weight(1f).height(48.dp).clip(btn).background(Brush.verticalGradient(listOf(Color(0xFF1593FF), Color(0xFF0A55C8)))).clickable { rvMail(ctx, "Blue badge appeal") }, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.VerifiedUser, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Appeal Badge", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(Modifier.padding(top = 10.dp).clickable { rvMail(ctx, "Blue badge support") }.padding(6.dp)) {
                        Text("Need help? ", color = RvMuted, fontSize = 13.sp)
                        Text("Contact Support", color = Color(0xFF3D8BFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RvStep(n: String, title: String, sub: String) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF12224A)))
    Row(Modifier.fillMaxWidth().padding(14.dp)) {
        Box(Modifier.size(32.dp).background(Color(0xFF0A1C45), CircleShape), contentAlignment = Alignment.Center) {
            Text(n, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = RvMuted, fontSize = 12.sp)
        }
    }
}
