package com.saltech.urdocs.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Handler
import android.os.Looper
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

object CloudUpload {
    private const val CLOUD = "nhvjwqme"
    private const val PRESET = "urjobres"

    fun upload(ctx: Context, uri: Uri, done: (String?) -> Unit) {
        val main = Handler(Looper.getMainLooper())
        Thread {
            var url: String? = null
            try {
                val bytes = compress(ctx, uri)
                val b = "----ur" + System.currentTimeMillis()
                val c = URL("https://api.cloudinary.com/v1_1/$CLOUD/image/upload").openConnection() as HttpURLConnection
                c.requestMethod = "POST"
                c.doOutput = true
                c.connectTimeout = 15000
                c.readTimeout = 30000
                c.setRequestProperty("Content-Type", "multipart/form-data; boundary=$b")
                c.outputStream.use { o ->
                    o.write("--$b\r\nContent-Disposition: form-data; name=\"upload_preset\"\r\n\r\n$PRESET\r\n".toByteArray())
                    o.write("--$b\r\nContent-Disposition: form-data; name=\"file\"; filename=\"p.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n".toByteArray())
                    o.write(bytes)
                    o.write("\r\n--$b--\r\n".toByteArray())
                }
                if (c.responseCode == 200) {
                    val txt = c.inputStream.bufferedReader().readText()
                    url = org.json.JSONObject(txt).getString("secure_url")
                }
            } catch (e: Exception) { url = null }
            main.post { done(url) }
        }.start()
    }

    private fun compress(ctx: Context, uri: Uri): ByteArray {
        val bo = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bo) }
        var sample = 1
        while (maxOf(bo.outWidth, bo.outHeight) / sample > 2200) sample *= 2
        val bmp0 = ctx.contentResolver.openInputStream(uri).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }!!
        val rot = try {
            ctx.contentResolver.openInputStream(uri).use {
                android.media.ExifInterface(it!!).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1)
            }
        } catch (e: Exception) { 1 }
        val deg = when (rot) { 6 -> 90f; 3 -> 180f; 8 -> 270f; else -> 0f }
        val s = minOf(1f, 1080f / maxOf(bmp0.width, bmp0.height))
        val m = Matrix().apply { postScale(s, s); postRotate(deg) }
        val bmp = Bitmap.createBitmap(bmp0, 0, 0, bmp0.width, bmp0.height, m, true)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, out)
        return out.toByteArray()
    }
}
