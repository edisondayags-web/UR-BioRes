package com.saltech.urdocs.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.firebase.firestore.FirebaseFirestore

object FollowMirror {
    fun set(target: String, on: Boolean) {
        val me = JobSocial.uid() ?: return
        val ref = FirebaseFirestore.getInstance().collection("users").document(me).collection("following").document(target)
        if (on) ref.set(hashMapOf<String, Any>("at" to com.google.firebase.Timestamp.now()), com.google.firebase.firestore.SetOptions.merge()) else ref.delete()
    }
}

private class FlRow(val id: String, val name: String, val photo: ImageBitmap?)

@Composable
fun FollowListDialog(title: String, uid: String, sub: String, onClose: () -> Unit) {
    if (sub == "following") { UrFollowingScreen(uid, onClose); return }
    if (sub == "views") { UrViewsScreen(uid, onClose); return }
    if (sub == "likes") { UrLikesScreen(uid, onClose); return }
    if (sub == "followers") { UrFollowersScreen(uid, onClose); return }
    val ctx = LocalContext.current
    val me = JobSocial.uid()
    val mine = me != null && me == uid
    var rows by remember { mutableStateOf<List<FlRow>?>(null) }
    val blocked = remember { mutableStateListOf<String>() }

    LaunchedEffect(uid, sub) {
        val db = FirebaseFirestore.getInstance()
        if (mine && sub == "followers") {
            db.collection("users").document(uid).collection("blocked").get()
                .addOnSuccessListener { sn -> blocked.clear(); blocked.addAll(sn.documents.map { it.id }) }
        }
        db.collection("users").document(uid).collection(sub).get()
            .addOnSuccessListener { sn ->
                val ids = sn.documents.map { it.id }.take(50)
                if (ids.isEmpty()) {
                    rows = emptyList()
                } else {
                    val out = mutableListOf<FlRow>()
                    var left = ids.size
                    ids.forEach { id ->
                        db.collection("users").document(id).get().addOnCompleteListener { t ->
                            val d = if (t.isSuccessful) t.result else null
                            val nm = d?.getString("nick") ?: d?.getString("name") ?: d?.getString("displayName") ?: "User"
                            val ph = try {
                                val b = d?.getString("photo") ?: ""
                                if (b.isNotEmpty()) {
                                    val by = Base64.decode(b, Base64.DEFAULT)
                                    BitmapFactory.decodeByteArray(by, 0, by.size)?.asImageBitmap()
                                } else null
                            } catch (_: Exception) { null }
                            out.add(FlRow(id, nm, ph))
                            left--
                            if (left == 0) rows = ids.mapNotNull { i -> out.firstOrNull { it.id == i } }
                        }
                    }
                }
            }
            .addOnFailureListener { rows = emptyList() }
    }

    fun unfollow(r: FlRow) {
        val m = me ?: return
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(r.id).collection("followers").document(m).delete()
        db.collection("users").document(m).collection("following").document(r.id).delete()
        UserActivity.remove("following", r.id)
        rows = rows?.filter { it.id != r.id }
    }

    fun toggleBlock(r: FlRow) {
        val m = me ?: return
        val ref = FirebaseFirestore.getInstance().collection("users").document(m).collection("blocked").document(r.id)
        if (r.id in blocked) {
            blocked.remove(r.id)
            ref.delete().addOnFailureListener { blocked.add(r.id); Toast.makeText(ctx, "Failed, try again", Toast.LENGTH_SHORT).show() }
        } else {
            blocked.add(r.id)
            ref.set(hashMapOf<String, Any>("at" to com.google.firebase.Timestamp.now()), com.google.firebase.firestore.SetOptions.merge())
                .addOnFailureListener { blocked.remove(r.id); Toast.makeText(ctx, "Failed, try again", Toast.LENGTH_SHORT).show() }
        }
    }

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = 520.dp)
                .background(Color(0xFF0A1D4A), RoundedCornerShape(16.dp)).padding(16.dp)
        ) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            val r = rows
            if (r == null) Text("Loading...", color = Color(0xFF8FA3CC), fontSize = 14.sp)
            else if (r.isEmpty()) Text(if (sub == "followers") "No followers yet" else "Not following anyone yet", color = Color(0xFF8FA3CC), fontSize = 14.sp)
            else LazyColumn {
                items(r, key = { it.id }) { row ->
                    var open by remember { mutableStateOf(false) }
                    val isBlocked = row.id in blocked
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1A5CFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            val info by rememberProfile(row.id)
                            val pic = info?.photo ?: row.photo
                            if (pic != null) Image(bitmap = pic, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(40.dp))
                            else Text(row.name.take(2).uppercase(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(row.name, color = Color.White, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (isBlocked) {
                            Text("Blocked", color = Color(0xFFFFB4B4), fontSize = 11.sp, modifier = Modifier.background(Color(0x33C62828), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                        if (mine) {
                            Box {
                                Icon(Icons.Filled.MoreVert, "Menu", tint = Color.White, modifier = Modifier.size(36.dp).clip(CircleShape).clickable { open = true }.padding(6.dp))
                                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                                    DropdownMenuItem(
                                        text = { Text(if (sub == "following") "Unfollow" else if (isBlocked) "Unblock" else "Block") },
                                        onClick = { open = false; if (sub == "following") unfollow(row) else toggleBlock(row) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
