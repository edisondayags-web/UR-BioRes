package com.saltech.urdocs.ui.screens
import androidx.compose.animation.core.animateFloat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp

private val DsCardBg = Color(0xFF131316)
private val DsInner = Color(0xFF1F1F23)
private val DsBorder = Color(0xFF2E2E33)
private val DsText = Color.White
private val DsDim = Color(0xFF9A9AA2)
private val DsBlue = Color(0xFF4C8DFF)
private val DsGreen = Color(0xFF22C55E)
private val DsAmber = Color(0xFFF59E0B)
private val DsRed = Color(0xFFEF4444)
private val DsPurple = Color(0xFF8B5CF6)
private val DsGray = Color(0xFF8A94A6)
private val Mono = FontFamily.Monospace

// ---------- helpers para sa Reports ----------
internal fun dsReportIsComment(d: Map<String, Any?>): Boolean {
    val t = ((d["type"] ?: d["kind"] ?: d["targetType"]) as? String)?.lowercase() ?: ""
    if (t.isNotEmpty()) return t.contains("comment")
    return d.containsKey("commentId") || d.containsKey("commentText")
}

internal fun dsReportSecs(d: Map<String, Any?>): Long =
    ((d["createdAt"] ?: d["ts"]) as? Timestamp)?.seconds ?: 0L

// ---------- base pieces ----------
@Composable
private fun DsCard(
    modifier: Modifier = Modifier,
    borderColor: Color = DsBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    var m = modifier.clip(shape).background(DsCardBg, shape).border(BorderStroke(1.dp, borderColor), shape)
    if (onClick != null) m = m.clickable { onClick() }
    Column(m.padding(20.dp), content = content)
}

@Composable
private fun DsLabel(text: String) {
    Text(text, color = DsDim, fontSize = 12.sp, fontFamily = Mono, fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp)
}

@Composable
private fun DsDot(c: Color) {
    Box(Modifier.size(9.dp).clip(CircleShape).background(c))
}

@Composable
private fun DsDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(DsBorder))
}

@Composable
private fun DsBar(fraction: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(DsBorder)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(5.dp).background(color))
    }
}

@Composable
private fun DsSegments(filled: Int, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        for (i in 1..5) {
            Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (i <= filled) color else DsBorder))
        }
    }
}

@Composable
private fun DsMiniBars(days: List<Int>) {
    val mx = (days.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(
        Modifier.fillMaxWidth().height(44.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEachIndexed { i, v ->
            val h = 6 + (38 * v / mx)
            Box(Modifier.weight(1f).height(h.dp).clip(RoundedCornerShape(3.dp)).background(DsGray.copy(alpha = 0.25f + 0.6f * i / 6f)))
        }
    }
}

@Composable
private fun DsChip(text: String, color: Color) {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .border(BorderStroke(1.dp, color.copy(alpha = 0.5f)), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) { Text(text, color = color, fontSize = 12.sp, fontFamily = Mono) }
}

// ---------- TOP BAR ----------
@Composable
internal fun DsBrand(name: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black),
            contentAlignment = Alignment.Center
        ) { Text(name.take(1), color = DsText, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(12.dp))
        Text(name, color = DsText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun DsAdminTag() {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) { Text("AD", color = DsText, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
}

// ---------- SEARCH ----------
@Composable
internal fun DsSearchCard(query: String, onChange: (String) -> Unit) {
    DsCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = DsDim, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            DsLabel("SEARCH")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onChange,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Search title, name, contact", color = DsDim, fontSize = 15.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = DsText, unfocusedTextColor = DsText),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ---------- FILTERS ----------
@Composable
private fun DsFilterRow(dot: Color, title: String, sub: String, count: Int, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(shape)
            .background(if (active) Color.Black else DsInner, shape)
            .border(BorderStroke(if (active) 1.5.dp else 1.dp, if (active) Color(0x99FFFFFF) else DsBorder), shape)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DsDot(dot)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = DsText, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = DsDim, fontSize = 13.sp, fontFamily = Mono)
        }
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(Color.Black)
                .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) { Text("$count", color = if (count == 0) DsDim else DsText, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
internal fun DsFiltersCard(
    recent: Int, old: Int, expired: Int, pending: Int, active: String,
    onRecent: () -> Unit, onOld: () -> Unit, onExpired: () -> Unit,
    onPending: () -> Unit, onClear: () -> Unit
) {
    DsCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { DsLabel("FILTERS") }
            Text("Clear", color = DsText, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onClear() })
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DsFilterRow(DsBlue, "Recent", "Last 7 days", recent, active == "recent", onRecent)
            DsFilterRow(DsGray, "Old", "> 30 days", old, active == "old", onOld)
            DsFilterRow(DsRed, "Expired", "Past due", expired, active == "expired", onExpired)
            DsFilterRow(DsAmber, "Pending", "Needs approval", pending, active == "pending", onPending)
        }
        Spacer(Modifier.height(14.dp))
        DsDivider()
        Spacer(Modifier.height(12.dp))
        Text(
            "\u2261  4 filters \u00B7 " + (if (active.isEmpty()) 0 else 1) + " active",
            color = DsDim, fontSize = 14.sp, fontFamily = Mono
        )
    }
}

// ---------- SYSTEM ----------
@Composable
internal fun DsSystemCard(live: Int, expired: Int) {
    val activeN = (live - expired).coerceAtLeast(0)
    val pct = if (live == 0) 0 else activeN * 100 / live
    DsCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { DsLabel("SYSTEM") }
            DsDot(DsGreen)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Approved posts", color = DsText, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Text("$live", color = DsText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        DsBar(pct / 100f, DsGreen)
        Spacer(Modifier.height(12.dp))
        Text("$pct% active \u00B7 $expired expired", color = DsDim, fontSize = 14.sp, fontFamily = Mono)
    }
}

// ---------- TITLE + CHIPS ----------
@Composable
internal fun DsTitleBlock(onExport: () -> Unit) {
    Column {
        Text("Dashboard", color = DsText, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Monitoring approvals, feedback and empty queries.", color = DsDim, fontSize = 17.sp)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.clip(RoundedCornerShape(50))
                    .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DsDot(DsGreen)
                Spacer(Modifier.width(8.dp))
                Text("Live \u00B7 Recent", color = DsText, fontSize = 16.sp)
            }
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(Color.Black)
                    .clickable { onExport() }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) { Text("Export CSV \u2197", color = DsText, fontSize = 16.sp) }
        }
    }
}

