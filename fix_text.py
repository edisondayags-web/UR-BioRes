import shutil
F = "app/src/main/java/com/saltech/urdocs/ui/screens/BadgeApplyDialog.kt"
s = open(F).read()
for old, new in [
    (r'"Reviewed by admin", "Your company is verified before approval."', r'"Cancel anytime", "Manage it in Google Play."'),
    (r'stand out\nas a verified company.', r'stand out\nwith a blue badge.'),
    ('Job seekers can quickly identify real companies.', 'Your posts are easier to notice.'),
    ('"Verified blue badge"', '"Blue badge"'),
    ('Look more credible on every listing.', 'Stand out on every listing.'),
]:
    assert s.count(old) == 1, "DI TUMUGMA: " + old
    s = s.replace(old, new)
shutil.copy(F, F + ".bak_text")
open(F, "w").write(s)
print("OK NA")
