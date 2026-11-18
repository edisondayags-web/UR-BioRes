package com.saltech.urdocs.ui.screens

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.Color as CColor
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import kotlinx.coroutines.delay

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

internal fun buildFullNativeView(ctx: Context, ad: NativeAd, bottomDp: Int, delayMs: Long = 300L): NativeAdView {
    val dp = ctx.resources.displayMetrics.density
    fun px(v: Int) = (v * dp).toInt()
    val root = NativeAdView(ctx)
    root.setBackgroundColor(Color.BLACK)
    val frame = FrameLayout(ctx)
    val media = MediaView(ctx)
    media.setImageScaleType(ImageView.ScaleType.CENTER_CROP)
    frame.addView(media, FrameLayout.LayoutParams(MATCH, MATCH))
    val shade = View(ctx)
    shade.background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0x00000000, 0xCC000000.toInt()))
    frame.addView(shade, FrameLayout.LayoutParams(MATCH, px(340), Gravity.BOTTOM))
    val col = LinearLayout(ctx)
    col.orientation = LinearLayout.VERTICAL
    col.setPadding(px(16), 0, px(16), px(bottomDp))
    val tag = TextView(ctx).apply {
        text = "Ad · Sponsored"
        setTextColor(Color.WHITE)
        textSize = 11f
        setPadding(px(8), px(3), px(8), px(3))
        background = GradientDrawable().apply { setColor(0x66000000); cornerRadius = px(6).toFloat() }
    }
    val head = TextView(ctx).apply {
        text = ad.headline
        setTextColor(Color.WHITE)
        textSize = 20f
        setTypeface(typeface, Typeface.BOLD)
    }
    val body = TextView(ctx).apply {
        text = ad.body ?: ""
        setTextColor(Color.parseColor("#E3EAF8"))
        textSize = 14f
        maxLines = 2
        visibility = if (ad.body == null) View.GONE else View.VISIBLE
    }
    val cta = Button(ctx).apply {
        text = ad.callToAction ?: "Learn more"
        setTextColor(Color.WHITE)
        isAllCaps = false
        background = GradientDrawable().apply { setColor(Color.parseColor("#FE2C55")); cornerRadius = px(8).toFloat() }
    }
    col.addView(tag, LinearLayout.LayoutParams(WRAP, WRAP).apply { bottomMargin = px(8) })
    col.addView(head)
    col.addView(body, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = px(4) })
    col.addView(cta, LinearLayout.LayoutParams(MATCH, px(48)).apply { topMargin = px(12) })
    frame.addView(col, FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM))
    root.addView(frame, ViewGroup.LayoutParams(MATCH, MATCH))
    root.headlineView = head
    root.bodyView = body
    root.callToActionView = cta
    root.mediaView = media
    root.setNativeAd(ad)
    listOf<View>(tag, head, body, cta).forEachIndexed { i, v ->
        v.alpha = 0f
        v.translationY = px(24).toFloat()
        v.animate().alpha(1f).translationY(0f).setStartDelay(delayMs + i * 300L).setDuration(900L).start()
    }
    return root
}

@Composable
internal fun ColdStartSplash(onDone: () -> Unit) {
    val ctx = LocalContext.current
    var ad by remember { mutableStateOf<NativeAd?>(null) }
    var sec by remember { mutableStateOf(7) }
    DisposableEffect(Unit) {
        AdLoader.Builder(ctx, Ads.NATIVE_ID)
            .forNativeAd { a -> ad = a }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(e: LoadAdError) { onDone() }
            })
            .build().loadAd(AdRequest.Builder().build())
        onDispose { ad?.destroy() }
    }
    LaunchedEffect(Unit) { delay(2500); if (ad == null) onDone() }
    LaunchedEffect(ad) {
        if (ad != null) {
            while (sec > 0) { delay(1000); sec -= 1 }
            onDone()
        }
    }
    Box(Modifier.fillMaxSize().background(CColor(0xFF030A1E)).pointerInput(Unit) { detectTapGestures { } }) {
        val a = ad
        if (a != null) {
            AndroidView(factory = { buildFullNativeView(it, a, 110, 3500L) }, modifier = Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp)
                    .background(CColor(0x99000000), RoundedCornerShape(50))
                    .clickable { onDone() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Skip ad · " + sec, color = CColor.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
        var showBar by remember { mutableStateOf(false) }
        LaunchedEffect(ad) { if (ad != null) { delay(3500); showBar = true } }
        androidx.compose.animation.AnimatedVisibility(
            visible = showBar,
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(1400)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            AppBottomBar(selected = "home", transparent = true, onProfile = {}, onChat = {}, onPost = {}, onInbox = {})
        }
    }
}

fun attachColdStartSplash(act: Activity) {
    val cv = ComposeView(act)
    cv.setContent { ColdStartSplash { cv.post { (cv.parent as? ViewGroup)?.removeView(cv) } } }
    act.addContentView(cv, ViewGroup.LayoutParams(MATCH, MATCH))
}
