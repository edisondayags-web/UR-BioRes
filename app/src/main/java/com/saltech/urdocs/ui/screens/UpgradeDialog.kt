package com.saltech.urdocs.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saltech.urdocs.UnlockVerifier

private const val FB_PAGE_URL = "https://www.facebook.com/profile.php?id=61594343492430"

object ProStore {
    private const val P = "ur_pro"
    private const val T = "ur_tpl"
    fun isPro(c: Context): Boolean {
        val saved = c.getSharedPreferences(P, Context.MODE_PRIVATE).getString("code", "") ?: ""
        return saved.isNotEmpty() && UnlockVerifier.verify(c, saved)
    }
    fun save(c: Context, code: String) {
        c.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putString("code", code).apply()
    }
    fun isUnlocked(c: Context, key: String): Boolean {
        if (isPro(c)) return true
        val saved = c.getSharedPreferences(T, Context.MODE_PRIVATE).getString(key, "") ?: ""
        return saved.isNotEmpty() && UnlockVerifier.verify(c, saved, key)
    }
    fun saveTemplate(c: Context, key: String, code: String) {
        c.getSharedPreferences(T, Context.MODE_PRIVATE).edit().putString(key, code).apply()
    }
}

@Composable
fun UpgradeDialog(templateKey: String? = null, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val order = remember { UnlockVerifier.orderCode(ctx) }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var done by remember {
        mutableStateOf(if (templateKey == null) ProStore.isPro(ctx) else ProStore.isUnlocked(ctx, templateKey))
    }

    fun copy(text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("UR", text))
    }

    val title = when {
        done && templateKey == null -> "Pro kana luv! \uD83E\uDE75"
        done -> "Na-unlock na luv! \uD83E\uDE75"
        templateKey == null -> "Upgrade to Pro \u20B150"
        else -> "Unlock this template \u20B120"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (done) {
                    Text(if (templateKey == null) "Na-unlock na lahat ng templates. Enjoy!" else "Pwede mo nang i-download ang template na ito. Enjoy!")
                } else {
                    Text(if (templateKey == null) "Isang bayad lang, unlock lahat ng templates." else "Isang bayad lang para sa template na ito.", fontSize = 13.sp)
                    Text(order, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    OutlinedButton(onClick = {
                        copy(if (templateKey == null) order else "$order $templateKey")
                        Toast.makeText(ctx, "Code copied. I-paste sa chat namin.", Toast.LENGTH_LONG).show()
                        val i = Intent(Intent.ACTION_VIEW, Uri.parse(FB_PAGE_URL))
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { ctx.startActivity(i) } catch (e: Exception) {}
                    }, modifier = Modifier.fillMaxWidth()) { Text("Copy code & chat our Page") }
                    Text("Nakuha mo na ang unlock code? I-paste dito:", fontSize = 13.sp)
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it; error = false },
                        singleLine = true,
                        isError = error,
                        label = { Text("Unlock Code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error) Text("Ooppsss Mali luv?", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Button(onClick = {
                        val clean = code.trim().uppercase().replace(" ", "")
                        if (templateKey == null) {
                            if (UnlockVerifier.verify(ctx, clean)) { ProStore.save(ctx, clean); done = true } else error = true
                        } else {
                            if (UnlockVerifier.verify(ctx, clean, templateKey)) { ProStore.saveTemplate(ctx, templateKey, clean); done = true } else error = true
                        }
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF4C8DFF), contentColor = androidx.compose.ui.graphics.Color.White)) { Text("Unlock") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

object ProGate {
    val show = androidx.compose.runtime.mutableStateOf(false)
    val templateKey = androidx.compose.runtime.mutableStateOf<String?>(null)
    fun allow(c: android.content.Context): Boolean {
        if (ProStore.isPro(c)) return true
        templateKey.value = null
        show.value = true
        return false
    }
    fun allowTemplate(c: android.content.Context, key: String): Boolean {
        if (ProStore.isUnlocked(c, key)) return true
        templateKey.value = key
        show.value = true
        return false
    }
}
