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

private const val GCASH_NUMBER = "Pag na download muna is "
private const val GCASH_NAME = "proceed kana sa no.2 "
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
            Toast.makeText(ctx, "GCash number copied✅", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (done) "Ayiiee pro kana luv at inyong iyo na tong templates lahat dito, luv you🩵😚" else "Upgrade to Pro \u20B149", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (done) {
                    Text("Ayiieee na unlock na nya template, iyong iyo na talaga lahat ng templates nato!")
                } else {
                    Text("49 pesos lang luv sayo na lahat ang templates nato ng isang bayaran lang.", fontSize = 13.sp)
                    Text("1. Download mo lang QR code \u20B149 sa GCash:", fontSize = 13.sp)
                    Text(GCASH_NUMBER + "  (" + GCASH_NAME + ")", fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = {
                        val bmp = android.graphics.BitmapFactory.decodeResource(ctx.resources, com.saltech.urdocs.R.drawable.gcash_qr)
                        if (bmp != null) {
                            com.saltech.urdocs.ui.templates.saveBitmapToGallery(ctx, bmp, "UR-GCash-QR")
                            Toast.makeText(ctx, "QR saved sa Gallery. GCash > QR > Upload QR", Toast.LENGTH_LONG).show()
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Download QR") }
                    Text("2. ito ang code mo luv na need ipasa para ma revert into real code: dito mo ipasa https://www.facebook.com/profile.php?id=61594343492430 na may kasamang reference number from gcash mo", fontSize = 13.sp)
                    Text(order, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    OutlinedButton(onClick = {
                        copy(GCASH_NUMBER)
                        Toast.makeText(ctx, "Number copied", Toast.LENGTH_SHORT).show()
                        val i = ctx.packageManager.getLaunchIntentForPackage(GCASH_PKG)
                            ?: Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + GCASH_PKG))
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { ctx.startActivity(i) } catch (e: Exception) {}
                    }, modifier = Modifier.fillMaxWidth()) { Text("Open GCash") }
                    Text("3. So now tap mo tong code sa baba at isend dito https://www.facebook.com/profile.php?id=61594343492430 Dapat may kasamang SS sa reference no. mo para patunay na nakabayad kana?:", fontSize = 13.sp)
                    OutlinedButton(onClick = {
                        copy(order)
                        Toast.makeText(ctx, "Order Code copied. I-paste sa message.", Toast.LENGTH_LONG).show()
                        val i = Intent(Intent.ACTION_VIEW, Uri.parse(FB_PAGE_URL))
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { ctx.startActivity(i) } catch (e: Exception) {}
                    }, modifier = Modifier.fillMaxWidth()) { Text("Copy Code") }
                    Text("so now may nakita kang box na unlock code diba so dyan mo ipaste yung code na binigay sayo galing sa FB PAGE .", fontSize = 11.sp)
                    Text("4. sige paste mo lang:", fontSize = 13.sp)
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it; error = false },
                        singleLine = true,
                        isError = error,
                        label = { Text("Unlock Code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error) Text("Hmmmm parang nag imbento ka ng code luv.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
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

object ProGate {
    val show = androidx.compose.runtime.mutableStateOf(false)
    fun allow(c: android.content.Context): Boolean {
        if (ProStore.isPro(c)) return true
        show.value = true
        return false
    }
}
