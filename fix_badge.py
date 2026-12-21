import shutil
F = "app/src/main/java/com/saltech/urdocs/ui/screens/BadgeApplyDialog.kt"
s = open(F).read()
a = s.index('    if (showPlans) {')
b = s.index('    if (showNotice && uid != null) {')

screen = r'''    if (showPlans) {
        Dialog(onDismissRequest = { showPlans = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(Modifier.fillMaxSize().background(Color.Black)) {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showPlans = false }) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
                    Spacer(Modifier.width(8.dp))
                    Text("Buy blue badge", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.size(140.dp).background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFF0D47C9), Color.Transparent))), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(80.dp).background(Color(0xFF08235C), androidx.compose.foundation.shape.CircleShape).border(1.dp, Color(0xFF1D4AA8), androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Verified, null, tint = Color.White, modifier = Modifier.size(42.dp))
                        }
                    }
                    Text("Get the blue badge", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Build trust with job seekers and stand out\nas a verified company.", color = BaMuted, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    BpCard {
                        BpRow(Icons.Filled.Verified, "Verified blue badge", "Shown next to your name and company posts.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.Work, "More trust for job posts", "Job seekers can quickly identify real companies.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.Groups, "Professional company profile", "Look more credible on every listing.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.VerifiedUser, "Reviewed by admin", "Your company is verified before approval.")
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Choose your plan", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xFF0A1C45), RoundedCornerShape(14.dp)).border(2.dp, BaBlue, RoundedCornerShape(14.dp)).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Monthly", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("\$4 per month", color = BaMuted, fontSize = 13.sp)
                        }
                        Box(Modifier.size(28.dp).background(BaBlue, androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Billed through Google Play. Renews automatically unless cancelled.", color = BaMuted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(14.dp))
                    BpCard {
                        BpRow(Icons.Filled.Autorenew, "Auto-renew", "Renews automatically. Cancel anytime in Google Play.")
                        HorizontalDivider(color = Color(0xFF12244A))
                        BpRow(Icons.Filled.PlayArrow, "Secure payment via Google Play", "Payments are handled securely by Google Play.", Color(0xFF34D399))
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, null, tint = Color(0xFF3D8BFF), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("You can cancel anytime in your\nGoogle Play subscriptions.", color = Color(0xFF7FA6E8), fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                    Spacer(Modifier.height(14.dp))
                }
                HorizontalDivider(color = Color(0xFF12244A))
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(
                        onClick = { Toast.makeText(ctx, "Coming soon", Toast.LENGTH_SHORT).show() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BaBlue, contentColor = Color.White)
                    ) { Text("Subscribe  •  \$4 / month", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, null, tint = BaMuted, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Secure checkout with Google Play", color = BaMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }

'''
helpers = r'''
@Composable
private fun BpCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color(0xFF050D22), RoundedCornerShape(14.dp)).border(1.dp, Color(0xFF12244A), RoundedCornerShape(14.dp)), content = content)
}

@Composable
private fun BpRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, tint: Color = Color(0xFF3D8BFF)) {
    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Color(0xFF0A1C45), androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = BaMuted, fontSize = 12.sp)
        }
    }
}
'''
s = s[:a] + screen + s[b:] + helpers
imp = 'import androidx.compose.material.icons.Icons\n'
assert s.count(imp) == 1, "DI TUMUGMA"
s = s.replace(imp, imp + 'import androidx.compose.material.icons.filled.*\n')
shutil.copy(F, F + ".bak_badge")
open(F, "w").write(s)
print("OK NA")
