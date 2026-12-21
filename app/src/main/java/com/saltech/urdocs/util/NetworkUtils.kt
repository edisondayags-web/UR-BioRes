package com.saltech.urdocs.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

fun isInternetAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun rememberConnectivityState(): State<Boolean> {
    val context = LocalContext.current
    val connectionState = remember { mutableStateOf(isInternetAvailable(context)) }

    DisposableEffect(Unit) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                connectionState.value = true
            }
            override fun onLost(network: android.net.Network) {
                connectionState.value = false
            }
        }
        cm.registerDefaultNetworkCallback(callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }
    return connectionState
}

suspend fun pingServer(): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    try {
        val c = java.net.URL("https://ur-biores-e6db4.web.app").openConnection() as java.net.HttpURLConnection
        c.connectTimeout = 3000
        c.readTimeout = 3000
        c.requestMethod = "HEAD"
        c.responseCode
        c.disconnect()
        true
    } catch (e: Exception) {
        false
    }
}

@Composable
fun rememberRealConnectivityState(retryKey: Int = 0): State<Boolean> {
    val networkState = rememberConnectivityState()
    val real = remember { mutableStateOf(true) }
    val vpnCtx = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(networkState.value, retryKey) {
        while (true) {
            real.value = if (!networkState.value || isVpnActive(vpnCtx)) false else pingServer()
            kotlinx.coroutines.delay(if (real.value) 15000L else 3000L)
        }
    }
    return real
}

fun isVpnActive(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
}