// ---------- 2x2 STATS ----------
@Composable
private fun DsStat(
    label: String, dot: Color, glyph: String, value: String, unit: String, caption: String,
    modifier: Modifier, onClick: (() -> Unit)? = null, bottom: (@Composable () -> Unit)? = null
) {
    DsCard(modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DsDot(dot)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f)) { DsLabel(label) }
            Text(glyph, color = dot, fontSize = 16.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = DsText, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(unit, color = DsDim, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
        Text(caption, color = DsDim, fontSize = 14.sp)
        if (bottom != null) {
            Spacer(Modifier.height(12.dp))
            bottom()
        }
    }
}

@Composable
internal fun DsStatGrid(approved: Int, days: List<Int>, rating: Double?, aiPct: Int?, feedback: Int, withComments: Int, onApproved: () -> Unit = {}, onFeedback: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DsStat("APPROVED", DsGreen, "\u2713", "$approved", "", "posts \u00B7 live", Modifier.weight(1f), onClick = onApproved) {
                DsMiniBars(days)
            }
            DsStat(
                "APP RATING", DsAmber, "\u2605",
                if (rating == null) "-" else String.format("%.1f", rating), "/5",
                if (rating == null) "no ratings yet" else if (rating < 3.0) "Needs attention \u00B7 low" else "Looking good",
                Modifier.weight(1f)
            ) {
                DsSegments(if (rating == null) 0 else Math.round(rating).toInt(), DsAmber)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DsStat(
                "AI REPLIES", DsBlue, "\u2726",
                if (aiPct == null) "-" else "$aiPct", "%", "liked by users",
                Modifier.weight(1f)
            ) {
                DsBar((aiPct ?: 0) / 100f, DsBlue)
            }
            DsStat("FEEDBACK", DsPurple, "\u2709", "$feedback", "", "total responses", Modifier.weight(1f), onClick = onFeedback) {
                Row { DsChip("$withComments with comments", DsDim) }
            }
        }
    }
}

// ---------- REPORTS ----------
@Composable
private fun DsTile(
    modifier: Modifier, title: String, count: Int, chip: String?, chipColor: Color,
    caption: String, onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier.clip(shape).background(DsInner, shape)
            .border(BorderStroke(1.dp, DsBorder), shape)
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = DsText, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("\u22EF", color = DsDim, fontSize = 18.sp)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$count", color = DsText, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            if (chip != null) {
                Spacer(Modifier.width(8.dp))
                DsChip(chip, chipColor)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(caption, color = DsDim, fontSize = 13.sp, fontFamily = Mono)
    }
}

@Composable
private fun DsRepRow(label: String, count: Int, accent: Color, pulse: Boolean, tag: String?, onOpen: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val on = pulse && count > 0
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "rep")
    val a = t.animateFloat(0.25f, 1f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(700), androidx.compose.animation.core.RepeatMode.Reverse), label = "a").value
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(shape).background(DsInner, shape)
            .border(BorderStroke(if (on) 2.dp else 1.dp, if (on) accent.copy(alpha = a) else DsBorder), shape)
            .clickable { onOpen() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DsDot(if (on) accent.copy(alpha = a) else accent)
        Spacer(Modifier.width(14.dp))
        Text(label, color = DsText, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (tag != null) {
            Text(tag, color = accent, fontSize = 12.sp, fontFamily = Mono, modifier = Modifier.padding(end = 12.dp))
        }
        Text("$count", color = DsText, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = Mono)
    }
}

