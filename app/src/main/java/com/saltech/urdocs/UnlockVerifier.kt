package com.saltech.urdocs

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object UnlockVerifier {
    private const val A = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun orderCode(context: Context): String {
        val id = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
        val d = MessageDigest.getInstance("SHA-256").digest(("urdocs:" + id).toByteArray())
        return "UR-" + (0 until 6).map { A[(d[it].toInt() and 0xFF) % 32] }.joinToString("")
    }

    fun unlockCodeFor(order: String, kind: String = "PRO"): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(BuildConfig.UNLOCK_SECRET.toByteArray(), "HmacSHA256"))
        val msg = order.trim().uppercase() + "|" + kind.trim().uppercase()
        val d = mac.doFinal(msg.toByteArray())
        val c = (0 until 8).map { A[(d[it].toInt() and 0xFF) % 32] }.joinToString("")
        return c.substring(0, 4) + "-" + c.substring(4)
    }

    fun verify(context: Context, input: String, kind: String = "PRO"): Boolean {
        val clean = input.trim().uppercase().replace(" ", "")
        return clean == unlockCodeFor(orderCode(context), kind)
    }
}
