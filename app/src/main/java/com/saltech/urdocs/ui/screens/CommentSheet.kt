package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun JobCommentSheet(comments: List<String>, onAdd: (String) -> Unit, onClose: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val none = remember { MutableInteractionSource() }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().clickable(interactionSource = none, indication = null) { onClose() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 420.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Color(0xFF0B1430))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                    .imePadding()
                    .padding(16.dp)
            ) {
                Text("Comments", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(10.dp))
                if (comments.isEmpty()) {
                    Text("Wala pang comment. Ikaw na mauna.", color = Color(0xFF8FA3C7), fontSize = 14.sp)
                } else {
                    LazyColumn(Modifier.weight(1f, fill = false)) {
                        items(comments) { c ->
                            Text(c, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = text, onValueChange = { text = it },
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        placeholder = { Text("Mag-comment...", color = Color(0xFF8FA3C7)) }
                    )
                    Text("Send", color = Color(0xFF2E8BFF), fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp).clickable {
                            if (text.isNotBlank()) { onAdd(text.trim()); text = "" }
                        })
                }
            }
        }
    }
}
