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

private const val GCASH_NUMBER = "09XXXXXXXXX"
private const val GCASH_NAME = "GCASH NAME"
private const val FB_PAGE_URL = "https://m.me/YOUR_PAGE"
private const val GCASH_PKG = "com.globe.gcash.android"

object ProStore {
    private const val P = "ur_pro"
    fun isPro(c: Context): Boolean {
        val saved = c.getSharedPreferences(P, Context.MODE_PRIVATE).getString("code", "") ?: ""
        return saved.isNotEmpty() && UnlockVerifier.verify(c, saved)
    }
    fun save(c: Context, code: String) {
        c.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putString("code", code).apply()
    }
}

@Composable
fun UpgradeDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val order = remember { UnlockVerifier.orderCode(ctx) }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(ProStore.isPro(ctx)) }

    fun copy(text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("UR", text))
    }

    LaunchedEffect(Unit) {
        if (!done) {
            copy(GCASH_NUMBER)
            Toast.makeText(ctx, "GCash number copied", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (done) "Pro na ikaw!" else "Upgrade to Pro \u20B149", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (done) {
                    Text("Na-unlock na ang templates. Salamat!")
                } else {
                    Text("Lifetime: lahat ng templates. Hindi kasama ang AI features.", fontSize = 13.sp)
                    Text("1. Mag-send ng \u20B149 sa GCash:", fontSize = 13.sp)
                    Text(GCASH_NUMBER + "  (" + GCASH_NAME + ")", fontWeight = FontWeight.Bold)
                    Text("2. Ilagay sa GCash notes ang Order Code mo:", fontSize = 13.sp)
                    Text(order, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    OutlinedButton(onClick = {
                        copy(GCASH_NUMBER)
                        Toast.makeText(ctx, "Number copied", Toast.LENGTH_SHORT).show()
                        val i = ctx.packageManager.getLaunchIntentForPackage(GCASH_PKG)
                            ?: Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + GCASH_PKG))
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { ctx.startActivity(i) } catch (e: Exception) {}
                    }, modifier = Modifier.fillMaxWidth()) { Text("Open GCash") }
                    Text("3. I-send ang screenshot at Order Code sa aming FB Page:", fontSize = 13.sp)
                    OutlinedButton(onClick = {
                        copy(order)
                        Toast.makeText(ctx, "Order Code copied. I-paste sa message.", Toast.LENGTH_LONG).show()
                        val i = Intent(Intent.ACTION_VIEW, Uri.parse(FB_PAGE_URL))
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { ctx.startActivity(i) } catch (e: Exception) {}
                    }, modifier = Modifier.fillMaxWidth()) { Text("Nabayaran na ako (Messenger)") }
                    Text("Karaniwang 5-30 mins, 8AM-10PM. Hindi namin hinihingi ang MPIN/OTP.", fontSize = 11.sp)
                    Text("4. Ilagay ang Unlock Code:", fontSize = 13.sp)
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it; error = false },
                        singleLine = true,
                        isError = error,
                        label = { Text("Unlock Code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error) Text("Mali ang code. Ulitin o mag-message sa FB Page.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Button(onClick = {
                        if (UnlockVerifier.verify(ctx, code)) {
                            ProStore.save(ctx, code.trim().uppercase().replace(" ", ""))
                            done = true
                        } else error = true
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF4C8DFF), contentColor = androidx.compose.ui.graphics.Color.White)) { Text("Unlock") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
