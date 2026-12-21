import shutil
d = "app/src/main/java/com/saltech/urdocs/ui/screens/"
J = d + "JobSocial.kt"
P = d + "ProfileHomeScreen.kt"
j = open(J).read()
p = open(P).read()

def rep(s, old, new):
    assert s.count(old) == 1, "DI TUMUGMA: " + old
    return s.replace(old, new)

j = rep(j, 'fun restoreProfile(ctx: android.content.Context) {', 'fun restoreProfile(ctx: android.content.Context, onDone: () -> Unit = {}) {')
j = rep(j, 'if (prefs.getBoolean("restored_$me", false)) return\n', 'if (prefs.getBoolean("restored_$me", false)) { onDone(); return }\n')
j = rep(j, '                syncMyProfile(prefs)\n            }\n        }\n    }\n', '                syncMyProfile(prefs)\n                onDone()\n            }.addOnFailureListener { onDone() }\n        }.addOnFailureListener { onDone() }\n    }\n')

new = '''    var restoring by remember { mutableStateOf(false) }
    LaunchedEffect(uid, loggedIn) {
        if (uid != null && loggedIn) {
            restoring = true
            JobSocial.restoreProfile(ctx) {
                photoVersion += 1
                coverVersion += 1
                restoring = false
            }
        }
    }
    if (restoring) androidx.compose.ui.window.Popup(alignment = Alignment.TopCenter) {
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.padding(top = 24.dp).size(28.dp),
            color = Color.White,
            strokeWidth = 3.dp
        )
    }

    var myBadge by remember { mutableStateOf(false) }
'''
p = rep(p, '    var myBadge by remember { mutableStateOf(false) }\n', new)

shutil.copy(J, J + ".bak_pics")
shutil.copy(P, P + ".bak_pics")
open(J, "w").write(j)
open(P, "w").write(p)
print("OK NA")
