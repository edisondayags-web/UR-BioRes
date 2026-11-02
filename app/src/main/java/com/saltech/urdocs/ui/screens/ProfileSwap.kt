package com.saltech.urdocs.ui.screens

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import java.io.File

object ProfileSwap {
    fun ensureOwner(ctx: Context, prefs: SharedPreferences) {
        val me = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val owner = prefs.getString("profile_owner", "") ?: ""
        if (owner == me) return
        val e = prefs.edit()
        if (owner.isNotEmpty()) {
            val dir = ctx.filesDir
            val photo = File(dir, "profile_photo.jpg")
            val cover = File(dir, "profile_cover.jpg")
            if (photo.exists()) photo.renameTo(File(dir, "profile_photo_" + owner + ".jpg"))
            if (cover.exists()) cover.renameTo(File(dir, "profile_cover_" + owner + ".jpg"))
            e.putString("nick_" + owner, prefs.getString("nickname", "") ?: "")
            val ph = File(dir, "profile_photo_" + me + ".jpg")
            val cv = File(dir, "profile_cover_" + me + ".jpg")
            if (ph.exists()) { ph.renameTo(photo); e.putString("photo_path", photo.absolutePath) } else e.remove("photo_path")
            if (cv.exists()) { cv.renameTo(cover); e.putString("cover_path", cover.absolutePath) } else e.remove("cover_path")
            val n = prefs.getString("nick_" + me, "") ?: ""
            if (n.isNotEmpty()) e.putString("nickname", n) else e.remove("nickname")
            e.remove("profile_sig")
        }
        e.putString("profile_owner", me).apply()
    }
}
