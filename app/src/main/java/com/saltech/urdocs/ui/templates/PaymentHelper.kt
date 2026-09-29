package com.saltech.urdocs.ui.templates

import android.content.Context

fun isTemplateUnlocked(context: Context, templateName: String): Boolean {
    val prefs = context.getSharedPreferences("purchases", Context.MODE_PRIVATE)
    return prefs.getBoolean("unlocked_" + templateName, false)
}

fun markTemplateUnlocked(context: Context, templateName: String) {
    val prefs = context.getSharedPreferences("purchases", Context.MODE_PRIVATE)
    prefs.edit().putBoolean("unlocked_" + templateName, true).apply()
}
