package com.saltech.urdocs.ui.screens

import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import kotlin.math.abs
import kotlin.math.roundToInt

private val Blue = Color(0xFF106CF5)
private val Ink = Color(0xFF151A26)
private val Gray = Color(0xFF636C7E)
private val Line = Color(0xFFD8DCE4)
private val Pale = Color(0xFFEAF3FF)
private val Chip = Color(0xFFF0F2F6)

@Composable
private fun T(s: String, size: Int, color: Color = Ink, w: FontWeight = FontWeight.Normal) =
    Text(s, color = color, fontSize = size.sp, fontWeight = w, maxLines = 1)

@Composable
fun PostSettingsScreen(
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    onTarget: (Int, Int, Set<String>) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.let { w ->
                w.setLayout(-1, -1)
                WindowCompat.getInsetsController(w, view).apply {
                    isAppearanceLightStatusBars = true
                    isAppearanceLightNavigationBars = true
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize().background(Color.White)) {
            // 1 dp = 1 pixel ng mockup (1008 px wide)
            val d = Density(constraints.maxWidth / 1008f, 1f)
            CompositionLocalProvider(LocalDensity provides d, LocalTextStyle provides TextStyle()) {
                PsContent(onDismiss, onApply, onTarget)
            }
        }
    }
}

