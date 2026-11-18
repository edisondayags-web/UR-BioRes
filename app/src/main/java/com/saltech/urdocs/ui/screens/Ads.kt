package com.saltech.urdocs.ui.screens

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.*
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.nativead.*

internal fun isAdPage(page: Int): Boolean = (page + 1) % 6 == 0
internal fun adPostIndex(page: Int): Int = page - (page + 1) / 6

object Ads {
    const val APP_OPEN_ID = "ca-app-pub-3940256099942544/9257395921"
    const val NATIVE_ID = "ca-app-pub-3940256099942544/1044960115"
    var wentBg = false
    var coldAct: Activity? = null
    var coldDeadline = 0L
    private var openAd: AppOpenAd? = null
    private var loading = false
    private var showing = false
    private var loadedAt = 0L
    private var lastShown = 0L

    fun init(app: android.app.Application) {
        MobileAds.initialize(app)
        load(app)
    }

    fun load(ctx: Context) {
        if (loading || openAd != null) return
        loading = true
        AppOpenAd.load(ctx.applicationContext, APP_OPEN_ID, AdRequest.Builder().build(), object : AppOpenAd.AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) { openAd = ad; loading = false; loadedAt = System.currentTimeMillis(); val ca = coldAct; coldAct = null; if (ca != null && System.currentTimeMillis() < coldDeadline) maybeShow(ca) }
            override fun onAdFailedToLoad(e: LoadAdError) { loading = false; android.util.Log.e("UR_ADS", "AppOpen failed: " + e.code + " " + e.message); val c = coldAct; if (c != null) c.runOnUiThread { android.widget.Toast.makeText(c, "AppOpen ad failed: " + e.code + " " + e.message, android.widget.Toast.LENGTH_LONG).show() } }
        })
    }

    fun maybeShow(act: Activity) {
        if (showing) return
        val ad = openAd
        if (ad == null) { load(act); return }
        if (System.currentTimeMillis() - loadedAt > 14400000L) { openAd = null; load(act); return }
        if (System.currentTimeMillis() - lastShown < 120000L) return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { showing = false; openAd = null; load(act) }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { showing = false; openAd = null; load(act) }
        }
        showing = true
        lastShown = System.currentTimeMillis()
        ad.show(act)
    }
}

private fun buildNativeView(ctx: Context, ad: NativeAd): NativeAdView {
    val dp = ctx.resources.displayMetrics.density
    fun px(v: Int) = (v * dp).toInt()
    val root = NativeAdView(ctx)
    root.setBackgroundColor(Color.parseColor("#030A1E"))
    val col = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(px(16), px(90), px(16), px(110)) }
    val tag = TextView(ctx).apply { text = "Ad · Sponsored"; setTextColor(Color.parseColor("#8FA3C7")); textSize = 12f }
    val media = MediaView(ctx)
    val head = TextView(ctx).apply { text = ad.headline; setTextColor(Color.WHITE); textSize = 20f; setTypeface(typeface, Typeface.BOLD) }
    val body = TextView(ctx).apply { text = ad.body ?: ""; setTextColor(Color.parseColor("#C9D4EE")); textSize = 14f; maxLines = 3 }
    val cta = Button(ctx).apply {
        text = ad.callToAction ?: "Learn more"
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply { setColor(Color.parseColor("#FE2C55")); cornerRadius = px(10).toFloat() }
    }
    col.addView(tag)
    col.addView(media, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply { topMargin = px(12); bottomMargin = px(12) })
    col.addView(head)
    col.addView(body)
    col.addView(cta, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px(48)).apply { topMargin = px(12) })
    root.addView(col, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    root.headlineView = head
    root.bodyView = body
    root.callToActionView = cta
    root.mediaView = media
    root.setNativeAd(ad)
    return root
}

@Composable
internal fun FeedNativeAd() {
    val ctx = LocalContext.current
    var ad by remember { mutableStateOf<NativeAd?>(null) }
    var failed by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        AdLoader.Builder(ctx, Ads.NATIVE_ID)
            .forNativeAd { a -> ad = a }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(e: LoadAdError) { failed = true }
            })
            .build().loadAd(AdRequest.Builder().build())
        onDispose { ad?.destroy() }
    }
    val a = ad
    if (a != null) AndroidView(factory = { buildFullNativeView(it, a, 110) }, modifier = Modifier.fillMaxSize())
    else Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFF030A1E)), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Text(if (failed) "Ad unavailable" else "Sponsored", color = androidx.compose.ui.graphics.Color(0xFF8FA3C7))
    }
}


internal object TopViewIntro {
    var active by mutableStateOf(true)
    var barOn by mutableStateOf(false)
}

@Composable
internal fun TopViewIntroOverlay() {
    if (TopViewIntro.active) {
        val ctx = LocalContext.current
        var ad by remember { mutableStateOf<NativeAd?>(null) }
        var showSkip by remember { mutableStateOf(false) }
        DisposableEffect(Unit) {
            AdLoader.Builder(ctx, Ads.NATIVE_ID)
                .forNativeAd { a -> ad = a }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(e: LoadAdError) {
                        android.util.Log.e("UR_ADS", "TopView failed: " + e.code + " " + e.message)
                        TopViewIntro.active = false
                    }
                })
                .withNativeAdOptions(NativeAdOptions.Builder().setVideoOptions(VideoOptions.Builder().setStartMuted(false).build()).build())
                .build().loadAd(AdRequest.Builder().build())
            onDispose { ad?.destroy() }
        }
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(3000)
            if (ad == null) TopViewIntro.active = false
        }
        LaunchedEffect(ad) {
            if (ad != null) {
                kotlinx.coroutines.delay(4000)
                TopViewIntro.barOn = true
                showSkip = true
            }
        }
        Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black).pointerInput(Unit) { detectTapGestures { } }) {
            val a = ad
            if (a != null) AndroidView(factory = { buildFullNativeView(it, a, 40) }, modifier = Modifier.fillMaxSize())
            androidx.compose.animation.AnimatedVisibility(
                visible = showSkip,
                modifier = Modifier.align(Alignment.TopEnd),
                enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween<Float>(600))
            ) {
                androidx.compose.material3.Text(
                    "Skip ad",
                    color = androidx.compose.ui.graphics.Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.statusBarsPadding().padding(12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(androidx.compose.ui.graphics.Color(0x99000000))
                        .clickable { TopViewIntro.active = false; TopViewIntro.barOn = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}
