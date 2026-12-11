package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.fillMaxWidth

/**
 * Reusable scaffold for the 4 detail screens -- same neon look
 * as the Settings screen (back arrow + title + scrollable body).
 */
@Composable
private fun DetailScreenScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        PremiumWaveBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp, 24.dp, 20.dp, 40.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(Modifier.width(4.dp))
                Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SettingsColors.CardBg)
                    .border(1.dp, Color.White, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun BodyText(text: String) {
    Text(text, color = Color.White, fontSize = 13.sp, lineHeight = 20.sp)
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun BodyHeading(text: String) {
    Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    DetailScreenScaffold(title = "Privacy Policy", onBack = onBack) {
        BodyHeading("What we collect")
        BodyText("Email and user ID (login via Firebase). Nickname, bio and profile photo. Your job posts, comments, likes, shares and follows. Messages to the AI assistant and job search. Feedback and reports you send. Email and company name for Blue badge requests. Crash reports and usage stats (Firebase Crashlytics and Analytics).")

        BodyHeading("Microphone")
        BodyText("Interview practice records your voice on your device so you can play it back. The recording is not uploaded.")

        BodyHeading("AI features")
        BodyText("The text and photos you provide in AI chat, job search or AI-assisted writing are sent to our AI and search providers (Google Gemini, OpenRouter, Serper, Tavily) to produce a reply. Please do not enter sensitive information you do not want processed.")

        BodyHeading("Your documents")
        BodyText("Resumes, bio-data and letters are made and saved on your device. They are not uploaded unless you choose to share them.")

        BodyHeading("Public content")
        BodyText("Your nickname, photo, bio, job posts and comments can be seen by other users.")

        BodyHeading("Ads")
        BodyText("The feed shows ads labeled \"Sponsored\" (Google AdMob or direct sponsors). We do not give sponsors your personal information.")

        BodyHeading("Third parties")
        BodyText("Google Firebase, Google AdMob, and the AI and search providers above. We do not sell your personal information.")

        BodyHeading("Deleting your data")
        BodyText("Email us from the email you used to log in and we will delete your account and data. Contact: edisondayags@gmail.com")

        BodyHeading("Children")
        BodyText("The app is not for children under 13.")

        BodyHeading("Full policy")
        val ppCtx = LocalContext.current
        Button(onClick = { ppCtx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://sites.google.com/view/ur-jobres-privacy-policy"))) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) { Text("Open full policy online") }
    }
}

@Composable
fun TermsConditionsScreen(onBack: () -> Unit) {
    DetailScreenScaffold(title = "Terms & Conditions", onBack = onBack) {
        BodyHeading("Using the App")
        BodyText("By using UR JobRes, you agree to use the app for personal creation of resumes, bio-data, government forms, and letters. The app may not be used for illegal or fraudulent purposes.")

        BodyHeading("Accuracy of Information")
        BodyText("It's your responsibility as the user to ensure the accuracy and truthfulness of the information in the documents generated using the app. UR JobRes is only a formatting tool and does not verify the truthfulness of content.")

        BodyHeading("Availability")
        BodyText("Because UR JobRes is a product of Sal-Tech, a registered business, there may be downtime, updates, or feature changes as it continues to be developed.")

        BodyHeading("Ads and Sponsors")
        BodyText("Sponsored posts are always labeled \"Sponsored\". We may decline any sponsored ad for any reason, including ads from competing job platforms.")

        BodyHeading("Limitation of Liability")
        BodyText("Sal-Tech and the developer are not liable for any issues that may arise from the use of documents generated using the app (for example, an employer or agency rejecting a submitted document).")

        BodyHeading("Full terms")
        val tcCtx = LocalContext.current
        Button(onClick = { tcCtx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://sites.google.com/view/urjobrestermsofuse"))) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) { Text("Open full terms online") }
    }
}

@Composable
fun DataPermissionsScreen(onBack: () -> Unit) {
    DetailScreenScaffold(title = "Data & Permissions", onBack = onBack) {
        BodyHeading("📷 Photos / Media")
        BodyText("Needed so you can select the photo to place in the 2x2 photo box (Traditional Resume) and so the finished document can be saved back to your Gallery.")

        BodyHeading("💾 Storage")
        BodyText("Used to save the final resume/bio-data/letter as an image file on your device, inside the Pictures/URDocs folder.")

        BodyHeading("🎤 Microphone")
        BodyText("Used for interview practice. Your voice is recorded and played back on your device only. It is not uploaded.")

        BodyHeading("🌐 Internet")
        BodyText("Used for login, the job feed, AI features, ads and crash reports. The resumes and letters you make are not uploaded.")

        BodyHeading("Why we ask for these")
        BodyText("The permissions are only for the app's features: creating and saving your documents, interview practice, and connecting to online features.")
    }
}

@Composable
fun AboutDeveloperScreen(onBack: () -> Unit) {
    DetailScreenScaffold(title = "About Developer", onBack = onBack) {
        BodyHeading("Edison Suclatan Dayaguit")
        BodyText("Developer and sole creator of UR JobRes, part of Sal-Tech -- a registered business based in the Philippines.")

        BodyHeading("Tech Background")
        BodyText("Besides the Kotlin/Android development used in this app, I also develop using Rust and Ada/SPARK -- languages known for performance, memory safety, and reliability, commonly used in systems programming and high-assurance software.")

        BodyHeading("About UR JobRes")
        BodyText("UR JobRes was built to make it easier for Filipinos to create resumes, bio-data, government forms, and letters -- directly on the phone, with no laptop or printed template needed.")

        BodyHeading("Sal-Tech")
        BodyText("Sal-Tech is a startup currently preparing its papers and registration. UR JobRes is the first product under this brand.")
    }
}

@Composable
fun MyInfoScreen(onBack: () -> Unit, onLogin: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = SettingsColors.TextWhite,
        unfocusedTextColor = SettingsColors.TextWhite,
        focusedBorderColor = SettingsColors.NeonPink,
        unfocusedBorderColor = SettingsColors.NeonPink.copy(alpha = 0.5f),
        focusedLabelColor = SettingsColors.NeonPink,
        unfocusedLabelColor = SettingsColors.TextMuted,
        cursorColor = SettingsColors.NeonPink,
        focusedContainerColor = SettingsColors.Background,
        unfocusedContainerColor = SettingsColors.Background
    )

    var fullName by remember { mutableStateOf(prefs.getString("full_name", "") ?: "") }
    var address by remember { mutableStateOf(prefs.getString("address", "") ?: "") }
    var age by remember { mutableStateOf(prefs.getString("age", "") ?: "") }
    var contactNumber by remember { mutableStateOf(prefs.getString("contact_number", "") ?: "") }
    var email by remember { mutableStateOf(prefs.getString("email", "") ?: "") }

    val authState = remember { mutableStateOf(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser) }
    val isLoggedIn = authState.value != null && authState.value?.isAnonymous == false

    var nickname by remember { mutableStateOf(prefs.getString("nickname", "") ?: "") }
    var editing by remember { mutableStateOf(prefs.getLong("nickname_changed_at", 0L) == 0L) }
    var username by remember { mutableStateOf(prefs.getString("username", "") ?: "") }
    var showLock by remember { mutableStateOf(false) }
    var lockDays by remember { mutableStateOf(0) }
    var photoVersion by remember { mutableStateOf(0) }
    val photoLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val input = context.contentResolver.openInputStream(uri)
                val bmp = android.graphics.BitmapFactory.decodeStream(input)
                input?.close()
                if (bmp != null) {
                    val scale = minOf(1f, 512f / maxOf(bmp.width, bmp.height))
                    val out = if (scale < 1f) android.graphics.Bitmap.createScaledBitmap(
                        bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true
                    ) else bmp
                    val f = java.io.File(context.filesDir, "profile_photo.jpg")
                    java.io.FileOutputStream(f).use { out.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, it) }
                    prefs.edit().putString("photo_path", f.absolutePath).apply()
                    JobSocial.syncMyProfile(prefs)
                    photoVersion += 1
                }
            } catch (e: Exception) {
            }
        }
    }
    val photoBitmap = remember(photoVersion) {
        prefs.getString("photo_path", null)?.let { path ->
            try { android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap() } catch (e: Exception) { null }
        }
    }


    DetailScreenScaffold(title = "My Info", onBack = onBack) {

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(SettingsColors.Background)
                    .clickable { photoLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(bitmap = photoBitmap, contentDescription = "Profile photo", contentScale = ContentScale.Crop, modifier = Modifier.size(96.dp))
                } else {
                    Text("Add photo", color = SettingsColors.NeonPink)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Edit Photo", color = SettingsColors.NeonPink, modifier = Modifier.clickable { photoLauncher.launch("image/*") })
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = nickname,
            onValueChange = { if (editing) nickname = it.take(30) },
            enabled = editing,
            label = { Text("Edit your name") },
            modifier = Modifier.fillMaxWidth(), colors = fieldColors
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { if (editing) username = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '.' }.take(20) },
            enabled = editing,
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(), colors = fieldColors
        )
        Spacer(modifier = Modifier.height(20.dp))

        BodyHeading("Account")
        if (isLoggedIn) {
            BodyText("YOU'VE LOGGED IN AS: ${authState.value?.email}")
        } else {
            BodyText("You're a guest. Log in to get your own account.")
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SettingsColors.NeonPink,
                    contentColor = SettingsColors.TextWhite
                )
            ) { Text("Continue with Google") }
        }
        Spacer(modifier = Modifier.height(24.dp))

        androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    val last = prefs.getLong("nickname_changed_at", 0L)
                    val left = if (last == 0L) 0 else (30L - (System.currentTimeMillis() - last) / 86400000L).toInt()
                    if (editing) {
                        val nn = nickname.trim()
                        if (nn.isBlank()) {
                            android.widget.Toast.makeText(context, "Enter a name first", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            val old = prefs.getString("nickname", "") ?: ""
                            val ed = prefs.edit().putString("nickname", nn).putString("username", username.trim())
                            if (nn != old) ed.putLong("nickname_changed_at", System.currentTimeMillis())
                            ed.apply()
                            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid?.let { u -> com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(u).set(mapOf("username" to username.trim()), com.google.firebase.firestore.SetOptions.merge()) }
                            nickname = nn
                            editing = false
                            android.widget.Toast.makeText(context, "Info saved", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } else if (left > 0) {
                        lockDays = left
                        showLock = true
                    } else {
                        editing = true
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = SettingsColors.NeonPink, contentColor = SettingsColors.TextWhite)
            ) { Text(if (editing) "Save Info" else "Edit") }
            if (isLoggedIn) {
                Button(
                    onClick = {
                        LogoutUi.confirm(context) {
                            val fa = com.google.firebase.auth.FirebaseAuth.getInstance()
                            fa.signOut()
                            fa.signInAnonymously()
                            authState.value = null
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SettingsColors.NeonPink, contentColor = SettingsColors.TextWhite)
                ) { Text("Log out") }
            }
        }
        var showDel by remember { mutableStateOf(false) }
        var delMsg by remember { mutableStateOf("") }
        if (isLoggedIn) {
            Spacer(Modifier.height(12.dp))
if (!isJobAdmin()) {
            Button(
                onClick = { delMsg = ""; showDel = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD50032), contentColor = Color.White)
            ) { Text("Delete my account") }
}
        }
        if (showDel) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showDel = false },
                title = { Text("Delete account?") },
                text = { Text(if (delMsg.isNotBlank()) delMsg else "Delete your account and all your data? This cannot be undone.") },
                dismissButton = { androidx.compose.material3.TextButton(onClick = { showDel = false }) { Text("Cancel") } },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        val fa = com.google.firebase.auth.FirebaseAuth.getInstance()
                        val u = fa.currentUser
                        if (u == null) {
                            showDel = false
                        } else if (System.currentTimeMillis() - (u.metadata?.lastSignInTimestamp ?: 0L) > 5 * 60 * 1000L) {
                            delMsg = "Please log out and log in again, then try deleting again."
                        } else {
                            val uid = u.uid
                            delMsg = "Deleting your data..."
                            AccountWipe.wipe(uid) { failed ->
                                if (failed.isNotEmpty()) {
                                    delMsg = "Could not delete: " + failed.joinToString(", ") + ". Please try again."
                                } else {
                                    u.delete().addOnSuccessListener {
                                        fa.signInAnonymously()
                                        authState.value = null
                                        showDel = false
                                    }.addOnFailureListener {
                                        delMsg = "Could not delete your account. Please log out, log in again, and retry."
                                    }
                                }
                            }
                        }
                    }) { Text("Delete", color = Color(0xFFD50032)) }
                }
            )
        }
        if (showLock) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showLock = false },
                title = { Text("Name change locked") },
                text = { Text("You can only change your name once every 30 days. Try again in " + lockDays + " day(s).") },
                confirmButton = { androidx.compose.material3.TextButton(onClick = { showLock = false }) { Text("Got it") } }
            )
        }
    }
}

@Composable
fun CommunityGuidelinesScreen(onBack: () -> Unit) {
    DetailScreenScaffold(title = "Community guidelines", onBack = onBack) {
        BodyText("To keep this a safe place to find work, everyone follows these rules.")
        CgRules.forEachIndexed { i, r ->
            BodyHeading((i + 1).toString() + ". " + r.first)
            BodyText(r.second)
        }
        BodyHeading("What happens if the rules are broken")
        BodyText(CG_OUTRO)
    }
}
