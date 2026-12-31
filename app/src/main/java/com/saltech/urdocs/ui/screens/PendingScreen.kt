package com.saltech.urdocs.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val PdBg = Color(0xFF121317)
private val PdCard = Color(0xFF1B1C22)
private val PdLine = Color(0xFF2E303A)
private val PdDim = Color(0xFF9A9CAC)
private val PdAmber = Color(0xFFFFAB00)
private val PdGreen = Color(0xFF22C05C)
private val PdRed = Color(0xFFFF6B6B)
private val PdBlue = Color(0xFF2196F3)

private fun pdStr(d: Map<String, Any?>, k: String) = (d[k] as? String)?.trim() ?: ""

private fun pdAgo(v: Any?): String {
    val t = (v as? Timestamp)?.seconds ?: return ""
    val m = (System.currentTimeMillis() / 1000 - t).coerceAtLeast(0) / 60
    return if (m < 60) "${m}m ago" else if (m < 1440) "${m / 60}h ago" else "${m / 1440}d ago"
}

private fun pdImg(b: String): ImageBitmap? = try {
    val a = Base64.decode(b, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(a, 0, a.size)?.asImageBitmap()
} catch (e: Exception) { null }

@Composable
fun PendingScreen(
    badges: List<Pair<String, Map<String, Any?>>>,
    jobs: List<Pair<String, Map<String, Any?>>>,
    busy: Boolean,
    onClose: () -> Unit,
    onBadge: (String, Boolean, String) -> Unit,
    onJob: (String, Map<String, Any?>, Boolean) -> Unit
) {
    var tab by remember { mutableStateOf(0) }
    var docs by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var post by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var ask by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var declineUid by remember { mutableStateOf("") }
    var why by remember { mutableStateOf("") }
    val ads = rememberPendingAds()
    val total = badges.size + jobs.size + ads.size

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(PdBg).statusBarsPadding().padding(horizontal = 12.dp)) {
            Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).border(1.dp, PdLine, CircleShape).clip(CircleShape).clickable { onClose() }, Alignment.Center) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Pending", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Needs approval", color = PdDim, fontSize = 13.sp)
                        Box(Modifier.padding(horizontal = 8.dp).size(8.dp).background(PdAmber, CircleShape))
                        Text("$total items waiting", color = PdDim, fontSize = 13.sp)
                    }
                }
                Row(Modifier.border(1.dp, PdAmber, RoundedCornerShape(50)).background(Color(0x22FFAB00), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, null, tint = PdAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("$total", color = PdAmber, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth().background(PdCard, RoundedCornerShape(14.dp)).border(1.dp, PdLine, RoundedCornerShape(14.dp)).padding(4.dp)) {
                PdTab("Badge requests", badges.size, tab == 0) { tab = 0 }
                PdTab("Pending jobs", jobs.size, tab == 1) { tab = 1 }
                PdTab("Pending ads", ads.size, tab == 2) { tab = 2 }
            }
            if (tab != 2) Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (tab == 0) "BADGE REQUESTS" else "PENDING JOB POSTS", color = PdDim, fontSize = 12.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp)
                Text("${if (tab == 0) badges.size else jobs.size} pending", color = PdDim, fontSize = 13.sp)
            }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                if (tab == 2) item { AdsPendingTab() }
                else if (tab == 0) {
                    if (badges.isEmpty()) item { Text("No badge requests.", color = PdDim) }
                    items(badges, key = { "b" + it.first }) { (id, d) ->
                        var nick by remember(id) { mutableStateOf("") }
                        LaunchedEffect(id) {
                            FirebaseFirestore.getInstance().collection("users").document(id).get()
                                .addOnSuccessListener { nick = it.getString("nick") ?: "" }
                        }
                        val company = pdStr(d, "company").ifBlank { "-" }
                        val doc = pdStr(d, "proofDoc")
                        val thumb = remember(doc) { pdImg(doc) }
                        PdBox {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(52.dp).background(Color(0xFF0B2E5C), RoundedCornerShape(12.dp)), Alignment.Center) {
                                    Text(company.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(company, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text("Requesting Blue Verified Badge", color = PdDim, fontSize = 13.sp)
                                    PdInfo(Icons.Filled.Person, listOf(nick.ifBlank { "No nickname" }, pdAgo(d["ts"])).filter { it.isNotBlank() }.joinToString(" • "))
                                }
                                Box(Modifier.size(52.dp).background(Color(0xFF12294A), RoundedCornerShape(12.dp)), Alignment.Center) {
                                    Icon(Icons.Filled.Verified, null, tint = PdBlue, modifier = Modifier.size(32.dp))
                                }
                            }
                            PdInfo(Icons.Filled.Email, pdStr(d, "email").ifBlank { "No email" })
                            PdInfo(Icons.Filled.Phone, pdStr(d, "contact").ifBlank { "No contact" })
                            PdInfo(Icons.Filled.Link, pdStr(d, "link").ifBlank { "No link" })
                            PdInfo(Icons.Filled.Fingerprint, "UID: $id")
                            HorizontalDivider(color = PdLine)
                            Row(Modifier.fillMaxWidth().clickable { docs = d }, verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(52.dp).border(1.dp, PdLine, RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp)), Alignment.Center) {
                                    if (thumb != null) Image(thumb, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    else Icon(Icons.Filled.Description, null, tint = PdDim)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Business document", color = Color.White, fontSize = 16.sp)
                                    Text(if (doc.isBlank()) "No photo" else "Photo • ${doc.length * 3 / 4 / 1024} KB", color = PdDim, fontSize = 12.sp)
                                }
                                Icon(Icons.Filled.ChevronRight, null, tint = PdDim)
                            }
                            PdWide("View documents", Icons.Filled.Visibility) { docs = d }
                            PdButtons(!busy,
                                onApprove = { ask = Pair("Approve the badge of $company?") { onBadge(id, true, "") } },
                                onReject = { why = ""; declineUid = id })
                        }
                    }
                } else {
                    if (jobs.isEmpty()) item { Text("Nothing pending.", color = PdDim) }
                    items(jobs, key = { "j" + it.first }) { (id, d) ->
                        val title = pdStr(d, "title").ifBlank { pdStr(d, "jobType") }.ifBlank { "Untitled post" }
                        val fresh = System.currentTimeMillis() / 1000 - ((d["createdAt"] as? Timestamp)?.seconds ?: 0L) < 86400
                        PdBox {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(52.dp).background(Color(0xFFC96A00), RoundedCornerShape(12.dp)), Alignment.Center) {
                                    Icon(Icons.Filled.Work, null, tint = Color.White)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    PdInfo(Icons.Filled.LocationOn, pdStr(d, "location").ifBlank { "No location" })
                                    PdInfo(Icons.Filled.Schedule, "Posted " + pdAgo(d["createdAt"]))
                                }
                                if (fresh) Text("New", color = PdAmber, fontSize = 13.sp, modifier = Modifier.background(Color(0x33FFAB00), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                            PdInfo(Icons.Filled.Groups, "by " + pdStr(d, "nick").ifBlank { "No name" })
                            PdWide("View full post", Icons.Filled.ChevronRight) { post = d }
                            PdButtons(!busy,
                                onApprove = { ask = Pair("Approve this post?") { onJob(id, d, true) } },
                                onReject = { ask = Pair("Reject and delete this post?") { onJob(id, d, false) } })
                        }
                    }
                }
            }
        }
    }

    docs?.let { PdDocs(it) { docs = null } }
    post?.let { PdPost(it) { post = null } }
    ask?.let { (msg, act) ->
        AlertDialog(onDismissRequest = { ask = null }, containerColor = PdCard,
            text = { Text(msg, color = Color.White) },
            confirmButton = { TextButton(onClick = { ask = null; act() }) { Text("Yes", color = PdGreen) } },
            dismissButton = { TextButton(onClick = { ask = null }) { Text("Cancel", color = PdDim) } })
    }
    if (declineUid.isNotBlank()) {
        AlertDialog(onDismissRequest = { declineUid = "" }, containerColor = PdCard,
            title = { Text("Reject badge request", color = Color.White) },
            text = {
                OutlinedTextField(why, { why = it.take(200) }, label = { Text("Reason (shown to applicant)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
            },
            confirmButton = { TextButton(enabled = why.isNotBlank(), onClick = { onBadge(declineUid, false, why); declineUid = "" }) { Text("Reject", color = PdRed) } },
            dismissButton = { TextButton(onClick = { declineUid = "" }) { Text("Cancel", color = PdDim) } })
    }
}

@Composable
private fun RowScope.PdTab(label: String, n: Int, on: Boolean, onClick: () -> Unit) {
    Row(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (on) PdAmber else Color.Transparent).clickable { onClick() }.padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = if (on) Color.Black else PdDim, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text("$n", color = if (on) PdAmber else PdDim, fontSize = 12.sp, modifier = Modifier.background(PdBg, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

@Composable
private fun PdBox(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(PdCard, RoundedCornerShape(18.dp)).border(1.dp, PdLine, RoundedCornerShape(18.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
private fun PdInfo(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = PdDim, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = PdDim, fontSize = 12.sp)
    }
}

@Composable
private fun PdWide(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().border(1.dp, PdLine, RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp)).clickable { onClick() }.padding(12.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = PdBlue, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PdButtons(enabled: Boolean, onApprove: () -> Unit, onReject: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(PdGreen).clickable(enabled = enabled) { onApprove() }.padding(14.dp), Alignment.Center) {
            Text("Approve  ✓", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.weight(1f).border(1.dp, Color(0xFF6E2A30), RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled) { onReject() }.padding(14.dp), Alignment.Center) {
            Text("Reject  ✕", color = PdRed, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PdDocs(d: Map<String, Any?>, onClose: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    var zoom by remember(page) { mutableStateOf(1f) }
    var x by remember(page) { mutableStateOf(0f) }
    var y by remember(page) { mutableStateOf(0f) }
    val img = remember(page) { pdImg(pdStr(d, if (page == 0) "proofDoc" else "proofId")) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(Color.Black).statusBarsPadding().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(pdStr(d, "company"), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Close", tint = Color.White) }
            }
            Row { PdTab("Business document", 1, page == 0) { page = 0 }; PdTab("Valid ID", 1, page == 1) { page = 1 } }
            Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(0.dp)).pointerInput(page) {
                detectTransformGestures { _, pan, z, _ ->
                    zoom = (zoom * z).coerceIn(1f, 5f)
                    if (zoom == 1f) { x = 0f; y = 0f } else { x += pan.x; y += pan.y }
                }
            }, Alignment.Center) {
                if (img != null) Image(img, null, Modifier.fillMaxSize().graphicsLayer(scaleX = zoom, scaleY = zoom, translationX = x, translationY = y), contentScale = ContentScale.Fit)
                else Text("No photo (deleted or not uploaded)", color = PdDim)
            }
        }
    }
}

@Composable
private fun PdPost(d: Map<String, Any?>, onClose: () -> Unit) {
    val url = pdStr(d, "imageUrl")
    val img by produceState<ImageBitmap?>(null, url) {
        value = withContext(Dispatchers.IO) {
            try { java.net.URL(url).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (e: Exception) { null }
        }
    }
    val rows = listOf("Title" to "title", "Job type" to "jobType", "Posted by" to "nick", "Location" to "location", "Address" to "address", "When to hire" to "whenToHire", "Contact" to "contact", "Description" to "body", "UID" to "uid")
    AlertDialog(onDismissRequest = onClose, containerColor = PdCard,
        title = { Text("Full post", color = Color.White) },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                img?.let { Image(it, null, Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth) }
                rows.forEach { (label, key) ->
                    if (pdStr(d, key).isNotBlank()) Column {
                        Text(label, color = PdDim, fontSize = 12.sp)
                        Text(pdStr(d, key), color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Close", color = PdBlue) } })
}
