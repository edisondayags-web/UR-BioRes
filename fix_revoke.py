import shutil
F = "app/src/main/java/com/saltech/urdocs/ui/screens/InboxScreen.kt"
s = open(F).read()
assert s.count('BadgeApprovedScreen(') == 1 and 'BadgeRevokedScreen(' not in s, "DI TUMUGMA"
a = s.index('} else {', s.index('BadgeApprovedScreen('))
s = s[:a] + '} else if (bm.kind == "badge_revoked") {\n                BadgeRevokedScreen(reason = bm.line1, onClose = { badgeMsg = null })\n            ' + s[a:]
shutil.copy(F, F + ".bak_revoke")
open(F, "w").write(s)
print("OK NA")
