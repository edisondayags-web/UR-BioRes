import shutil
F = "app/src/main/java/com/saltech/urdocs/ui/screens/InboxFloatMenu.kt"
s = open(F).read()

def rep(old, new):
    global s
    assert s.count(old) == 1, "DI TUMUGMA: " + old
    s = s.replace(old, new)

def block(start, end, new):
    global s
    assert s.count(start) == 1 and s.count(end) == 1, "DI TUMUGMA: " + start
    a, b = s.index(start), s.index(end)
    s = s[:a] + new + s[b:]

block('private fun IfmItem(', '@Composable\nprivate fun IfmDialog(', '''private fun IfmItem(icon: ImageVector, label: String, tint: Color = Color.White, onClick: () -> Unit) {
    val idx = remember { ifmCtr++ }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(minOf(idx, 18) * 45L); shown = true }
    val ifmA by animateFloatAsState(if (shown) 1f else 0f, tween(240), label = "ifm")
    Row(
        Modifier.fillMaxWidth().graphicsLayer { alpha = ifmA; translationX = (1f - ifmA) * 60f }.clickable { onClick() }.padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF06153A)).border(1.dp, Color(0xFF12285C), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, color = tint, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, null, tint = Color(0xFF5A6E99), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun IfmEarn(onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).clip(shape)
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF0B2270), Color(0xFF25206E), Color(0xFF5A2360))))
            .border(1.dp, androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF1D4FC4), Color(0xFFB0609A))), shape)
            .clickable { onClick() }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x33FFFFFF)), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.CardGiftcard, null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Earn ₱500 challenge", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("Complete tasks & claim reward", color = Color(0xFF9DB6E8), fontSize = 11.sp)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

''')

block('private fun IfmDrawerHeader(', '@Composable\nprivate fun IfmSection(', '''private fun IfmDrawerHeader(onClose: () -> Unit) {
    val meUid = JobSocial.uid() ?: ""
    val info by rememberProfile(meUid)
    val nm = JobSocial.myName()
    val saved = LocalContext.current.getSharedPreferences("ur_profile", android.content.Context.MODE_PRIVATE).getString("username", "") ?: ""
    val user = saved.ifBlank { info?.username ?: "" }.removePrefix("@")
    Row(
        Modifier.fillMaxWidth()
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color.Transparent, Color(0x330D47C9), Color(0x445A1E78))))
            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(50.dp).clip(CircleShape).background(Color(0xFF0A1D4A))
                .border(2.dp, androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF3D8BFF), Color(0xFFA45CFF))), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val ph = info?.photo
            if (ph != null) androidx.compose.foundation.Image(bitmap = ph, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text(nm.take(1).uppercase(), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(nm, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(if (user.isBlank()) "Member" else "@" + user + "  •  Member", color = Color(0xFF7FA6E8), fontSize = 12.sp, maxLines = 1)
        }
        Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF0A1A44)).border(1.dp, Color(0xFF1D3566), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Close, "Close", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF12224D)))
}

''')

block('private fun IfmSection(', '@Composable\nprivate fun IfmEmpty(', '''private fun IfmSection(t: String) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(t.uppercase(), color = Color(0xFF5B7FC7), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Color(0xFF12285C)))
    }
}

''')

rep('.width(280.dp)', '.width(300.dp)')
rep('.clip(shape).background(Color(0xFF0A1535))', '.clip(shape).background(Color(0xFF020A20))')
rep('IfmItem(Icons.Outlined.CardGiftcard, "Earn ₱500 challenge") {', 'IfmEarn {')
rep('Icons.Outlined.Timeline, "Main activity"', 'Icons.Outlined.ShowChart, "Main activity"')
rep('Icons.Outlined.Policy, "Community guidelines"', 'Icons.Outlined.VerifiedUser, "Community guidelines"')
rep('        Spacer(Modifier.height(16.dp))\n    }\n    val close', '        Text("SAL-TECH v1.0", color = Color(0xFF3F5A8F), fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))\n    }\n    val close')
rep('import androidx.compose.material.icons.Icons\n', 'import androidx.compose.material.icons.Icons\nimport androidx.compose.material.icons.filled.*\nimport androidx.compose.material.icons.outlined.*\n')

shutil.copy(F, F + ".bak_menu")
open(F, "w").write(s)
print("OK NA")
