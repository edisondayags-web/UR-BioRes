package com.saltech.urdocs.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.saltech.urdocs.data.FeedbackRepo

@Composable
fun FeedbackDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var stars by remember { mutableStateOf(0) }
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("I-rate ang UR JobRes") },
        text = {
            Column {
                Row {
                    for (n in 1..5) {
                        IconButton(modifier = Modifier.size(40.dp), onClick = { stars = n }) {
                            Icon(
                                if (n <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$n star",
                                tint = Color(0xFFFFC107)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(500) },
                    placeholder = { Text("Anong maganda? Anong sira? (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (stars > 0) {
                    FeedbackRepo.sendFeedback(stars, text.trim())
                    Toast.makeText(ctx, "Thank you luv!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                } else {
                    Toast.makeText(ctx, "Pick a star rating first luv", Toast.LENGTH_SHORT).show()
                }
            }) { Text("Send") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