@Composable
private fun PsContent(onDismiss: () -> Unit, onApply: () -> Unit, onTarget: (Int, Int, Set<String>) -> Unit) {
    val ctx = LocalContext.current
    var sel by remember { mutableStateOf(0) }
    val minS = remember { mutableStateOf(18) }
    var ageMin by minS
    val maxS = remember { mutableStateOf(65) }
    var ageMax by maxS
    var roles by remember { mutableStateOf(setOf<String>()) }
    var custom by remember { mutableStateOf(listOf<String>()) }
    var query by remember { mutableStateOf("") }
    var other by remember { mutableStateOf(false) }
    var everyone by remember { mutableStateOf(false) }
    var delTarget by remember { mutableStateOf<String?>(null) }
    var hidden by remember { mutableStateOf(setOf<String>()) }
    var typed by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(1) }
    var menu by remember { mutableStateOf(false) }
    val cur = if (sel == 0) 1 else step
    val price = listOf("Free", "$5", "$10")
    val days = listOf(14, 20, 30)
    val reach = listOf("Standard reach", "Est. reach up to 500 people / day", "Est. reach up to 1k people / day")

    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(84.dp)) {
                RoundBtn(Icons.Outlined.ArrowBackIosNew, Modifier.align(Alignment.CenterStart)) { if (cur == 2) step = 1 else onDismiss() }
                Box(Modifier.align(Alignment.Center)) { T("Post Settings", 50, w = FontWeight.Bold) }
                RoundBtn(Icons.Filled.MoreHoriz, Modifier.align(Alignment.CenterEnd)) { menu = true }
            }
            Spacer(Modifier.height(33.dp))
            if (sel != 0) Row(Modifier.fillMaxWidth().padding(start = 157.dp, end = 158.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.clickable { step = 1 }) { Step("1", cur == 1) }
                Spacer(Modifier.width(20.dp))
                Box(Modifier.clickable { step = 1 }) { T("Duration", 36, if (cur == 1) Ink else Gray, FontWeight.SemiBold) }
                Box(Modifier.padding(horizontal = 22.dp).weight(1f).height(3.dp).background(Line))
                Box(Modifier.clickable { step = 2 }) { Step("2", cur == 2) }
                Spacer(Modifier.width(20.dp))
                Box(Modifier.clickable { step = 2 }) { T("Target", 36, if (cur == 2) Ink else Gray, FontWeight.SemiBold) }
            }
            Spacer(Modifier.height(56.dp))
            Column(Modifier.padding(horizontal = 40.dp)) {
                if (cur == 1) {
                T("Select Duration", 49, w = FontWeight.Bold)
                T("Choose how long your post will be active", 32, Gray)
                Spacer(Modifier.height(30.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    for (i in 0..2) DurCard(i, sel == i, price[i], Modifier.weight(1f)) { sel = i }
                }
                }
                if (cur == 2) {
                Spacer(Modifier.height(48.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        T("Select Target", 49, w = FontWeight.Bold)
                        T("Refine who will see your post", 32, Gray)
                    }
                                    }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth().clickable { everyone = !everyone; if (everyone) { roles = emptySet(); delTarget = null; ageMin = 18; ageMax = 65; } }, verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Checkbox(checked = everyone, onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    T("Don't target. Open to all users.", 30, Gray)
                }
                Spacer(Modifier.height(20.dp))
                Column(Modifier.fillMaxWidth().alpha(if (everyone) 0.4f else 1f).softCard(26).padding(horizontal = 26.dp, vertical = 22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).padding(start = 6.dp)) { T("Age range", 37, w = FontWeight.Medium) }
                        Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Pale).padding(horizontal = 22.dp, vertical = 10.dp)) {
                            AgeLabel(minS, maxS)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box {
                        AgeSliderHost(minS, maxS)
                        if (everyone) Box(Modifier.matchParentSize().pointerInput(Unit) { awaitPointerEventScope { while (true) { awaitPointerEvent().changes.forEach { it.consume() } } } })
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp)) {
                        Box(Modifier.weight(1f)) { T("18", 24, Color(0xFFA5ACBA)) }
                        T("65", 24, Color(0xFFA5ACBA))
                    }
                }
                Spacer(Modifier.height(38.dp))
                val base = listOf(
                    listOf("Engineer", "Doctor", "Nurse"),
                    listOf("Driver", "Laborer", "Welder"),
                    listOf("Cashier", "Helper", "Teacher"),
                    listOf("Security Guard", "Electrician"),
                    listOf("Software Developer", "Ads Manager"),
                    listOf("Cook", "Other")
                )
                val baseF = base.map { r -> r.filter { it !in hidden } }.filter { it.isNotEmpty() }
                val rows = if (query.isBlank()) baseF + custom.chunked(2)
                    else (baseF.flatten() - "Other" + custom).filter { it.contains(query.trim(), true) }.chunked(2) + listOf(listOf("Other"))
                Column(Modifier.alpha(if (everyone) 0.4f else 1f), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            row.forEach { r ->
                                RoleChip(r, r in roles, delTarget == r, r != "Other" && !everyone, { delTarget = r }, { if (r in custom) custom = custom - r else hidden = hidden + r; roles = roles - r; delTarget = null }) {
                                    if (everyone) { } else if (r == "Other") other = !other
                                    else roles = if (r in roles) roles - r else roles + r
                                }
                            }
                        }
                    }
                }
                if (other) {
                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth().height(86.dp).softCard(22).padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PsInput(typed, "Type a role...", Modifier.weight(1f)) { typed = it.take(30) }
                        Box(Modifier.clickable {
                            val t = typed.trim()
                            if (t.isNotEmpty()) {
                                val all = listOf("Engineer", "Doctor", "Nurse", "Driver", "Laborer", "Welder", "Cashier", "Helper", "Teacher", "Security Guard", "Electrician", "Software Developer", "Ads Manager", "Cook") + custom
                                val name = all.firstOrNull { it.equals(t, true) } ?: t
                                if (name !in all) custom = custom + name
                                roles = roles + name
                                hidden = hidden - name
                                typed = ""
                                other = false
                            }
                        }.padding(12.dp)) { T("Add", 36, Blue, FontWeight.Bold) }
                    }
                }
                }
                Spacer(Modifier.height(30.dp))
            }
        }
        Row(
            Modifier.fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(Color.White)
                .padding(start = 34.dp, end = 34.dp, top = 26.dp, bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                T("Total", 28, Gray)
                Row(verticalAlignment = Alignment.Bottom) {
                    T(price[sel], 46, w = FontWeight.Bold)
                    T(" / ${days[sel]} days", 30, Gray)
                }
                if (sel != 0) Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, null, tint = Blue, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    T(reach[sel], 22, Gray)
                }
            }
            Spacer(Modifier.width(16.dp))
            Row(
                Modifier.width(506.dp).height(125.dp).clip(RoundedCornerShape(24.dp)).background(Blue)
                    .clickable {
                        if (sel != 0 && cur == 1) { step = 2; return@clickable }
                        if (sel == 0) onTarget(18, 65, emptySet()) else onTarget(ageMin, ageMax, roles)
                        puPickedDays = days[sel]
                        onApply()
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                T(if (sel != 0 && cur == 1) "Next" else "Apply and post", 42, Color.White, FontWeight.Bold)
                Spacer(Modifier.width(58.dp))
                Icon(Icons.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(52.dp))
            }
        }
    }
    if (menu) Box(Modifier.fillMaxSize().clickable { menu = false }.systemBarsPadding()) {
        Column(Modifier.align(Alignment.TopEnd).padding(top = 90.dp, end = 20.dp).width(340.dp).softCard(22)) {
            Box(Modifier.fillMaxWidth().clickable {
                sel = 0; step = 1; ageMin = 18; ageMax = 65; roles = emptySet(); custom = emptyList(); query = ""; other = false; typed = ""; menu = false
            }.padding(30.dp)) { T("Reset", 36) }
            Box(Modifier.fillMaxWidth().clickable { menu = false; onDismiss() }.padding(30.dp)) { T("Cancel post", 36, Color(0xFFD32F2F)) }
        }
    }
}

