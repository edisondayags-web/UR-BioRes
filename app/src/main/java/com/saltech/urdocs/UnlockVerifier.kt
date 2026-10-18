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

    // ---- Expiring codes (JR / BUNDLE): unang 3 chars = araw ng expiry, huling 5 = HMAC ----
    fun todayDay(): Int = (System.currentTimeMillis() / 86400000L - 20454L).toInt()

    fun expiringCodeFor(order: String, kind: String, day: Int): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(BuildConfig.UNLOCK_SECRET.toByteArray(), "HmacSHA256"))
        val d = mac.doFinal((order.trim().uppercase() + "|" + kind.trim().uppercase() + "|" + day).toByteArray())
        val e = "" + A[(day shr 10) and 31] + A[(day shr 5) and 31] + A[day and 31]
        val c = e + (0 until 5).map { A[(d[it].toInt() and 0xFF) % 32] }.joinToString("")
        return c.substring(0, 4) + "-" + c.substring(4)
    }

    fun expiryOf(context: Context, input: String, kind: String): Int? {
        val clean = input.trim().uppercase().replace(" ", "").replace("-", "")
        if (clean.length != 8) return null
        val idx = clean.take(3).map { A.indexOf(it) }
        if (idx.any { it < 0 }) return null
        val day = (idx[0] shl 10) or (idx[1] shl 5) or idx[2]
        val expected = expiringCodeFor(orderCode(context), kind, day).replace("-", "")
        return if (clean == expected) day else null
    }
}
