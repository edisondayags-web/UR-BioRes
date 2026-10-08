package com.saltech.urdocs

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

data class Job(
    val title: String, val company: String, val location: String,
    val salary: String, val description: String, val requirements: String,
    val contact: String, val applyUrl: String
)

private val Blue = Color(0xFF3B82F6)
private val CardBg = Color(0xFF0F1530)

@Composable
fun JobSearchScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var place by remember { mutableStateOf("") }
    var jobs by remember { mutableStateOf<List<Job>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Job?>(null) }

    BackHandler { if (selected != null) selected = null else onBack() }

    fun search() {
        val q = place.trim().lowercase()
        if (q.isEmpty()) return
        loading = true; searched = true
        FirebaseFirestore.getInstance().collection("jobs")
            .whereEqualTo("location", q)
            .whereEqualTo("active", true)
            .get()
            .addOnSuccessListener { snap ->
                val now = Timestamp.now()
                jobs = snap.documents.filter {
                    val exp = it.getTimestamp("expiresAt")
                    exp == null || exp > now
                }.map {
                    Job(
                        it.getString("title") ?: "", it.getString("company") ?: "",
                        it.getString("location") ?: "", it.getString("salary") ?: "",
                        it.getString("description") ?: "", it.getString("requirements") ?: "",
                        it.getString("contact") ?: "", it.getString("applyUrl") ?: ""
                    )
                }
                loading = false
            }
            .addOnFailureListener { jobs = emptyList(); loading = false }
    }

    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp)) {
        val job = selected
        if (job == null) {
            Text("Anong lugar mo, luv?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                OutlinedTextField(
                    value = place, onValueChange = { place = it },
                    placeholder = { Text("e.g. Bukidnon") },
                    textStyle = TextStyle(color = Color.White),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { search() }) { Text("Search") }
            }
            Spacer(Modifier.height(12.dp))
            when {
                loading -> CircularProgressIndicator(color = Blue)
                searched && jobs.isEmpty() ->
                    Text("Wala pang hiring dito luv. Balik ka ulit soon 🩵", color = Color.Gray)
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(jobs) { j ->
                        Column(
                            Modifier.fillMaxWidth()
                                .border(1.dp, Blue, RoundedCornerShape(14.dp))
                                .background(CardBg, RoundedCornerShape(14.dp))
                                .clickable { selected = j }.padding(14.dp)
                        ) {
                            Text(j.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(j.company, color = Color.LightGray)
                            if (j.salary.isNotBlank()) Text(j.salary, color = Blue)
                        }
                    }
                }
            }
        } else {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(job.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(job.company, color = Color.LightGray)
                Text(job.location.replaceFirstChar { it.uppercase() }, color = Color.Gray)
                if (job.salary.isNotBlank()) Text(job.salary, color = Blue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Text("Description", color = Blue, fontWeight = FontWeight.Bold)
                Text(job.description, color = Color.White)
                Spacer(Modifier.height(10.dp))
                Text("Requirements", color = Blue, fontWeight = FontWeight.Bold)
                Text(job.requirements, color = Color.White)
                Spacer(Modifier.height(10.dp))
                if (job.contact.isNotBlank()) {
                    Text("Contact", color = Blue, fontWeight = FontWeight.Bold)
                    Text(job.contact, color = Color.White)
                }
                if (job.applyUrl.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.applyUrl))) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Apply") }
                }
            }
        }
    }
}
