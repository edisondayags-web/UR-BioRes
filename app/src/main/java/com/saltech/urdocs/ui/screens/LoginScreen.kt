package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.saltech.urdocs.data.AuthManager
import kotlinx.coroutines.launch

private val LBlue = Color(0xFF4C8DFF)
private val LGray = Color(0xFF9A9A9A)

@Composable
fun LoginScreen(onBack: () -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { AuthManager() }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun googleLogin() {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId == 0) {
            message = "Add Google(google-services.json)."
            return
        }
        val webClientId = context.getString(resId)
        scope.launch {
            loading = true
            message = null
            try {
                val option = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()
                val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                val result = CredentialManager.create(context).getCredential(context, request)
                val cred = result.credential
                if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    auth.signInWithGoogleIdToken(token)
                    android.widget.Toast.makeText(context, "You're already logged in mylove", android.widget.Toast.LENGTH_SHORT).show()
                    onDone()
                } else {
                    message = "Failed."
                }
            } catch (e: GetCredentialCancellationException) {
                // kinansel ng user
            } catch (e: NoCredentialException) {
                message = "No internet connection Mylove🩵"
            } catch (e: Exception) {
                message = "FAILED: ${e.localizedMessage ?: "subukan ulit"}"
            }
            loading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        PremiumWaveBackground()

        Box(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, top = 8.dp)
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Brush.verticalGradient(listOf(LBlue, Color.Black)), RoundedCornerShape(12.dp))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = LBlue)
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("𝐇𝐄𝐋𝐋𝐎 𝐋𝐔𝐕✦", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "✦ 𝑳𝑶𝑮 𝑰𝑵 𝑲𝑨 𝑳𝑨𝑵𝑮 ✦",
                color = LGray, fontSize = 14.sp, textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            message?.let {
                Text(it, color = Color(0xFFFF7A8A), fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .clickable(enabled = !loading) { googleLogin() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFF1F3F4)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    if (loading) "𝙒𝘼𝙄𝙏....." else "Continue with Google",
                    color = Color.Black, fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Divider(Modifier.weight(1f), color = Color(0xFF3A3A3A))
                Text("OR", color = LGray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp))
                androidx.compose.material3.Divider(Modifier.weight(1f), color = Color(0xFF3A3A3A))
            }
            Spacer(Modifier.height(10.dp))
            androidx.compose.material3.OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFFF2D3A))
            ) { Text("CANCEL", color = Color(0xFFFF2D3A), fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.height(16.dp))
            val uriHandler = LocalUriHandler.current
            val termsUrl = "https://sites.google.com/view/urjobrestermsofuse/home"
            val privacyUrl = "https://sites.google.com/view/ur-jobres-privacy-policy/home"
            val ul = SpanStyle(textDecoration = TextDecoration.Underline)
            val legalText = buildAnnotatedString {
                append("By continuing, you agree to our ")
                pushStringAnnotation("url", termsUrl)
                withStyle(ul) { append("Terms of Use") }
                pop()
                append(" and ")
                pushStringAnnotation("url", privacyUrl)
                withStyle(ul) { append("Privacy Policy") }
                pop()
                append(".")
            }
            ClickableText(
                text = legalText,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(color = LGray, fontSize = 12.sp, textAlign = TextAlign.Center),
                onClick = { off ->
                    legalText.getStringAnnotations("url", off, off).firstOrNull()
                        ?.let { uriHandler.openUri(it.item) }
                }
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
