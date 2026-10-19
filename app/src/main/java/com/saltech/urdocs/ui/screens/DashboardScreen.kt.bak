package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

object AdminConfig {
    const val EMAIL = "edisondayags@gmail.com"
}

private val DashBg = Color(0xFF0B1020)
private val DashCard = Color(0xFF121A33)
private val DashWhite = Color.White
private val DashDim = Color(0xFF9AA4B2)
private val DashBlue = Color(0xFF4C8DFF)

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier.background(DashCard, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Text(label, color = DashDim, fontSize = 12.sp)
        Text(value, color = DashWhite, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DashboardDialog(onDismiss: () -> Unit) {
    var feedback by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var ratings by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var misses by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        fun load(col: String, set: (List<Map<String, Any?>>) -> Unit) {
            db.collection(col).orderBy("ts", Query.Direction.DESCENDING).limit(200).get()
                .addOnSuccessListener { s -> set(s.documents.map { it.data ?: emptyMap() }) }
                .addOnFailureListener { failed = true }
        }
        load("app_feedback") { feedback = it }
        load("ai_ratings") { ratings = it }
        load("no_result_searches") { misses = it }
    }

    val fb = feedback
    val rt = ratings
    val ms = misses
    val avg: Double? = fb?.mapNotNull { (it["stars"] as? Number)?.toDouble() }
        ?.let { if (it.isEmpty()) null else it.average() }
    val upPct: Int? = if (rt.isNullOrEmpty()) null else rt.count { it["up"] == true } * 100 / rt.size
    val topMisses = ms?.groupingBy { ((it["query"] as? String) ?: "").trim().lowercase().take(60) }
        ?.eachCount()?.entries?.sortedByDescending { it.value }?.take(8) ?: emptyList()
    val comments = fb?.filter { ((it["text"] as? String) ?: "").isNotBlank() }?.take(6) ?: emptyList()

    val ratingNotes = rt?.filter { ((it["comment"] as? String) ?: "").isNotBlank() }?.take(6) ?: emptyList()
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = DashBg) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dashboard", color = DashWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = DashWhite)
                        }
                    }
                }
                if (failed) {
                    item {
                        Text(
                            "Hindi ma-load. Check ang Firestore rules at kung naka-login ka sa tamang email.",
                            color = Color(0xFFFF8A80),
                            fontSize = 13.sp
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBox("App rating", if (avg == null) "-" else String.format("%.1f / 5", avg), Modifier.weight(1f))
                        StatBox("AI replies liked", if (upPct == null) "-" else "$upPct%", Modifier.weight(1f))
                    }
                }
                item { StatBox("Total feedback", "${fb?.size ?: 0}", Modifier.fillMaxWidth()) }

                item { Text("Hinanap pero walang jobs", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (topMisses.isEmpty()) {
                    item { Text("Wala pa.", color = DashDim, fontSize = 13.sp) }
                }
                items(topMisses) { e ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(e.key.ifBlank { "-" }, color = DashWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("${e.value}", color = DashBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                item { Text("Comment sa AI replies", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (ratingNotes.isEmpty()) {
                    item { Text("Wala pa.", color = DashDim, fontSize = 13.sp) }
                }
                items(ratingNotes) { r ->
                    val up = r["up"] == true
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            if (up) "Nagustuhan" else "Di nagustuhan",
                            color = if (up) DashBlue else Color(0xFFFF8A80),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text((r["comment"] as? String) ?: "", color = DashWhite, fontSize = 13.sp)
                    }
                }
                item { Text("Latest feedback", color = DashWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                if (comments.isEmpty()) {
                    item { Text("Wala pa.", color = DashDim, fontSize = 13.sp) }
                }
                items(comments) { c ->
                    val n = ((c["stars"] as? Number)?.toInt() ?: 0).coerceIn(0, 5)
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(DashCard, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text("\u2605".repeat(n) + "\u2606".repeat(5 - n), color = Color(0xFFFFC107), fontSize = 14.sp)
                        Text((c["text"] as? String) ?: "", color = DashWhite, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
