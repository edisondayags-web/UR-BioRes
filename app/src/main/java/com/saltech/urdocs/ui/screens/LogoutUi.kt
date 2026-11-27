package com.saltech.urdocs.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object LogoutUi {
    private fun act(c: Context): Activity? {
        var x = c
        while (x is ContextWrapper) { if (x is Activity) return x; x = x.baseContext }
        return null
    }

    fun confirm(context: Context, onConfirm: () -> Unit) {
        val a = act(context) ?: run { onConfirm(); return }
        val root = a.window.decorView as ViewGroup
        val cv = ComposeView(a)
        val remove = { cv.post { root.removeView(cv); cv.disposeComposition() }; Unit }
        cv.setContent {
            LogoutDialogContent(
                onNo = { remove() },
                onYes = { remove(); onConfirm(); toast(a) }
            )
        }
        root.addView(cv, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }

    private fun toast(a: Activity) {
        val root = a.window.decorView as ViewGroup
        val cv = ComposeView(a)
        cv.setContent { LogoutToastContent(onGone = { cv.post { root.removeView(cv); cv.disposeComposition() } }) }
        val lp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        lp.bottomMargin = (96 * a.resources.displayMetrics.density).toInt()
        root.addView(cv, lp)
    }
}

@Composable
private fun LogoutDialogContent(onNo: () -> Unit, onYes: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { visible = true }
    val fade by animateFloatAsState(if (visible) 1f else 0f, tween(200), label = "lf")
    val pop by animateFloatAsState(if (visible) 1f else 0f, tween(260, easing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.2f)), label = "lp")
    fun close(then: () -> Unit) {
        if (done) return
        done = true
        scope.launch { visible = false; delay(200); then() }
    }
    BackHandler { close(onNo) }
    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f * fade))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { close(onNo) },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.width(280.dp)
                .graphicsLayer { val s = 0.88f + 0.12f * pop; scaleX = s; scaleY = s; alpha = fade }
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1C1C1E))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .padding(20.dp)
        ) {
            Text("Log out", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Text("Are you sure you want to log out?", color = Color(0xFFB4B4BC), fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DlgBtn("Cancel", Color(0xFF2C2C2E), Modifier.weight(1f)) { close(onNo) }
                DlgBtn("Yes", Color(0xFFE5484D), Modifier.weight(1f)) { close(onYes) }
            }
        }
    }
}

@Composable
private fun DlgBtn(label: String, bg: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(40.dp).clip(RoundedCornerShape(10.dp)).background(bg).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
}

@Composable
private fun LogoutToastContent(onGone: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val p by animateFloatAsState(if (visible) 1f else 0f, tween(300), label = "tp")
    LaunchedEffect(Unit) {
        visible = true
        delay(2200)
        visible = false
        delay(320)
        onGone()
    }
    Row(
        Modifier
            .graphicsLayer { alpha = p; translationY = (1f - p) * 24.dp.toPx() }
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1C1C1E))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Outlined.CheckCircle, null, tint = Color(0xFF3DD68C), modifier = Modifier.size(18.dp))
        Text("You've been logged out", color = Color.White, fontSize = 14.sp)
    }
}
