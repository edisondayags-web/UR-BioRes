package com.saltech.urdocs.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.UriHandler

fun openTab(ctx: Context, url: String) {
    try {
        val tab = androidx.browser.customtabs.CustomTabsIntent.Builder().build()
        tab.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        tab.launchUrl(ctx, Uri.parse(url))
    } catch (e: Exception) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {}
    }
}

@Composable
fun rememberTabUriHandler(): UriHandler {
    val ctx = LocalContext.current
    return remember(ctx) {
        object : UriHandler {
            override fun openUri(uri: String) {
                if (uri.contains("ur-biores-e6db4.web.app/p/") && JobSocial.openPost != null) JobSocial.openPost?.invoke(uri.substringAfter("/p/").substringBefore("?").substringBefore("/")) else if (uri.startsWith("http", true)) openTab(ctx, uri)
                else try {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {}
            }
        }
    }
}
