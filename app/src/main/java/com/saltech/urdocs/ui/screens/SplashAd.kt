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
    return root
}

