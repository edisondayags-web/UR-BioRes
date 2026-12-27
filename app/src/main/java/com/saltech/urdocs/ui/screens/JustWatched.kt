package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object Jw {
    val last = mutableStateMapOf<String, String>()
    var y: Float? = null
}

@Composable
fun JwTile(owner: String, id: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val watched = Jw.last[owner] == id
    if (watched) DisposableEffect(id) { onDispose { Jw.y = null } }
    Box(if (watched) modifier.onGloballyPositioned { Jw.y = it.positionInWindow().y } else modifier) {
        content()
        if (watched) Box(Modifier.matchParentSize().background(Color(0x77000000), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Text("Just watched", color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable
fun JwButton(owner: String, ids: List<String>, state: ScrollableState, showTab: (String) -> Unit) {
    val id = Jw.last[owner] ?: return
    if (id !in ids) return
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val step = with(density) { 300.dp.toPx() }
    val target = with(density) { 250.dp.toPx() }
    val offset = with(density) { IntOffset(16.dp.roundToPx(), -16.dp.roundToPx()) }
    Popup(alignment = Alignment.BottomStart, offset = offset) {
        Text("Just watched", color = Color.White, fontSize = 13.sp, modifier = Modifier
            .background(Color(0xEE14213D), RoundedCornerShape(24.dp))
            .clickable {
                scope.launch {
                    showTab(id)
                    delay(100)
                    var n = 0
                    while (Jw.y == null && state.canScrollForward && n++ < 200) state.animateScrollBy(step)
                    n = 0
                    while (Jw.y == null && state.canScrollBackward && n++ < 200) state.animateScrollBy(-step)
                    Jw.y?.let { state.animateScrollBy(it - target) }
                }
            }
            .padding(horizontal = 16.dp, vertical = 10.dp))
    }
}
