package com.maquan.devswitch.core

import android.content.Context

object AccessibilityBackupStore {
    private const val PREFS_NAME = "devswitch_prefs"
    private const val KEY_SAVED_SERVICES = "saved_accessibility_services"
    private const val KEY_RESTORE_ON_ENABLE = "restore_accessibility_on_enable"

    const val KNOWN_ZFOLD8_GAMEPAD_PKG = "com.zfold8.controller"
    const val KNOWN_ZFOLD8_GAMEPAD_SERVICE =
        "com.zfold8.controller/com.zfold8.controller.service.FoldAccessibilityService"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveServicesIfNotEmpty(context: Context, rawServices: String) {
        val cleaned = normalizeServiceList(rawServices).joinToString(":")
        if (cleaned.isNotBlank()) {
            prefs(context).edit().putString(KEY_SAVED_SERVICES, cleaned).apply()
        }
    }

    fun getSavedServicesRaw(context: Context): String {
        return prefs(context).getString(KEY_SAVED_SERVICES, "")?.trim().orEmpty()
    }

    fun getSavedServicesList(context: Context): List<String> {
        return normalizeServiceList(getSavedServicesRaw(context))
    }

    fun isRestoreOnEnable(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_RESTORE_ON_ENABLE, true)
    }

    fun setRestoreOnEnable(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_RESTORE_ON_ENABLE, enabled).apply()
    }

    fun normalizeServiceList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(':')
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
            .distinct()
    }
}