private fun Modifier.softCard(r: Int) = this
    .shadow(6.dp, RoundedCornerShape(r.dp))
    .background(Color.White)
    .border(2.dp, Color(0xFFE6E9EF), RoundedCornerShape(r.dp))

@Composable
private fun RoundBtn(icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.size(80.dp).clip(CircleShape).background(Chip).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Ink, modifier = Modifier.size(42.dp))
    }
}

@Composable
private fun Step(n: String, on: Boolean) {
    Box(
        Modifier.size(60.dp).clip(CircleShape).background(if (on) Blue else Color.White)
            .border(4.dp, if (on) Blue else Line, CircleShape),
        contentAlignment = Alignment.Center
    ) { T(n, 30, if (on) Color.White else Gray, FontWeight.Bold) }
}

@Composable
private fun DurCard(i: Int, on: Boolean, price: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Box(modifier) {
        Column(
            Modifier.fillMaxWidth().height(412.dp).clip(shape)
                .background(if (on) Pale else Color.White)
                .border(if (on) 4.dp else 2.dp, if (on) Blue else Line, shape)
                .clickable { onClick() },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(28.dp))
            T(listOf("14D", "20D", "30D")[i], 50, w = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.clip(RoundedCornerShape(12.dp)).background(if (on) Blue else Chip).padding(horizontal = 16.dp, vertical = 5.dp)) {
                T(price, 32, if (on) Color.White else Ink, FontWeight.SemiBold)
            }
            Column(Modifier.height(96.dp).padding(top = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (i == 0) {
                    Box(Modifier.width(116.dp).height(2.dp).background(Line))
                    T("Default", 25, Gray)
                } else {
                    T("Est. reach up to", 25, Gray)
                    T(if (i == 1) "500 people / day" else "1k people / day", 25, Ink, FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            Icon(if (i == 1) Icons.Filled.Groups else Icons.Outlined.EventNote, null,
                tint = if (on) Blue else Color(0xFF9AA5B8), modifier = Modifier.size(46.dp))
            Spacer(Modifier.height(14.dp))
            T("Stays active ${listOf(14, 20, 30)[i]} days", 25, Gray)
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(if (on) Blue else Color.White)
                    .border(3.dp, if (on) Blue else Color(0xFFC3C9D4), CircleShape),
                contentAlignment = Alignment.Center
            ) { if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(28.dp)) }
        }
        if (i == 1) Box(
            Modifier.align(Alignment.TopEnd).offset(x = (-6).dp, y = (-12).dp)
                .clip(RoundedCornerShape(12.dp)).background(Blue).padding(horizontal = 12.dp, vertical = 4.dp)
        ) { T("POPULAR", 25, Color.White, FontWeight.Bold) }
    }
}

@Composable
private fun AgeSlider(min: Int, max: Int, onChange: (Int, Int) -> Unit) {
    val lo by rememberUpdatedState(min)
    val hi by rememberUpdatedState(max)
    val change by rememberUpdatedState(onChange)
    var left by remember { mutableStateOf(true) }
    Canvas(
        Modifier.fillMaxWidth().height(70.dp)
            .pointerInput(Unit) {
                fun age(x: Float): Int {
                    val pad = 24.dp.toPx()
                    return (18 + ((x - pad) / (size.width - pad * 2)).coerceIn(0f, 1f) * 47).roundToInt()
                }
                detectTapGestures { p ->
                    val a = age(p.x)
                    if (abs(a - lo) <= abs(a - hi)) change(a.coerceAtMost(hi), hi) else change(lo, a.coerceAtLeast(lo))
                }
            }
            .pointerInput(Unit) {
                fun age(x: Float): Int {
                    val pad = 24.dp.toPx()
                    return (18 + ((x - pad) / (size.width - pad * 2)).coerceIn(0f, 1f) * 47).roundToInt()
                }
                detectHorizontalDragGestures(
                    onDragStart = { p ->
                        val a = age(p.x)
                        left = if (lo == hi) a < lo else abs(a - lo) <= abs(a - hi)
                    }
                ) { c, _ ->
                    c.consume()
                    val a = age(c.position.x)
                    if (left) change(a.coerceAtMost(hi), hi) else change(lo, a.coerceAtLeast(lo))
                }
            }
    ) {
        val pad = 24.dp.toPx()
        val y = size.height / 2
        val x1 = pad + (size.width - pad * 2) * (min - 18) / 47f
        val x2 = pad + (size.width - pad * 2) * (max - 18) / 47f
        drawLine(Color(0xFFE2E5EC), Offset(pad, y), Offset(size.width - pad, y), 12.dp.toPx(), StrokeCap.Round)
        drawLine(Blue, Offset(x1, y), Offset(x2, y), 12.dp.toPx())
        for (x in listOf(x1, x2)) {
            drawCircle(Color.White, 23.dp.toPx(), Offset(x, y))
            drawCircle(Blue, 23.dp.toPx(), Offset(x, y), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
        }
    }
}

@Composable
private fun PsInput(value: String, hint: String, modifier: Modifier, onChange: (String) -> Unit) {
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = true, modifier = modifier,
        textStyle = TextStyle(color = Ink, fontSize = 36.sp),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) T(hint, 36, Color(0xFF858D9D))
                inner()
            }
        }
    )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun RoleChip(name: String, on: Boolean, del: Boolean, canDel: Boolean, onLong: () -> Unit, onDelete: () -> Unit, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier.height(71.dp).clip(shape).background(if (on) Blue else Color.White)
            .border(2.dp, if (on) Blue else Line, shape)
            .combinedClickable(onClick = { if (del) onDelete() else onClick() }, onLongClick = { if (canDel) onLong() }).padding(horizontal = if (on || del) 30.dp else 37.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (del) {
            Icon(Icons.Filled.Delete, null, tint = Color(0xFFE53935), modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(16.dp))
        } else if (on) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(16.dp))
        }
        T(name, 37, if (on) Color.White else Color(0xFF465066), FontWeight.Medium)
    }
}

@Composable
private fun AgeLabel(lo: androidx.compose.runtime.MutableState<Int>, hi: androidx.compose.runtime.MutableState<Int>) {
    T("${lo.value} - ${hi.value}", 37, w = FontWeight.Bold)
}

@Composable
private fun AgeSliderHost(lo: androidx.compose.runtime.MutableState<Int>, hi: androidx.compose.runtime.MutableState<Int>) {
    AgeSlider(lo.value, hi.value) { a, b -> lo.value = a; hi.value = b }
}
