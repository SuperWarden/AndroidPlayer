package com.rcode.player.lesson11

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

object PlayerPrefs {
    private val FILE = "player_prefs"
    private val KEY_TRACK = "last_key_id"
    private val KEY_DARK = "dark_theme"
    private val KEY_THEME = "theme_mode"

    private fun prefs(context: Context)
        = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun lastTrackId(context: Context): Int =
        prefs(context).getInt(KEY_TRACK, -1)

    fun saveLastTrackId(context: Context, trackId: Int) =
        prefs(context).edit {
            putInt(KEY_TRACK, trackId)
        }

    fun getTheme(context: Context): Int {
        if (prefs(context).contains(KEY_THEME))
            return prefs(context).getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_YES)

        return if (prefs(context).getBoolean(KEY_DARK, true))
            AppCompatDelegate.MODE_NIGHT_YES
        else
            AppCompatDelegate.MODE_NIGHT_NO
    }

    fun setTheme(context: Context, theme: Int) {
        prefs(context).edit {
            putInt(KEY_THEME, theme)
        }
        AppCompatDelegate.setDefaultNightMode(theme )
    }

    fun applyTheme(context: Context) {
        AppCompatDelegate.setDefaultNightMode(getTheme(context))
    }
}