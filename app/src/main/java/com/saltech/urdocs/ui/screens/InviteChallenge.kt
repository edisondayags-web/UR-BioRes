package com.saltech.urdocs.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.outlined.ConfirmationNumber
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun InviteChallenge(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val uid = JobSocial.uid() ?: "guest"
    val db = remember { FirebaseFirestore.getInstance() }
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
    var inv by remember { mutableStateOf(0) }
    var bdg by remember { mutableStateOf(0) }
    var jobsN by remember { mutableStateOf(0) }
    var friends by remember { mutableStateOf<List<String>>(emptyList()) }
    var status by remember { mutableStateOf<String?>(null) }
    var hasInviter by remember { mutableStateOf(true) }
    var codeIn by remember { mutableStateOf((JobSocial.pendingInviteCode ?: "").uppercase().take(12)) }
    androidx.compose.runtime.LaunchedEffect(Unit) { JobSocial.pendingInviteCode = null }
    var codeMsg by remember { mutableStateOf("") }
    var gcash by remember { mutableStateOf("") }
    var gname by remember { mutableStateOf("") }
    var claimErr by remember { mutableStateOf("") }
    LaunchedEffect(uid, start) {
        if (uid == "guest") return@LaunchedEffect
        db.collection("users").document(uid).set(mapOf("inviteCode" to code), SetOptions.merge())
        db.collection("devices").document(urDevHash(ctx)).get().addOnSuccessListener { d -> if (!d.exists()) db.collection("devices").document(urDevHash(ctx)).set(mapOf("uid" to uid, "at" to System.currentTimeMillis())) }
        db.collection("invites").document(uid).get().addOnSuccessListener { hasInviter = it.exists() }
        db.collection("invite_claims").document(uid).get().addOnSuccessListener { status = it.getString("status") ?: "" }
        db.collection("invites").whereEqualTo("inviterUid", uid).get().addOnSuccessListener { sn ->
            val ids = sn.documents.filter { (it.getLong("at") ?: 0L) >= start }.map { it.id }
            inv = ids.size
            friends = ids
            var left = ids.size
            var b = 0
            var j = 0
            fun fin() { left--; if (left == 0) { bdg = b; jobsN = j } }
            ids.forEach { f ->
                db.collection("users").document(f).get().addOnSuccessListener { u ->
                    if (BadgeUtil.on(u)) b++
                    db.collection("jobs").whereEqualTo("ownerUid", f).limit(1).get()
                        .addOnSuccessListener { js -> if (!js.isEmpty) j++; fin() }
                        .addOnFailureListener { fin() }
                }.addOnFailureListener { fin() }
            }
        }
    }
    val done = inv >= 10 && bdg >= 2 && jobsN >= 5
    LaunchedEffect(done, status) {
        if (done && status == "") {
            db.collection("invite_claims").document(uid).set(hashMapOf<String, Any>(
                "uid" to uid, "name" to JobSocial.myName().take(30), "invited" to inv, "badge" to bdg, "jobs" to jobsN,
                "friends" to friends.take(10), "status" to "ready", "createdAt" to FieldValue.serverTimestamp()
            )).addOnSuccessListener { status = "ready" }
        }
    }
    val pillBg = when { expired -> Color(0xFF1A1F33); urgent -> Color(0xFF3A0F14); else -> Color(0xFF0A1A4A) }
    val pillBorder = when { expired -> Color(0xFF5A6585); urgent -> Color(0xFFFF4D4D); else -> Color(0xFF2563EB) }
    val pillText = if (expired) "Expired. Your progress is saved" else "$days days left to complete"
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF040A1F), Color(0xFF061440), Color(0xFF030814))))
            .drawBehind {
                drawRect(Brush.radialGradient(listOf(Color(0x662F6BFF), Color.Transparent), center = Offset(size.width * 0.85f, size.height * 0.10f), radius = size.width * 0.9f))
                drawRect(Brush.radialGradient(listOf(Color(0x552563EB), Color.Transparent), center = Offset(size.width * 0.5f, size.height), radius = size.width * 1.0f))
                val r = java.util.Random(11)
                for (i in 0 until 70) {
                    drawCircle(Color.White.copy(alpha = 0.12f + r.nextFloat() * 0.45f), radius = 0.8f + r.nextFloat() * 1.8f, center = Offset(r.nextFloat() * size.width, r.nextFloat() * size.height))
                }
            }
            .statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 70.dp).graphicsLayer { alpha = appear; translationY = (1f - appear) * 40f }) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x22FFFFFF)).border(1.dp, Color(0x552563EB), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(buildAnnotatedString { append("Invite 10 friends,\nearn "); withStyle(SpanStyle(color = Color(0xFF2F6BFF))) { append("₱500") } },
                    color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
                Text(if (expired) "Challenge ended" else "Challenge expires in 30 days", color = Color(0xFF8FA3CC), fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.align(Alignment.CenterHorizontally).graphicsLayer { alpha = if (urgent) pulse else 1f }
                        .clip(RoundedCornerShape(20.dp)).background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Schedule, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(pillText, color = Color.White, fontSize = 14.sp)
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Criteria", color = Color(0xFF8FA3CC), fontSize = 13.sp)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f).height(1.dp).background(Color(0x332563EB)))
                }
                Spacer(Modifier.height(10.dp))
                IcRow("1. Invite 10 friends", inv, 10, go, Icons.Outlined.Groups)
                IcRow("2. 2 buy Blue Badge", bdg, 2, go, Icons.Outlined.Verified)
                IcRow("3. 5 post a real job", jobsN, 5, go, Icons.Outlined.Work)
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x990A1840)).border(1.dp, Color(0x33356BFF), RoundedCornerShape(16.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.VerifiedUser, null, tint = Color(0xFF5B8CFF), modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("4. No fake or duplicate accounts", color = Color.White, fontSize = 14.sp)
                }
                if (!hasInviter && uid != "guest") Column(Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0x990A1840)).border(1.dp, Color(0x33356BFF), RoundedCornerShape(18.dp)).padding(16.dp)) {
                    Text("Have an invite code from a friend?", color = Color(0xFF8FA3CC), fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    IcField(codeIn, { codeIn = it.take(12); codeMsg = "" }, "Invite code")
                    if (codeMsg.isNotBlank()) Text(codeMsg, color = Color(0xFFFF6B6B), fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.align(Alignment.CenterHorizontally).clip(RoundedCornerShape(18.dp)).background(Color(0xFF14336E)).border(1.dp, Color(0xFF2563EB), RoundedCornerShape(18.dp)).clickable {
                            val c = codeIn.trim().uppercase()
                            if (c.length < 4) { codeMsg = "Enter the invite code" } else {
                                db.collection("users").whereEqualTo("inviteCode", c).limit(1).get().addOnSuccessListener { sn ->
                                    val who = sn.documents.firstOrNull()?.id
                                    if (who == null) codeMsg = "Code not found"
                                    else if (who == uid) codeMsg = "You can't use your own code"
                                    else {
                                        val dev = urDevHash(ctx)
                                        db.collection("devices").document(dev).get().addOnSuccessListener { dd ->
                                            val owner = dd.getString("uid")
                                            if (owner != null && owner != uid) codeMsg = "This device already has an account"
                                            else {
                                                val bt = db.batch()
                                                if (owner == null) bt.set(db.collection("devices").document(dev), mapOf("uid" to uid, "at" to System.currentTimeMillis()))
                                                bt.set(db.collection("invites").document(uid), mapOf("inviterUid" to who, "at" to System.currentTimeMillis()))
                                                bt.commit().addOnSuccessListener { hasInviter = true; Toast.makeText(ctx, "Code applied", Toast.LENGTH_SHORT).show() }
                                                    .addOnFailureListener { codeMsg = "Couldn't apply the code" }
                                            }
                                        }.addOnFailureListener { codeMsg = "Couldn't check the device" }
                                    }
                                }.addOnFailureListener { codeMsg = "Couldn't check the code" }
                            }
                        }.padding(horizontal = 18.dp, vertical = 9.dp)
                    ) { Text("Apply code", color = Color.White, fontSize = 14.sp) }
                }
                if (done) {
                    Spacer(Modifier.height(22.dp))
                    when (status) {
                        "ready" -> {
                            Text("Congratulations! You completed the challenge. Claim your ₱500 below.", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(8.dp))
                            IcField(gcash, { gcash = it.filter { c -> c.isDigit() }.take(13); claimErr = "" }, "GCash number")
                            Spacer(Modifier.height(6.dp))
                            IcField(gname, { gname = it.take(60); claimErr = "" }, "Full name")
                            if (claimErr.isNotBlank()) Text(claimErr, color = Color(0xFFFF6B6B), fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            Box(
                                Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF16A34A)).clickable {
                                    if (gcash.length < 10 || gname.isBlank()) { claimErr = "Enter your GCash number and full name" } else {
                                        db.collection("invite_claims").document(uid).update(mapOf("gcash" to gcash, "gcashName" to gname.trim(), "status" to "details"))
                                            .addOnSuccessListener { status = "details" }
                                            .addOnFailureListener { claimErr = "Couldn't send. Try again." }
                                    }
                                }.padding(horizontal = 22.dp, vertical = 11.dp)
                            ) { Text("Send details", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
                        }
                        "details" -> Text("We got your GCash details. We'll send your ₱500 soon.", color = Color.White, fontSize = 15.sp)
                        "paid" -> Text("Your ₱500 was sent. Thank you for inviting friends!", color = Color(0xFF4ADE80), fontSize = 15.sp)
                        else -> {}
                    }
                }
            }
            Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(46.dp)
                    .clip(RoundedCornerShape(23.dp)).background(if (expired) Brush.horizontalGradient(listOf(Color(0xFFE0262F), Color(0xFFE0262F))) else Brush.horizontalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6))))
                    .clickable {
                        if (expired) {
                            start = System.currentTimeMillis()
                            prefs.edit().putLong("start_$uid", start).apply()
                        } else {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Join me on UR JobRes! Use my invite code: $code\nhttps://ur-biores-e6db4.web.app/invite/$code")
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
private fun IcField(value: String, onChange: (String) -> Unit, hint: String) {
    OutlinedTextField(
        value = value, onValueChange = onChange, singleLine = true,
        placeholder = { Text(hint, color = Color(0xFF8FA3CC), fontSize = 14.sp) },
        shape = RoundedCornerShape(14.dp),
        trailingIcon = { if (hint == "Invite code") Icon(Icons.Outlined.ConfirmationNumber, null, tint = Color(0xFF5B8CFF)) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF2563EB), unfocusedBorderColor = Color(0xFF14336E),
            cursorColor = Color(0xFF2563EB)
        )
    )
}

@Composable
private fun IcRow(label: String, cur: Int, max: Int, go: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val c = cur.coerceAtMost(max)
    val f by animateFloatAsState(if (go) c.toFloat() / max else 0f, tween(900), label = "bar")
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x990A1840))
            .border(1.dp, Color(0x33356BFF), RoundedCornerShape(16.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Brush.verticalGradient(listOf(Color(0xFF2F5FE0), Color(0xFF13286E)))),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, color = Color.White, fontSize = 15.sp)
                Text("$c / $max", color = Color(0xFF8FA3CC), fontSize = 15.sp)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF14336E))) {
                Box(Modifier.fillMaxWidth(f).fillMaxHeight().background(Color(0xFF2563EB)))
            }
        }
    }
    Spacer(Modifier.height(10.dp))
}


private fun urDevHash(ctx: android.content.Context): String {
    val id = android.provider.Settings.Secure.getString(ctx.contentResolver, android.provider.Settings.Secure.ANDROID_ID) ?: "none"
    return java.security.MessageDigest.getInstance("SHA-256").digest(("urjobres|" + id).toByteArray()).joinToString("") { "%02x".format(it) }.take(40)
}
