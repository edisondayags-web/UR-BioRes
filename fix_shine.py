import shutil
F = "app/src/main/java/com/saltech/urdocs/ui/screens/BadgeApplyDialog.kt"
s = open(F).read()
a = s.index('                    Box(Modifier.size(140.dp)')
b = s.index('                    Text("Get the blue badge"')
new = '''                    val ring = androidx.compose.foundation.shape.CircleShape
                    Box(Modifier.size(200.dp).background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFF0D47C9), Color(0x660D47C9), Color.Transparent))), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(112.dp).background(Color(0x33103C99), ring).border(1.dp, Color(0x661D5BD0), ring), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(94.dp).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF0E3A91), Color(0xFF061B4A))), ring).border(2.dp, Color(0xFF2460D0), ring), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Verified, null, tint = Color.White, modifier = Modifier.size(48.dp))
                            }
                        }
                    }
'''
s = s[:a] + new + s[b:]
shutil.copy(F, F + ".bak_shine")
open(F, "w").write(s)
print("OK NA")
