package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object UrAiRepo {
    private const val MODEL = "gemini-3.5-flash-lite"
    private const val SYSTEM =
        "Ikaw si UR AI, katulong sa app na UR BioRes ng Sal-Tech Software Services. " +
        "Tumulong sa resume, bio-data, at sulat para sa mga Pilipino. " +
        "Sumagot sa wika ng user (Tagalog, Taglish, o English). Maikli at malinaw lang."

    // history: list of (role, text) where role is "user" or "model"
    fun ask(history: List<Pair<String, String>>): String {
        val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
            .openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("x-goog-api-key", UrAiKey.KEY)

            val contents = JSONArray()
            history.takeLast(10).forEach { (role, text) ->
                contents.put(
                    JSONObject()
                        .put("role", role)
                        .put("parts", JSONArray().put(JSONObject().put("text", text)))
                )
            }
            val body = JSONObject()
                .put("contents", contents)
                .put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM)))
                )
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            if (code == 429) return "Ubos na ang libreng limit ngayon. Subukan ulit mamaya."
            if (code !in 200..299) return "Sorry luv, may problema ($code). Subukan ulit."

            val txt = conn.inputStream.bufferedReader().readText()
            val parts = JSONObject(txt)
                .getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            sb.toString().ifBlank { "..." }
        } catch (e: Exception) {
            "Walang internet o may problema sa connection."
        } finally {
            conn.disconnect()
        }
    }
}

@Composable
fun UrAiChatScreen(onBack: () -> Unit) {
    val msgs = remember { mutableStateListOf<Pair<String, String>>() }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(msgs.size, loading) {
        if (msgs.isNotEmpty()) {
            listState.animateScrollToItem(msgs.size - 1 + if (loading) 1 else 0)
        }
    }

    fun send() {
        val t = input.trim()
        if (t.isEmpty() || loading) return
        msgs.add("user" to t)
        input = ""
        loading = true
        scope.launch {
            val reply = withContext(Dispatchers.IO) { UrAiRepo.ask(msgs.toList()) }
            msgs.add("model" to reply)
            loading = false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1220))
            .statusBarsPadding()
            .imePadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("←", color = Color.White, fontSize = 20.sp) }
            Text("UR AI", color = Color.White, fontSize = 18.sp)
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            state = listState
        ) {
            if (msgs.isEmpty()) {
                item {
                    Text(
                        "Kumusta! Ako si UR AI. Tanungin mo ako tungkol sa resume, bio-data, o sulat.",
                        color = Color(0xFF8FA3C0),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
            items(msgs) { m ->
                val isUser = m.first == "user"
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        Modifier
                            .padding(vertical = 4.dp)
                            .widthIn(max = 280.dp)
                            .background(
                                if (isUser) Color(0xFF1E6BFF) else Color(0xFF1B2638),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Text(m.second, color = Color.White, fontSize = 15.sp)
                    }
                }
            }
            if (loading) {
                item {
                    Text(
                        "Nag-iisip...",
                        color = Color(0xFF8FA3C0),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                placeholder = { Text("Mag-type dito...", color = Color(0xFF8FA3C0)) },
                maxLines = 4
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { send() }, enabled = !loading) { Text("Send") }
        }
    }
}
