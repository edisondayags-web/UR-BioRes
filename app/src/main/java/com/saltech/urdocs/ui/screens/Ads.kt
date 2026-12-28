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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
    const val BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    const val NATIVE_ID = "ca-app-pub-3940256099942544/1044960115"

    const val REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
    private var rewardedAd: com.google.android.gms.ads.rewarded.RewardedAd? = null
    private var rewardedLoading = false

    fun loadRewarded(ctx: android.content.Context) {
        if (rewardedLoading || rewardedAd != null) return
        rewardedLoading = true
        com.google.android.gms.ads.rewarded.RewardedAd.load(ctx.applicationContext, REWARDED_ID, AdRequest.Builder().build(), object : com.google.android.gms.ads.rewarded.RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: com.google.android.gms.ads.rewarded.RewardedAd) { rewardedAd = ad; rewardedLoading = false }
            override fun onAdFailedToLoad(e: LoadAdError) { rewardedAd = null; rewardedLoading = false }
        })
    }

    fun withReward(ctx: android.content.Context, onDone: () -> Unit) {
        val act = ctx as? android.app.Activity
        val ad = rewardedAd
        if (act == null || ad == null) { loadRewarded(ctx); onDone(); return }
        var earned = false
        rewardedAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { loadRewarded(act); if (earned) onDone() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { loadRewarded(act); onDone() }
        }
        ad.show(act, com.google.android.gms.ads.OnUserEarnedRewardListener { earned = true })
    }

    var actRef: java.lang.ref.WeakReference<android.app.Activity>? = null
    fun withReward(onDone: () -> Unit) {
        val a = actRef?.get()
        if (a == null) onDone() else withReward(a, onDone)
    }

    fun init(app: android.app.Application) {
        MobileAds.initialize(app)
        loadRewarded(app)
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
internal fun FeedNativeAd(onSkip: suspend () -> Unit = {}) {
    val ctx = LocalContext.current
    var ad by remember { mutableStateOf<NativeAd?>(AdCache.take()) }
    LaunchedEffect(Unit) {
        var n = 0
        while (ad == null) {
            if (n % 10 == 0) AdCache.preload(ctx)
            kotlinx.coroutines.delay(300L)
            n++
            ad = AdCache.take()
        }
    }
    DisposableEffect(Unit) { onDispose { ad?.destroy(); AdCache.preload(ctx) } }
    val a = ad
    if (a != null) AndroidView(factory = { buildFullNativeView(it, a, 110) }, modifier = Modifier.fillMaxSize())
    else Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFF030A1E)), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Text("Sponsored", color = androidx.compose.ui.graphics.Color(0xFF8FA3C7))
    }
}


internal object TopViewIntro {
    var active by mutableStateOf(false)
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
                kotlinx.coroutines.delay(3000)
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
                    "Skip ad \u00b7 TEST",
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

internal object AdCache {
    private const val MAX = 2
    private const val TTL = 50 * 60 * 1000L
    private val ready = ArrayList<Pair<NativeAd, Long>>()
    private var loading = 0
    private var retries = 0
    private val main = android.os.Handler(android.os.Looper.getMainLooper())

    var netFails = 0
    var netBlocked by mutableStateOf(false)

    fun preload(ctx: Context) {
        val app = ctx.applicationContext
        while (ready.isNotEmpty() && System.currentTimeMillis() - ready[0].second > TTL) ready.removeAt(0).first.destroy()
        if (ready.size + loading >= MAX) return
        loading++
        AdLoader.Builder(app, Ads.NATIVE_ID)
            .forNativeAd { a ->
                ready.add(a to System.currentTimeMillis())
                loading--
                retries = 0
                netFails = 0
                netBlocked = false
                preload(app)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(e: LoadAdError) {
                    loading--
                    if (e.code == AdRequest.ERROR_CODE_NETWORK_ERROR) { netFails++; if (netFails >= 3) netBlocked = true }
                    if (retries < 5) { retries++; main.postDelayed({ preload(app) }, 4000L * retries) }
                }
            })
            .build().loadAd(AdRequest.Builder().build())
    }

    fun take(): NativeAd? {
        while (ready.isNotEmpty()) {
            val (a, t) = ready.removeAt(0)
            if (System.currentTimeMillis() - t <= TTL) return a
            a.destroy()
        }
        return null
    }
}

@Composable
internal fun BannerAd(modifier: Modifier = Modifier, visible: Boolean = true) {
    val ctx = LocalContext.current
    val view = remember {
        AdView(ctx).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = Ads.BANNER_ID
            loadAd(AdRequest.Builder().build())
        }
    }
    DisposableEffect(view) { onDispose { view.destroy() } }
    LaunchedEffect(visible) { if (visible) view.resume() else view.pause() }
    Box(modifier.fillMaxWidth().height(if (visible) 50.dp else 0.dp), contentAlignment = Alignment.Center) {
        AndroidView(factory = { view })
    }
}