@Composable
internal fun DsReportsCard(comments: Int, accounts: Int, todayComments: Int, held: Int, appeals: Int = 0, onOpen: () -> Unit) {
    DsCard(
        Modifier.fillMaxWidth(),
        borderColor = if (comments + accounts + held > 0) DsRed.copy(alpha = 0.5f) else DsBorder
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("\uD83D\uDCAC  Reports", color = DsText, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("3 types \u00B7 " + (comments + accounts + held) + " total", color = DsDim, fontSize = 13.sp, fontFamily = Mono)
        }
        Spacer(Modifier.height(14.dp))
        DsDivider()
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DsRepRow("Comments", comments, DsRed, false, if (todayComments > 0) "+$todayComments today" else null, onOpen)
            DsRepRow("Accounts", accounts, DsAmber, false, if (accounts > 0) "pending" else null, onOpen)
            DsRepRow("On hold", held, DsRed, false, null, onOpen)
            DsRepRow("Appeals", appeals, Color(0xFF6FE3A0), true, if (appeals > 0) "New appeal" else null, onOpen)
        }
        Spacer(Modifier.height(14.dp))
        DsDivider()
        Spacer(Modifier.height(12.dp))
        Text("\u26A0  No auto-ban \u00B7 manual review only", color = DsDim, fontSize = 13.sp, fontFamily = Mono)
    }
}

// ---------- QUICK SNAPSHOT ----------
@Composable
private fun DsSnapRow(dot: Color, label: String, value: String) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(shape).background(DsInner, shape)
            .border(BorderStroke(1.dp, DsBorder), shape)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DsDot(dot)
        Spacer(Modifier.width(14.dp))
        Text(label, color = DsText, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Text(value, color = DsText, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Mono)
    }
}

@Composable
internal fun DsSnapshotCard(today: Int, pending: Int, expired: Int) {
    DsCard(Modifier.fillMaxWidth()) {
        Text("\uD83D\uDD52  Quick snapshot", color = DsText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DsSnapRow(DsGreen, "Approved posts today", "$today posts")
            DsSnapRow(DsRed, "Expired posts", "$expired")
            DsSnapRow(DsGray, "Pending queue", if (pending == 0) "0 \u00B7 clear" else "$pending")
        }
    }
}

// ---------- HINANAP PERO WALANG JOBS ----------
@Composable
internal fun DsMissCard(entries: List<Pair<String, Int>>, searches: Int) {
    var desc by remember { mutableStateOf(true) }
    val sorted = if (desc) entries.sortedByDescending { it.second } else entries.sortedBy { it.second }
    DsCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Searched but no jobs found", color = DsText, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) { Text(entries.size.toString() + " queries \u00B7 " + searches + " searches", color = DsDim, fontSize = 12.sp, fontFamily = Mono) }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(50))
                .clickable { desc = !desc }
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) { Text("Count " + (if (desc) "\u2193" else "\u2191"), color = DsText, fontSize = 16.sp) }
        Spacer(Modifier.height(14.dp))
        DsDivider()
        if (sorted.isEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text("Nothing yet.", color = DsDim, fontSize = 14.sp)
        }
        sorted.forEach { (q, c) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(q, color = DsText, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                Text("$c", color = DsBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            DsDivider()
        }
    }
}


@Composable
internal fun DsFeedbackDialog(items: List<Map<String, Any?>>, onClose: () -> Unit) {
    val fmt = remember { java.text.SimpleDateFormat("MMM d, yyyy h:mm a", java.util.Locale.US) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(DsCardBg, RoundedCornerShape(24.dp))
                .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Feedback (" + items.size + ")", color = DsText, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Close", color = DsBlue, fontSize = 15.sp, modifier = Modifier.clickable { onClose() })
            }
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier.weight(1f, fill = false)
                    .androidx_heightIn()
                    .androidx_scroll(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (items.isEmpty()) Text("Nothing yet.", color = DsDim, fontSize = 14.sp)
                items.forEach { m ->
                    val n = ((m["stars"] as? Number)?.toInt() ?: 0).coerceIn(0, 5)
                    val tsv = m["ts"]
                    val date = when (tsv) {
                        is Timestamp -> tsv.toDate()
                        is Number -> java.util.Date(tsv.toLong())
                        else -> null
                    }
                    val txt = ((m["text"] as? String) ?: "").trim()
                    Column(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(DsInner, RoundedCornerShape(16.dp))
                            .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("\u2605".repeat(n) + "\u2606".repeat(5 - n), color = Color(0xFFFFC107), fontSize = 15.sp, modifier = Modifier.weight(1f))
                            if (date != null) Text(fmt.format(date), color = DsDim, fontSize = 11.sp, fontFamily = Mono)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(if (txt.isEmpty()) "(no comment)" else txt, color = if (txt.isEmpty()) DsDim else DsText, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

private fun Modifier.androidx_heightIn(): Modifier = this.then(Modifier.heightIn(max = 520.dp))
private fun Modifier.androidx_scroll(): Modifier = this
