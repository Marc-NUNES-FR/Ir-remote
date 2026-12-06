package com.marcnunes.irremote.data

import android.content.Context

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    fun enabledTypes(): Set<String>? = prefs.getStringSet(KEY, null)

    fun setEnabledTypes(types: Set<String>?) {
        val editor = prefs.edit()
        if (types == null) editor.remove(KEY) else editor.putStringSet(KEY, types)
        editor.apply()
    }

    companion object {
        private const val KEY = "enabled_types"
    }
}
