package com.saltech.urdocs.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DsCardBg = Color(0xFF121A33)
private val DsBorder = Color(0xFF26324F)
private val DsText = Color.White
private val DsDim = Color(0xFF9AA4B2)
private val DsBlue = Color(0xFF4C8DFF)
private val DsGreen = Color(0xFF22C55E)
private val DsAmber = Color(0xFFF59E0B)
private val DsRed = Color(0xFFEF4444)
private val DsPurple = Color(0xFF8B5CF6)
private val DsGray = Color(0xFF8A94A6)

@Composable
private fun DsCard(
    modifier: Modifier = Modifier,
    borderColor: Color = DsBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    var m = modifier.clip(shape).background(DsCardBg, shape).border(BorderStroke(1.dp, borderColor), shape)
    if (onClick != null) m = m.clickable { onClick() }
    Column(m.padding(16.dp), content = content)
}

@Composable
private fun DsLabel(text: String) {
    Text(text, color = DsDim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
}

@Composable
private fun DsDot(c: Color) {
    Box(Modifier.size(8.dp).clip(CircleShape).background(c))
}

@Composable
private fun DsBar(fraction: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(DsBorder)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(6.dp).background(color))
    }
}

// ---------- SEARCH ----------
@Composable
internal fun DsSearchCard(query: String, onChange: (String) -> Unit) {
    DsCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = DsDim, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            DsLabel("SEARCH")
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onChange,
            singleLine = true,
            placeholder = { Text("Search title, name, contact", color = DsDim, fontSize = 13.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = DsText, unfocusedTextColor = DsText),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ---------- FILTERS ----------
@Composable
private fun DsFilterRow(dot: Color, title: String, sub: String, count: Int, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0E1530), shape)
            .border(BorderStroke(1.dp, if (active) DsBlue else DsBorder), shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DsDot(dot)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = DsText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = DsDim, fontSize = 12.sp)
        }
        Text("$count", color = DsText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun DsFiltersCard(
    recent: Int, old: Int, expired: Int, pending: Int, pendingOpen: Boolean,
    onRecent: () -> Unit, onOld: () -> Unit, onExpired: () -> Unit,
    onPending: () -> Unit, onClear: () -> Unit
) {
    DsCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { DsLabel("FILTERS") }
            Text("Clear", color = DsText, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onClear() })
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DsFilterRow(DsBlue, "Recent", "Last 7 days", recent, false, onRecent)
            DsFilterRow(DsGray, "Old", "Over 30 days", old, false, onOld)
            DsFilterRow(DsRed, "Expired", "Past due", expired, false, onExpired)
            DsFilterRow(DsAmber, "Pending", "Needs approval", pending, pendingOpen, onPending)
        }
    }
}

// ---------- SYSTEM ----------
@Composable
internal fun DsSystemCard(live: Int, expired: Int) {
    DsCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { DsLabel("SYSTEM") }
            DsDot(DsGreen)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Approved posts", color = DsText, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text("$live", color = DsText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        val active = (live - expired).coerceAtLeast(0)
        DsBar(if (live == 0) 0f else active.toFloat() / live, DsGreen)
        Spacer(Modifier.height(10.dp))
        Text("$active live \u00B7 $expired expired", color = DsDim, fontSize = 12.sp)
    }
}

// ---------- 2x2 STATS ----------
@Composable
private fun DsStat(
    label: String, dot: Color, value: String, unit: String, caption: String,
    bar: Float?, modifier: Modifier
) {
    DsCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DsDot(dot)
            Spacer(Modifier.width(8.dp))
            DsLabel(label)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = DsText, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(unit, color = DsDim, fontSize = 13.sp, modifier = Modifier.padding(bottom = 5.dp))
            }
        }
        Text(caption, color = DsDim, fontSize = 12.sp)
        if (bar != null) {
            Spacer(Modifier.height(10.dp))
            DsBar(bar, dot)
        }
    }
}

@Composable
internal fun DsStatGrid(approved: Int, rating: Double?, aiPct: Int?, feedback: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DsStat("APPROVED", DsGreen, "$approved", "", "posts live", null, Modifier.weight(1f))
            DsStat(
                "APP RATING", DsAmber,
                if (rating == null) "-" else String.format("%.1f", rating), "/5",
                if (rating == null) "no ratings yet" else if (rating < 3.0) "needs attention" else "good",
                if (rating == null) 0f else (rating / 5.0).toFloat(), Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DsStat(
                "AI REPLIES", DsBlue,
                if (aiPct == null) "-" else "$aiPct", "%", "liked by users",
                if (aiPct == null) 0f else aiPct / 100f, Modifier.weight(1f)
            )
            DsStat("FEEDBACK", DsPurple, "$feedback", "", "total responses", null, Modifier.weight(1f))
        }
    }
}

// ---------- REPORTS ----------
@Composable
internal fun DsReportsCard(total: Int, onOpen: () -> Unit) {
    DsCard(
        Modifier.fillMaxWidth(),
        borderColor = if (total > 0) DsRed.copy(alpha = 0.6f) else DsBorder,
        onClick = onOpen
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Reports", color = DsText, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("$total total", color = DsDim, fontSize = 12.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text("Comments & accounts \u00B7 tap to review", color = DsDim, fontSize = 13.sp)
    }
}

// ---------- QUICK SNAPSHOT ----------
@Composable
private fun DsSnapRow(dot: Color, label: String, value: String) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0E1530), shape)
            .border(BorderStroke(1.dp, DsBorder), shape)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DsDot(dot)
        Spacer(Modifier.width(12.dp))
        Text(label, color = DsText, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, color = DsText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun DsSnapshotCard(today: Int, pending: Int, live: Int) {
    DsCard(Modifier.fillMaxWidth()) {
        Text("Quick snapshot", color = DsText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DsSnapRow(DsGreen, "Approved (last 24h)", "$today posts")
            DsSnapRow(DsBlue, "Live posts", "$live")
            DsSnapRow(DsGray, "Pending queue", if (pending == 0) "0 \u00B7 clear" else "$pending")
        }
    }
}

// ---------- HINANAP PERO WALANG JOBS (header lang; yung rows existing pa rin) ----------
@Composable
internal fun DsMissHeader(queries: Int, searches: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Hinanap pero walang jobs", color = DsText, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .border(BorderStroke(1.dp, DsBorder), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("$queries queries \u00B7 $searches searches", color = DsDim, fontSize = 11.sp)
        }
    }
}
