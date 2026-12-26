package com.saltech.urdocs.ui.screens

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

internal object JobSocial {
    var pendingInviteCode: String? = null
    private val db get() = FirebaseFirestore.getInstance()
    private val lastSent = HashMap<String, Long>()
    var pendingJobId: String? = null
    var openPost: ((String) -> Unit)? = null
    var pendingProfileUid: String? = null
    var pendingCommentJobId: String? = null
    var pendingCommentId: String? = null
    var pendingRepostJobId: String? = null

    class CommentRow(val id: String, val uid: String, val name: String, val text: String, val parentId: String, val at: Long, val jobId: String = "")
    class Notif(val id: String, val type: String, val fromName: String, val text: String, val at: Long, val read: Boolean, val jobId: String = "", val commentId: String = "")

    fun uid(): String? = FirebaseAuth.getInstance().currentUser?.takeIf { !it.isAnonymous }?.uid

    fun myName(): String {
        val u = FirebaseAuth.getInstance().currentUser
        val n = u?.displayName?.takeIf { it.isNotBlank() } ?: u?.email?.substringBefore("@") ?: "User"
        return n.take(30)
    }

    fun sendNotif(toUid: String, type: String, jobId: String, text: String, commentId: String = "") {
        val me = uid() ?: return
        if (toUid.isBlank() || toUid == me) return
        if (type == "like" || type == "share" || type == "contact") {
            val key = "$type|$jobId|$me|$commentId"
            val now = System.currentTimeMillis()
            if (now - (lastSent[key] ?: 0L) < 600000L) return
            lastSent[key] = now
        }
        val doc = hashMapOf<String, Any>(
            "toUid" to toUid,
            "fromUid" to me,
            "fromName" to myName(),
            "type" to type,
            "jobId" to jobId,
            "commentId" to commentId,
            "text" to text.take(120),
            "read" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("notifications").add(doc)
    }

    fun bumpCount(jobId: String, field: String, by: Long) {
        db.collection("jobs").document(jobId).update(field, FieldValue.increment(by))
    }

    fun isLiked(jobId: String, onDone: (Boolean) -> Unit) {
        val me = uid()
        if (me == null) { onDone(false); return }
        db.collection("jobs").document(jobId).collection("likes").document(me).get()
            .addOnSuccessListener { onDone(it.exists()) }
            .addOnFailureListener { onDone(false) }
    }

    fun shareCountOf(jobId: String, onDone: (Int) -> Unit) {
        db.collection("jobs").document(jobId).get()
            .addOnSuccessListener { onDone((it.getLong("shareCount") ?: 0L).toInt()) }
    }

    fun loadLikes(jobId: String, onDone: (Int, Boolean) -> Unit) {
        val me = uid()
        db.collection("jobs").document(jobId).collection("likes").get()
            .addOnSuccessListener { s -> onDone(s.size(), me != null && s.documents.any { it.id == me }) }
    }

    fun setLike(jobId: String, ownerUid: String, title: String, like: Boolean) {
        val me = uid() ?: return
        val ref = db.collection("jobs").document(jobId).collection("likes").document(me)
        if (like) {
            ref.set(hashMapOf<String, Any>("uid" to me, "createdAt" to FieldValue.serverTimestamp()))
                .addOnSuccessListener { bumpCount(jobId, "likeCount", 1); FeedRanker.bump(ownerUid, 1); sendNotif(ownerUid, "like", jobId, "liked your post: $title") }
        } else {
            ref.delete().addOnSuccessListener { bumpCount(jobId, "likeCount", -1) }
        }
    }

    fun loadShares(jobId: String, onDone: (Int) -> Unit) {
        db.collection("jobs").document(jobId).collection("shares").get()
            .addOnSuccessListener { s -> onDone(s.size()) }
    }

    fun addShare(jobId: String, onDone: () -> Unit) {
        val me = uid() ?: return
        db.collection("jobs").document(jobId).collection("shares").document(me)
            .set(hashMapOf<String, Any>("uid" to me, "createdAt" to FieldValue.serverTimestamp()))
            .addOnCompleteListener { if (it.isSuccessful) bumpCount(jobId, "shareCount", 1); onDone() }
    }

    fun loadComments(jobId: String, onDone: (List<CommentRow>) -> Unit) {
        db.collection("jobs").document(jobId).collection("comments").get()
            .addOnSuccessListener { s ->
                onDone(s.documents.map { d ->
                    CommentRow(
                        d.id, d.getString("uid") ?: "", d.getString("name") ?: "User",
                        d.getString("text") ?: "", d.getString("parentId") ?: "",
                        d.getTimestamp("createdAt")?.toDate()?.time ?: 0L, jobId
                    )
                }.sortedBy { it.at })
            }
            .addOnFailureListener { onDone(emptyList()) }
    }

    fun addComment(jobId: String, ownerUid: String, title: String, text: String, parentId: String, parentUid: String, onResult: (String?) -> Unit) {
        val me = uid()
        if (me == null) { onResult(null); return }
        val doc = hashMapOf<String, Any>(
            "uid" to me,
            "name" to myName(),
            "text" to text.take(300),
            "parentId" to parentId,
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("jobs").document(jobId).collection("comments").add(doc)
            .addOnSuccessListener { r ->
                onResult(r.id)
                db.collection("jobs").document(jobId).get().addOnSuccessListener { j -> UserActivity.add("commented", jobId, title, j.getString("nick") ?: "") }
                bumpCount(jobId, "commentCount", 1)
                FeedRanker.bump(ownerUid, 2)
                notifyMentions(jobId, text, "comment")
                if (parentId.isEmpty()) {
                    sendNotif(ownerUid, "comment", jobId, "commented: $text", r.id)
                } else {
                    db.collection("users").document(ownerUid.ifBlank { "_" }).get().addOnCompleteListener { t ->
                        val u = if (t.isSuccessful) t.result else null
                        val acc = u?.getString("username")?.removePrefix("@")?.takeIf { it.isNotBlank() } ?: u?.getString("nick")?.takeIf { it.isNotBlank() } ?: "this account"
                        sendNotif(parentUid, "reply", jobId, "replied to your comment on $acc", r.id)
                    }
                    if (ownerUid != parentUid) sendNotif(ownerUid, "reply", jobId, "replied to a comment on your post", r.id)
                }
            }
            .addOnFailureListener { onResult(null) }
    }

    private fun mentionSlot(): Boolean {
        val c = com.google.firebase.FirebaseApp.getInstance().applicationContext
        val sp = c.getSharedPreferences("mention_limit", android.content.Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val kept = (sp.getString("t", "") ?: "").split(",").mapNotNull { it.toLongOrNull() }.filter { now - it < 86400000L }
        if (kept.size >= 5) return false
        sp.edit().putString("t", (kept + now).joinToString(",")).apply()
        return true
    }

    fun notifyMentions(jobId: String, text: String, where: String) {
        val me = uid() ?: return
        val keys = Regex("@([A-Za-z0-9_.-]{2,30})").findAll(text).map { it.groupValues[1].lowercase().trimEnd('.', '-') }.filter { it.length >= 2 }.distinct().take(3).toList()
        keys.forEach { k ->
            db.collection("users").whereGreaterThanOrEqualTo("nickKey", k).whereLessThan("nickKey", k + "\uf8ff").limit(2).get()
                .addOnSuccessListener { sn ->
                    val d = sn.documents
                    if (d.size == 1 && d[0].id != me) {
                        if (mentionSlot()) sendNotif(d[0].id, "mention", jobId, "mentioned you in a $where")
                        else android.widget.Toast.makeText(com.google.firebase.FirebaseApp.getInstance().applicationContext, "You've reached the limit of 5 mentions per day. Try again later.", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    fun loadNotifs(onDone: (List<Notif>) -> Unit) {
        val me = uid()
        if (me == null) { onDone(emptyList()); return }
        db.collection("notifications").whereEqualTo("toUid", me).limit(100).get()
            .addOnSuccessListener { s ->
                onDone(s.documents.map { d ->
                    Notif(
                        d.id, d.getString("type") ?: "", d.getString("fromName") ?: "User",
                        d.getString("text") ?: "", d.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
                        d.getBoolean("read") ?: false, d.getString("jobId") ?: "", d.getString("commentId") ?: ""
                    )
                }.sortedByDescending { it.at })
            }
            .addOnFailureListener { onDone(emptyList()) }
    }

    fun listenUnread(onCount: (Int) -> Unit): ListenerRegistration? {
        ExpiredNotify.checkOnce(); BadgeExpiryNotify.checkOnce()
        val me = uid()
        if (me == null) { onCount(0); return null }
        return db.collection("notifications")
            .whereEqualTo("toUid", me)
            .whereEqualTo("read", false)
            .limit(16)
            .addSnapshotListener { s, _ -> onCount(s?.size() ?: 0) }
    }

    fun restoreProfile(ctx: android.content.Context, onDone: () -> Unit = {}) {
        val me = uid() ?: return
        val app = ctx.applicationContext
        val prefs = app.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE)
        ProfileSwap.ensureOwner(app, prefs)
        if (prefs.getBoolean("restored_$me", false)) { onDone(); return }
        val ref = db.collection("users").document(me)
        ref.get().addOnSuccessListener { d ->
            if (uid() != me) return@addOnSuccessListener
            val e = prefs.edit()
                fun image(key: String, file: String, b64: String?) {
                    val old = prefs.getString(key, null)
                    if ((old != null && java.io.File(old).exists()) || b64.isNullOrBlank()) return
                    try {
                        val f = java.io.File(app.filesDir, file)
                        f.writeBytes(android.util.Base64.decode(b64, android.util.Base64.DEFAULT))
                        e.putString(key, f.absolutePath)
                    } catch (_: Exception) {}
                }
                image("photo_path", "profile_photo.jpg", d.getString("photo"))
                image("cover_path", "profile_cover.jpg", d.getString("cover"))
                e.apply()
                onDone()
            ref.collection("private").document("settings").get().addOnSuccessListener { p ->
                if (uid() != me) return@addOnSuccessListener
                val e = prefs.edit()
                fun text(key: String, value: String?) {
                    if (prefs.getString(key, "").isNullOrBlank() && !value.isNullOrBlank()) e.putString(key, value)
                }
                text("nickname", d.getString("nick"))
                text("username", p.getString("username") ?: d.getString("username"))
                text("full_name", p.getString("full_name"))
                e.putBoolean("restored_$me", true).apply()
                syncMyProfile(prefs)
                onDone()
            }.addOnFailureListener { onDone() }
        }.addOnFailureListener { onDone() }
    }

    fun syncMyProfile(prefs: android.content.SharedPreferences) {
        val me = uid() ?: return
        if (!prefs.getBoolean("restored_$me", false)) return
        val extra = hashMapOf<String, Any>()
        for (k in listOf("full_name", "username")) {
            val v = prefs.getString(k, "") ?: ""
            if (v.isNotBlank()) extra[k] = v
        }
        if (extra.isNotEmpty()) db.collection("users").document(me).collection("private").document("settings")
            .set(extra, com.google.firebase.firestore.SetOptions.merge())
        val nick = (prefs.getString("nickname", "")?.takeIf { it.isNotBlank() } ?: myName()).take(30)
        val nk = nick.lowercase().filter { it.isLetterOrDigit() || it == '_' || it == '.' || it == '-' }
        if (nk.isNotEmpty() && prefs.getString("nickkey_done", "") != "$me|$nk") {
            db.collection("users").document(me).set(hashMapOf<String, Any>("nickKey" to nk), com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener { prefs.edit().putString("nickkey_done", "$me|$nk").apply() }
        }
        var photo = ""
        try {
            val path = prefs.getString("photo_path", null)
            if (path != null) {
                val bmp = android.graphics.BitmapFactory.decodeFile(path)
                if (bmp != null) {
                    for (px in intArrayOf(256, 200, 160, 128)) {
                        val sc = px.toFloat() / maxOf(bmp.width, bmp.height)
                        val t = if (sc < 1f) android.graphics.Bitmap.createScaledBitmap(
                            bmp, (bmp.width * sc).toInt().coerceAtLeast(1), (bmp.height * sc).toInt().coerceAtLeast(1), true
                        ) else bmp
                        var done = false
                        for (q in intArrayOf(80, 70, 60, 50)) {
                            val bo = java.io.ByteArrayOutputStream()
                            t.compress(android.graphics.Bitmap.CompressFormat.JPEG, q, bo)
                            val b64 = android.util.Base64.encodeToString(bo.toByteArray(), android.util.Base64.NO_WRAP)
                            if (b64.length <= 19000) { photo = b64; done = true; break }
                        }
                        if (done) break
                    }
                }
            }
        } catch (_: Exception) {}
        val coverSig = try { prefs.getString("cover_path", null)?.let { java.io.File(it) }?.takeIf { it.exists() }?.lastModified() ?: 0L } catch (_: Exception) { 0L }
        val sig = "$me|$nick|${photo.hashCode()}|$coverSig"
        if (prefs.getString("profile_sig", "") == sig) return
        var cover = ""
        try {
            val cp = prefs.getString("cover_path", null)
            val cb = if (cp != null) android.graphics.BitmapFactory.decodeFile(cp) else null
            if (cb != null) {
                val cs = 480f / maxOf(cb.width, cb.height)
                val ct = if (cs < 1f) android.graphics.Bitmap.createScaledBitmap(
                    cb, (cb.width * cs).toInt().coerceAtLeast(1), (cb.height * cs).toInt().coerceAtLeast(1), true
                ) else cb
                for (q in intArrayOf(55, 40, 30)) {
                    val bo = java.io.ByteArrayOutputStream()
                    ct.compress(android.graphics.Bitmap.CompressFormat.JPEG, q, bo)
                    val b64 = android.util.Base64.encodeToString(bo.toByteArray(), android.util.Base64.NO_WRAP)
                    if (b64.length <= 55000) { cover = b64; break }
                }
            }
        } catch (_: Exception) {}
        db.collection("users").document(me)
            .set(hashMapOf<String, Any>("nick" to nick).also { if (photo.isNotEmpty()) it["photo"] = photo; it["cover"] = if (cover.isNotEmpty()) cover else FieldValue.delete() }, SetOptions.merge())
            .addOnSuccessListener { prefs.edit().putString("profile_sig", sig).apply() }
        try {
            val pp = prefs.getString("photo_path", null)
            val bb = if (pp != null) android.graphics.BitmapFactory.decodeFile(pp) else null
            if (bb != null) {
                val bsc = 512f / maxOf(bb.width, bb.height)
                val btt = if (bsc < 1f) android.graphics.Bitmap.createScaledBitmap(
                    bb, (bb.width * bsc).toInt().coerceAtLeast(1), (bb.height * bsc).toInt().coerceAtLeast(1), true
                ) else bb
                val bbo = java.io.ByteArrayOutputStream()
                btt.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, bbo)
                val big = android.util.Base64.encodeToString(bbo.toByteArray(), android.util.Base64.NO_WRAP)
                if (big.length <= 300000) db.collection("user_photos").document(me).set(hashMapOf<String, Any>("photo" to big))
            }
        } catch (_: Exception) {}
    }

    fun markRead(id: String) { db.collection("notifications").document(id).update("read", true) }

    fun deleteComment(jobId: String, commentId: String, onDone: (Boolean) -> Unit) {
        if (uid() == null || jobId.isBlank() || commentId.isBlank()) { onDone(false); return }
        db.collection("jobs").document(jobId).collection("comments").document(commentId).delete()
            .addOnSuccessListener { bumpCount(jobId, "commentCount", -1); onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun setCommentLike(jobId: String, commentId: String, like: Boolean, ownerUid: String = "", onFail: () -> Unit) {
        val me = uid()
        if (me == null) { onFail(); return }
        val ref = db.collection("jobs").document(jobId).collection("comments").document(commentId).collection("likes").document(me)
        if (like) ref.set(hashMapOf<String, Any>("uid" to me, "createdAt" to FieldValue.serverTimestamp())).addOnSuccessListener { sendNotif(ownerUid, "like", jobId, "liked your comment", commentId) }.addOnFailureListener { onFail() }
        else ref.delete().addOnFailureListener { onFail() }
    }

    fun loadCommentLikes(jobId: String, commentId: String, onDone: (Int, Boolean) -> Unit) {
        if (jobId.isBlank() || commentId.isBlank()) return
        val me = uid()
        db.collection("jobs").document(jobId).collection("comments").document(commentId).collection("likes").get()
            .addOnSuccessListener { s -> onDone(s.size(), me != null && s.documents.any { it.id == me }) }
    }

    fun deleteNotif(id: String) { db.collection("notifications").document(id).delete() }
    fun sendMentions(jobId: String, text: String, picks: Map<String, String>, commentId: String) {
        val me = uid() ?: return
        picks.forEach { (name, id) ->
            if (id != me && text.contains(name)) {
                if (mentionSlot()) sendNotif(id, "mention", jobId, "mentioned you in a comment", commentId)
            }
        }
    }

    fun ago(at: Long): String {
        if (at <= 0L) return "now"
        val m = (System.currentTimeMillis() - at) / 60000L
        return when {
            m < 1 -> "now"
            m < 60 -> "${m}m"
            m < 1440 -> "${m / 60}h"
            else -> "${m / 1440}d"
        }
    }
}
