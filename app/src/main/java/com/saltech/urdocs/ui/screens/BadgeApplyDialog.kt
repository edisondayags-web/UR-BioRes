package com.saltech.urdocs.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

private val BaBg = Color(0xFF030A1E)
private val BaCard = Color(0xFF0A1630)
private val BaLine = Color(0xFF1D3566)
private val BaMuted = Color(0xFF8FA3C8)
private val BaBlue = Color(0xFF1A5CFF)

private fun baUriToB64(ctx: Context, uri: Uri): String? {
    try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > 1800 || bounds.outHeight / sample > 1800) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        val scale = minOf(1f, 1000f / maxOf(bmp.width, bmp.height))
        val out = if (scale < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true) else bmp
        val bos = ByteArrayOutputStream()
        out.compress(Bitmap.CompressFormat.JPEG, 60, bos)
        return Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP)
    } catch (e: Exception) {
        return null
    }
}

@Composable
private fun BaField(label: String, value: String, enabled: Boolean, hint: String = "", onChange: (String) -> Unit) {
    Column {
        Text(label, color = BaMuted, fontSize = 12.sp)
        Spacer(Modifier.height(2.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
            placeholder = { Text(hint, color = Color(0xFF6F86B3), fontSize = 14.sp) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White, disabledTextColor = Color(0xFFB8C6E3),
                focusedBorderColor = BaBlue, unfocusedBorderColor = BaLine, disabledBorderColor = BaLine,
                cursorColor = BaBlue, focusedContainerColor = BaCard, unfocusedContainerColor = BaCard, disabledContainerColor = BaCard
            )
        )
    }
}

@Composable
private fun BaUpload(label: String, added: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Column {
        Text(label, color = BaMuted, fontSize = 12.sp)
        Spacer(Modifier.height(2.dp))
        Box(
            Modifier.fillMaxWidth().background(Color(0x14102A66), RoundedCornerShape(12.dp))
                .drawBehind {
                    drawRoundRect(
                        color = if (added) BaBlue else BaLine,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                    )
                }
                .clickable(enabled = enabled) { onClick() }.padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.CloudUpload, null, tint = Color(0xFF6F93D6), modifier = Modifier.size(22.dp))
                Text(if (added) "Photo added. Tap to change" else "Tap to upload a photo", color = if (added) Color.White else Color(0xFF6F86B3), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun BaPlanCard(title: String, price: String, tag: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (selected) Color(0xFF0E2250) else BaCard, RoundedCornerShape(14.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) BaBlue else BaLine, RoundedCornerShape(14.dp))
            .clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(price, color = BaMuted, fontSize = 13.sp)
        }
        if (tag.isNotBlank()) Text(tag, color = Color.White, fontSize = 11.sp, modifier = Modifier.background(BaBlue, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 3.dp))
    }
}

@Composable
fun BadgeApplyDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val user = FirebaseAuth.getInstance().currentUser
    val uid = user?.uid
    val db = FirebaseFirestore.getInstance()
    var loading by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("none") }
    var reason by remember { mutableStateOf("") }
    var showDeclined by remember { mutableStateOf(false) }
    var company by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var docB64 by remember { mutableStateOf<String?>(null) }
    var idB64 by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var showNotice by remember { mutableStateOf(true) }
    var showPlans by remember { mutableStateOf(false) }
    var yearly by remember { mutableStateOf(true) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val b = baUriToB64(ctx, uri)
            if (b == null) Toast.makeText(ctx, "Could not read that photo.", Toast.LENGTH_SHORT).show() else docB64 = b
        }
    }
    val idPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val b = baUriToB64(ctx, uri)
            if (b == null) Toast.makeText(ctx, "Could not read that photo.", Toast.LENGTH_SHORT).show() else idB64 = b
        }
    }

    LaunchedEffect(uid) {
        if (uid == null) { loading = false; return@LaunchedEffect }
        db.collection("badgeRequests").document(uid).get()
            .addOnSuccessListener { d ->
                if (d.exists()) {
                    status = d.getString("status") ?: "none"
                    company = d.getString("company") ?: ""
                    link = d.getString("link") ?: ""
                    contact = d.getString("contact") ?: ""
                    reason = d.getString("declineReason") ?: ""
                    if (status == "declined" && reason.isNotBlank()) showDeclined = true
                }
                loading = false
            }
            .addOnFailureListener { loading = false }
    }

    fun submit() {
        val c = company.trim(); val l = link.trim(); val ct = contact.trim()
        if (uid == null) { error = "You need to log in first."; return }
        if (c.isBlank() || l.isBlank() || ct.isBlank()) { error = "Please fill in every field."; return }
        if (!l.contains(".")) { error = "Enter a valid link, like facebook.com/yourpage."; return }
        val d1 = docB64; val d2 = idB64
        if (d1 == null || d2 == null) { error = "Please upload both photos."; return }
        if (d1.length + d2.length > 900000) { error = "Photos are too large. Try smaller photos."; return }
        error = ""; sending = true
        db.collection("badgeRequests").document(uid).set(
            hashMapOf<String, Any>(
                "uid" to uid, "email" to (user?.email ?: ""), "company" to c.take(100), "link" to l.take(300),
                "contact" to ct.take(200), "proofDoc" to d1, "proofId" to d2,
                "status" to "pending", "ts" to FieldValue.serverTimestamp()
            )
        ).addOnSuccessListener {
            sending = false; status = "pending"; reason = ""; docB64 = null; idB64 = null
        }.addOnFailureListener { e ->
            sending = false
            val code = (e as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
            error = when (code) {
                com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED -> "You can only request a badge once every 48 hours to prevent spam. Please try again later."
                com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE -> "No internet. Check your connection."
                else -> "Could not send (${code ?: "unknown"})."
            }
        }
    }

    val locked = status == "pending" || status == "approved"

    if (showDeclined) {
        AlertDialog(
            onDismissRequest = { showDeclined = false },
            containerColor = BaCard,
            title = { Text("Request declined", color = Color.White) },
            text = { Text("Your request was declined because " + reason, color = Color(0xFFDCE6FA)) },
            confirmButton = { TextButton(onClick = { showDeclined = false }) { Text("Got it", color = BaBlue) } }
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().background(BaBg).drawBehind {
            val c = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.12f)
            drawRect(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0x550D47C9), Color.Transparent), c, size.width * 0.9f))
            for (i in 0..5) drawCircle(Color(0x221D6BFF), size.width * 0.42f + i * 10.dp.toPx(), c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            for (i in 0..50) drawCircle(Color(0x553D8BFF), (1 + i % 2).dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * ((i * 37) % 100) / 100f, size.height * ((i * 61) % 100) / 100f))
        }, color = Color.Transparent) {
            if (!loading && status == "pending") BadgeLockedView(company, link, contact, status == "approved", onDismiss) else
            Column(
                Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val ringShape = androidx.compose.foundation.shape.CircleShape
                    Box(Modifier.size(96.dp).border(1.dp, Color(0x661D5BD0), ringShape), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(76.dp).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF0E3A91), Color(0xFF061B4A))), ringShape).border(2.dp, Color(0xFF2460D0), ringShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Verified, null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) { Icon(Icons.Outlined.Close, "Close", tint = Color.White) }
                }
                Text("Apply for blue badge", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text(
                    "For real companies that post jobs. An admin will review your request. Once approved, you get the blue badge next to your name and company posts.",
                    color = BaMuted, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
                if (loading) {
                    Text("Loading…", color = BaMuted, fontSize = 14.sp)
                } else if (uid == null) {
                    Text("You need to log in to apply.", color = Color(0xFFFF8A80), fontSize = 14.sp)
                } else {
                    if (status == "pending") Text("Pending review", color = Color(0xFFFAC775), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (status == "approved") Text("Approved", color = Color(0xFFC0DD97), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (status == "declined") {
                        Text("Declined. Fix the problem and reapply.", color = Color(0xFFF7C1C1), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        if (reason.isNotBlank()) Text("Your request was declined because " + reason, color = Color(0xFFDCE6FA), fontSize = 13.sp)
                    }
                    BaField("Company name or store", company, !locked, "Your company or business name") { company = it.take(100) }
                    BaField("Social media or website link", link, !locked, "Facebook, TikTok, Instagram, or website") { link = it.take(300) }
                    BaField("Contact", contact, !locked, "Phone or email") { contact = it.take(200) }
                    if (locked) {
                        Text("Documents submitted. This request is locked and can no longer be edited.", color = BaMuted, fontSize = 13.sp)
                    } else {
                        BaUpload("Business document (DTI, SEC, or permit etc.)", docB64 != null, true) { docPicker.launch("image/*") }
                        BaUpload("Valid ID (any government-issued ID)", idB64 != null, true) { idPicker.launch("image/*") }
                        if (error.isNotBlank()) Text(error, color = Color(0xFFFF8A80), fontSize = 13.sp)
                        Button(
                            onClick = { submit() },
                            enabled = !sending,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BaBlue, contentColor = Color.White)
                        ) { Text(if (sending) "Sending…" else if (status == "declined") "Reapply" else "Submit request") }

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f).height(1.dp).background(BaLine))
                            Text("OR", color = BaMuted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp))
                            Box(Modifier.weight(1f).height(1.dp).background(BaLine))
                        }
                        OutlinedButton(
                            onClick = { showPlans = true },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BaBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7FB0FF))
                        ) { Text("Buy badge") }
                    }
                }
            }
        }
    }

    if (showPlans) {
        Dialog(onDismissRequest = { showPlans = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(Modifier.fillMaxSize().background(Color.Black)) {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showPlans = false }) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
                    Spacer(Modifier.width(8.dp))
                    Text("Buy blue badge", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val ring = androidx.compose.foundation.shape.CircleShape
                    Box(Modifier.size(120.dp).background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFF0D47C9), Color(0x660D47C9), Color.Transparent))), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(70.dp).background(Color(0x33103C99), ring).border(1.dp, Color(0x661D5BD0), ring), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(58.dp).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF0E3A91), Color(0xFF061B4A))), ring).border(2.dp, Color(0xFF2460D0), ring), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Verified, null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                    Text("Get the blue badge", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Build trust with job seekers and stand out\nwith a blue badge.", color = BaMuted, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    BpCard {
                        BpRow(Icons.Filled.Verified, "Blue badge", "Shown next to your name and company posts.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.Work, "More trust for job posts", "Your posts are easier to notice.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.Groups, "Professional company profile", "Stand out on every listing.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.VerifiedUser, "Cancel anytime", "Manage it in Google Play.")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Choose your plan", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xFF0A1C45), RoundedCornerShape(14.dp)).border(2.dp, BaBlue, RoundedCornerShape(14.dp)).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Monthly", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("\$4 per month", color = BaMuted, fontSize = 12.sp)
                        }
                        Box(Modifier.size(22.dp).background(BaBlue, androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Billed through Google Play. Renews automatically unless cancelled.", color = BaMuted, fontSize = 11.sp, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    BpCard {
                        BpRow(Icons.Filled.Autorenew, "Auto-renew", "Renews automatically. Cancel anytime in Google Play.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.PlayArrow, "Secure payment via Google Play", "Payments are handled securely by Google Play.", Color(0xFF34D399))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, null, tint = Color(0xFF3D8BFF), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("You can cancel anytime in your\nGoogle Play subscriptions.", color = Color(0xFF7FA6E8), fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                    Spacer(Modifier.height(14.dp))
                }
                HorizontalDivider(color = Color(0xFF12244A))
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(
                        onClick = { Toast.makeText(ctx, "Coming soon", Toast.LENGTH_SHORT).show() },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BaBlue, contentColor = Color.White)
                    ) { Text("Subscribe  •  \$4 / month", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, null, tint = BaMuted, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Secure checkout with Google Play", color = BaMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showNotice && uid != null) {
        var cd by remember { mutableStateOf(5) }
        LaunchedEffect(Unit) {
            while (cd > 0) { kotlinx.coroutines.delay(1000); cd-- }
        }
        AlertDialog(
            onDismissRequest = { if (cd == 0) showNotice = false },
            containerColor = BaCard,
            title = { Text("Your Privacy Matters", color = Color.White) },
            text = {
                androidx.compose.foundation.layout.Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                    Text("Your documents are for verification purposes only. We respect your privacy: all uploaded files will be permanently deleted 15 days after your request is reviewed. No papers? You may buy a badge instead.", color = Color(0xFFDCE6FA))
                    Text("Thank you for your cooperation.", color = Color(0xFFDCE6FA))
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotice = false }, enabled = cd == 0) {
                    Text(if (cd > 0) "I understand (${cd}s)" else "I understand", color = if (cd == 0) BaBlue else Color(0xFF6B7A99))
                }
            }
        )
    }
}

@Composable
private fun BpCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color(0xFF050D22), RoundedCornerShape(14.dp)).border(1.dp, Color(0xFF12244A), RoundedCornerShape(14.dp)), content = content)
}

@Composable
private fun BpRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, tint: Color = Color(0xFF3D8BFF)) {
    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Color(0xFF0A1C45), androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = BaMuted, fontSize = 12.sp)
        }
    }
}
