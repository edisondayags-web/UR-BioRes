import shutil
F = "app/src/main/java/com/saltech/urdocs/ui/screens/BadgeApplyDialog.kt"
s = open(F).read()
mark = 'Surface(Modifier.fillMaxSize(), color = BaBg) {\n'
assert s.count(mark) == 1 and 'BadgeLockedView' not in s, "DI TUMUGMA"
s = s.replace(mark, mark + '            if (!loading && locked) BadgeLockedView(company, link, contact, status == "approved", onDismiss) else\n')
shutil.copy(F, F + ".bak_locked")
open(F, "w").write(s)
print("OK NA")
