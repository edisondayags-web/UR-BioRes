package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
private fun PrefOpt(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFF0A1830) else Color(0xFF101217))
            .border(1.dp, if (selected) Color(0xFF2E8BFF) else Color(0xFF23262E), RoundedCornerShape(16.dp))
            .clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = Color.White, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (selected) Box(Modifier.size(26.dp).clip(CircleShape).background(Color(0xFF1E5BFF)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
internal fun JobPrefPopup(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val saved = remember { FeedRanker.prefRoles }
    var other by remember { mutableStateOf(saved.isNotEmpty()) }
    var text by remember { mutableStateOf(saved.joinToString(", ")) }
    var done by remember { mutableStateOf(false) }
    val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
    val prefs = remember { ctx.getSharedPreferences("ur_prefs", 0) }
    val hasAge = remember { prefs.getInt("user_age_$uid", 0) > 0 }
    var age by remember { mutableStateOf(prefs.getInt("user_age_$uid", 0).let { if (it > 0) it.toString() else "" }) }
    var ageError by remember { mutableStateOf(false) }
    var savedRoles by remember { mutableStateOf<List<String>>(emptyList()) }
    fun save() {
        val n = age.toIntOrNull()
        if (n == null || n !in 18..65) { ageError = true; return }
        prefs.edit().putInt("user_age_$uid", n).apply()
        val roles = if (other) text.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() } else emptyList()
        FeedRanker.setPref(ctx, roles)
        if (uid != "guest") prefDoc(uid).set(mapOf("age" to n, "roles" to roles))
        savedRoles = roles
        done = true
    }
    if (done) { PrefDone(savedRoles, onClose); return }
    Dialog(onDismissRequest = { if (hasAge) onClose() }, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = hasAge, dismissOnClickOutside = false)) {
        Column(
            Modifier.fillMaxSize().background(Color.Black).imePadding().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                if (hasAge) {
                    Box(Modifier.size(40.dp).clip(CircleShape).border(1.dp, Color(0xFF23262E), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Job preference", color = Color.White, fontSize = 18.sp)
                }
                Spacer(Modifier.weight(1f))
                Image(painterResource(com.saltech.urdocs.R.drawable.st_logo), null, modifier = Modifier.size(56.dp).alpha(0.75f))
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(20.dp))
                if (!hasAge) {
                    val y by rememberInfiniteTransition(label = "step").animateFloat(0f, 0f, infiniteRepeatable(keyframes {
                        durationMillis = 1800
                        0f at 0; -22f at 360; 0f at 720; -9f at 990; 0f at 1220
                    }), label = "y")
                    Text("One more step to see your job feed", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        modifier = Modifier.graphicsLayer { translationY = y * density })
                    Spacer(Modifier.height(16.dp))
                }
                Box(Modifier.size(88.dp).clip(CircleShape).border(1.dp, Color(0xFF1B2740), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Work, null, tint = Color(0xFF2E8BFF), modifier = Modifier.size(44.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("What Jobs", color = Color(0xFF2E8BFF), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("you want to search?", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text("Choose the jobs you want and enter your age, so we can show jobs that fit you.", color = Color(0xFF9AA0AC), fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(22.dp))
                PrefOpt(Icons.Outlined.GridView, "All", !other) { other = false }
                Spacer(Modifier.height(10.dp))
                PrefOpt(Icons.Outlined.Keyboard, "Other", other) { other = true }
                if (other) {
                    Spacer(Modifier.height(10.dp))
                    BasicTextField(
                        value = text,
                        onValueChange = { if (it.length <= 80) text = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        cursorBrush = SolidColor(Color(0xFF2E8BFF)),
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF101217)).padding(16.dp),
                        decorationBox = { inner ->
                            if (text.isEmpty()) Text("Type a job, e.g. mason, welder", color = Color(0xFF6F7685), fontSize = 16.sp)
                            inner()
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF101217))
                        .border(1.dp, if (ageError) Color(0xFFFF3B30) else Color(0xFF23262E), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Person, null, tint = Color(0xFF9AA0AC), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Age (required)", color = Color(0xFF9AA0AC), fontSize = 12.sp)
                        BasicTextField(
                            value = age,
                            onValueChange = { v -> age = v.filter { it.isDigit() }.take(2); ageError = false },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
                            cursorBrush = SolidColor(Color(0xFF2E8BFF)),
                            keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (ageError) Text("Please enter a valid age (18 to 65).", color = Color(0xFFFF3B30), fontSize = 12.sp)
                Text("This is required so you'll also be one of the people who can see urgent hiring posts targeting your age, like 18-65. But you can still see many other hiring posts.", color = Color(0xFF9AA0AC), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("Save", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF1A5CFF)).clickable { save() }.padding(vertical = 14.dp))
            Spacer(Modifier.height(8.dp))
            Text("You can update this anytime in the 3 bars menu.", color = Color(0xFF6F7685), fontSize = 12.sp)
        }
    }
}

@Composable
private fun PrefDone(roles: List<String>, onClose: () -> Unit) {
    val all = roles.isEmpty()
    Dialog(onDismissRequest = { onClose() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black).padding(24.dp), contentAlignment = Alignment.Center) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF1E5BFF)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(if (all) "You're all set" else "Got it", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    if (all) "You will see every job in your feed. You can change this anytime in the 3 bars menu."
                    else "Jobs matching " + roles.joinToString(", ") + " will show first. Other jobs still appear. You can change this anytime in the 3 bars menu.",
                    color = Color(0xFFB8C4F0), fontSize = 14.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text("Done", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF1A5CFF)).clickable { onClose() }.padding(vertical = 12.dp))
            }
        }
    }
}

private fun prefDoc(uid: String) =
    com.google.firebase.firestore.FirebaseFirestore.getInstance()
        .collection("users").document(uid).collection("private").document("profile")

@Composable
fun AgeGate() {
    val ctx = LocalContext.current
    var show by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
        val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener {
            val u = it.currentUser
            if (u == null || u.isAnonymous) {
                show = false
            } else {
                val prefs = ctx.getSharedPreferences("ur_prefs", 0)
                JobSocial.restoreProfile(ctx)
                val key = "user_age_" + u.uid
                prefDoc(u.uid).get().addOnSuccessListener { d ->
                    val age = d.getLong("age")?.toInt() ?: 0
                    val local = prefs.getInt(key, 0)
                    if (age > 0) {
                        prefs.edit().putInt(key, age).apply()
                        FeedRanker.setPref(ctx, (d.get("roles") as? List<*>)?.filterIsInstance<String>() ?: emptyList())
                        show = false
                    } else if (local > 0) {
                        prefDoc(u.uid).set(mapOf("age" to local, "roles" to FeedRanker.prefRoles))
                    } else {
                        show = true
                    }
                }.addOnFailureListener { show = prefs.getInt(key, 0) == 0 }
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    if (show) JobPrefPopup { show = false }
}
