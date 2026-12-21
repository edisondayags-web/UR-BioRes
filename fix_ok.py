import shutil
F = "app/src/main/java/com/saltech/urdocs/ui/screens/InboxScreen.kt"
s = open(F).read()
mark = 'if (bm.kind == "badge_approved") {'
assert s.count(mark) == 1, "DI TUMUGMA"
a = s.index(mark) + len(mark)
b = s.index('} else {', a)
assert 'request has been approved' in s[a:b], "DI TUMUGMA"
s = s[:a] + '\n                BadgeApprovedScreen(onClose = { badgeMsg = null }, onViewProfile = { badgeMsg = null; onProfile() })\n            ' + s[b:]
shutil.copy(F, F + ".bak_ok")
open(F, "w").write(s)
print("OK NA")
