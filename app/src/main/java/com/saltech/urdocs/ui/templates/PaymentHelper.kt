package com.saltech.urdocs.ui.templates

import android.content.Context

fun templateKeyOf(name: String): String {
    val k = name.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(60)
    return if (k.length >= 2) k else "template"
}

fun isTemplateUnlocked(context: Context, templateName: String): Boolean {
    return com.saltech.urdocs.ui.screens.ProStore.isUnlocked(context, templateKeyOf(templateName))
}

fun markTemplateUnlocked(context: Context, templateName: String) {
    val prefs = context.getSharedPreferences("purchases", Context.MODE_PRIVATE)
    prefs.edit().putBoolean("unlocked_" + templateName, true).apply()
}
