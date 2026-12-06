package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val RpCard = Color(0xFF0B1330)
private val RpBlue = Color(0xFF2E8BFF)
private val RpMuted = Color(0xFF8FA3CC)

@Composable
internal fun ReportDialog(
    type: String,
    targetUid: String,
    targetName: String,
    postId: String,
    commentId: String,
    commentText: String,
    onClose: () -> Unit
) {
    val ctx = LocalContext.current
    val isComment = type == "comment"
    val targetProtected = rememberIsProtected(targetUid)
    val reasons = if (isComment) listOf(
        "Spam or scam",
        "Fake or misleading job post",
        "Rude or offensive",
        "Harassment or bullying",
        "Other"
    ) else listOf(
        "Spam or scam",
        "Fake account or impersonation",
        "Scamming job seekers",
        "Rude or harassment",
        "Other"
    )
    var picked by remember { mutableStateOf(-1) }
    var note by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val other = picked == reasons.lastIndex
    val canSend = picked >= 0 && !busy && (!other || note.isNotBlank())

    fun send() {
        if (targetProtected) { Toast.makeText(ctx, "Account is protected", Toast.LENGTH_SHORT).show(); return }
        val me = JobSocial.uid()
        if (me == null) {
            Toast.makeText(ctx, "Please log in with Google first", Toast.LENGTH_SHORT).show()
            return
        }
        if (me == targetUid || targetUid.isBlank()) return
        busy = true
        val key = if (isComment) commentId else targetUid
        val data = hashMapOf<String, Any>(
            "type" to type,
            "targetUid" to targetUid,
            "targetName" to targetName.take(40),
            "postId" to postId,
            "commentId" to commentId,
            "commentText" to commentText.take(300),
            "reason" to reasons[picked],
            "note" to note.trim().take(200),
            "reporterUid" to me,
            "status" to "open",
            "createdAt" to FieldValue.serverTimestamp()
        )
        FirebaseFirestore.getInstance().collection("reports").document(me + "_" + key).set(data)
            .addOnSuccessListener {
                Toast.makeText(ctx, "Report sent. Thank you.", Toast.LENGTH_SHORT).show()
                onClose()
            }
            .addOnFailureListener {
                busy = false
                Toast.makeText(ctx, "Couldn't send the report. Try again.", Toast.LENGTH_SHORT).show()
            }
    }

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(RpCard)
                .padding(20.dp).verticalScroll(rememberScrollState())
        ) {
            Text(if (isComment) "Report comment" else "Report account", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                if (isComment) "Why are you reporting this comment? They won't know it was you."
                else "Why are you reporting this account? They won't know it was you.",
                color = RpMuted, fontSize = 13.sp, lineHeight = 18.sp
            )
            Spacer(Modifier.height(10.dp))
            reasons.forEachIndexed { i, r ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { picked = i },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = picked == i, onClick = { picked = i },
                        colors = RadioButtonDefaults.colors(selectedColor = RpBlue, unselectedColor = RpMuted)
                    )
                    Text(r, color = Color.White, fontSize = 14.sp)
                }
            }
            if (other) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(200) },
                    placeholder = { Text("What happened?", color = RpMuted, fontSize = 13.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = RpBlue, unfocusedBorderColor = Color(0xFF14336E), cursorColor = RpBlue
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onClose) { Text("Cancel", color = RpMuted) }
                Button(
                    onClick = { send() },
                    enabled = canSend,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828), contentColor = Color.White)
                ) { Text("Send report") }
            }
        }
    }
}
