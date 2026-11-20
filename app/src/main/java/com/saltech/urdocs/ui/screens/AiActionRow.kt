package com.saltech.urdocs.ui.screens
import androidx.compose.ui.unit.sp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.saltech.urdocs.data.FeedbackRepo
import java.util.Locale

@Composable
fun AiActionRow(answer: String, question: String, onRetry: () -> Unit) {
    val ctx = LocalContext.current
    val dim = Color(0xFF9AA4B2)
    val blue = Color(0xFF4C8DFF)
    var rating by remember(answer) { mutableStateOf(0) }
    var dialogFor by remember(answer) { mutableStateOf(0) }
    var note by remember(answer) { mutableStateOf("") }
    var stars by remember { mutableStateOf(0) }
    var speaking by remember(answer) { mutableStateOf(false) }
    val ttsHolder = remember { arrayOfNulls<TextToSpeech>(1) }

    DisposableEffect(Unit) {
        val t = TextToSpeech(ctx) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val r = ttsHolder[0]?.setLanguage(Locale("fil", "PH"))
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsHolder[0]?.setLanguage(Locale.getDefault())
                }
            }
        }
        ttsHolder[0] = t
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { speaking = false }
            override fun onError(utteranceId: String?) { speaking = false }
        })
        onDispose {
            t.stop()
            t.shutdown()
        }
    }

    if (dialogFor != 0) {
        val isUp = dialogFor == 1
        AlertDialog(
            onDismissRequest = { dialogFor = 0 },
            title = { Text(if (isUp) "What did you like luv?" else "What didn't you like luv?") },
            text = {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        for (i in 1..5) {
                            IconButton(onClick = { stars = i }) {
                                Text(
                                    if (i <= stars) "★" else "☆",
                                    fontSize = 28.sp,
                                    color = androidx.compose.ui.graphics.Color(0xFFFFC107)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(500) },
                        placeholder = { Text("Type your concern here (optional)") },
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val up = isUp
                    val st = stars
                    stars = 0
                    dialogFor = 0
                    FeedbackRepo.rateReply(question, answer, up, note.trim(), st) { ok ->
                        if (ok) rating = if (up) 1 else -1
                        Toast.makeText(
                            ctx,
                            if (ok) "Thank you luv!" else "Couldn't send, please try again",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { stars = 0; dialogFor = 0 }) { Text("Cancel") } }
        )
    }

    Row(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 2.dp, bottom = 6.dp)) {
        IconButton(modifier = Modifier.size(40.dp), onClick = {
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("UR AI", answer))
            Toast.makeText(ctx, "Copied luv", Toast.LENGTH_SHORT).show()
        }) { Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = dim, modifier = Modifier.size(20.dp)) }

        IconButton(modifier = Modifier.size(40.dp), onClick = {
            val i = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, answer)
            }
            ctx.startActivity(Intent.createChooser(i, "Share").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }) { Icon(Icons.Outlined.Share, contentDescription = "Share", tint = dim, modifier = Modifier.size(20.dp)) }

        IconButton(modifier = Modifier.size(40.dp), onClick = {
            val t = ttsHolder[0]
            if (speaking) {
                t?.stop()
                speaking = false
            } else if (t != null) {
                t.speak(answer.take(3500), TextToSpeech.QUEUE_FLUSH, null, "ur_ai_reply")
                speaking = true
            }
        }) {
            Icon(
                if (speaking) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                contentDescription = "Play",
                tint = if (speaking) blue else dim,
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(modifier = Modifier.size(40.dp), onClick = {
            if (rating != 1) {
                note = ""
                dialogFor = 1
            }
        }) {
            Icon(
                if (rating == 1) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                contentDescription = "Like",
                tint = if (rating == 1) blue else dim,
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(modifier = Modifier.size(40.dp), onClick = {
            if (rating != -1) {
                note = ""
                dialogFor = -1
            }
        }) {
            Icon(
                if (rating == -1) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                contentDescription = "Dislike",
                tint = if (rating == -1) blue else dim,
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(modifier = Modifier.size(40.dp), onClick = { onRetry() }) {
            Icon(Icons.Outlined.Refresh, contentDescription = "Retry", tint = dim, modifier = Modifier.size(20.dp))
        }
    }
}
