import shutil
J = "app/src/main/java/com/saltech/urdocs/ui/screens/JobSocial.kt"
j = open(J).read()

a = j.index('                fun image(key: String')
b = j.index('                text("nickname"')
fn = j[a:b]
calls = '                image("photo_path", "profile_photo.jpg", d.getString("photo"))\n                image("cover_path", "profile_cover.jpg", d.getString("cover"))\n'
mark = '            ref.collection("private").document("settings").get()'
assert j.count(calls) == 1 and j.count(mark) == 1, "DI TUMUGMA"

j = j[:a] + j[b:]
j = j.replace(calls, '')
early = '            if (uid() != me) return@addOnSuccessListener\n            val e = prefs.edit()\n' + fn + calls + '                e.apply()\n                onDone()\n'
j = j.replace(mark, early + mark)

shutil.copy(J, J + ".bak_pics2")
open(J, "w").write(j)
print("OK NA")
