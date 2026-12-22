package com.siuuunotifier.app

import android.content.Context

object PreferencesStore {
    private const val PREF_NAME = "siuuu_prefs"
    private const val KEY_KIT = "selected_kit"
    private const val KEY_SOUND_URI = "custom_sound_uri"
    private const val KEY_SOUND_ENABLED = "sound_enabled"
    private const val KEY_ENABLED = "overlay_enabled"

    fun getKit(context: Context): String =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_KIT, "portugal") ?: "portugal"

    fun setKit(context: Context, kit: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_KIT, kit).apply()
    }

    fun getCustomSoundUri(context: Context): String? =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SOUND_URI, null)

    fun setCustomSoundUri(context: Context, uri: String?) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_SOUND_URI, uri).apply()
    }

    fun isSoundEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun isOverlayEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setOverlayEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
    }
}
