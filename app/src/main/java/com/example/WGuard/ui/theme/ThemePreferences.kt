package com.example.WGuard.ui.theme

import android.content.Context

object ThemePreferences {

    private const val PREF_NAME = "wguard_preferences"
    private const val DARK_MODE_KEY = "dark_mode"

    fun isDarkMode(
        context: Context
    ): Boolean {

        return context
            .getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
            )
            .getBoolean(
                DARK_MODE_KEY,
                false
            )
    }

    fun setDarkMode(
        context: Context,
        enabled: Boolean
    ) {

        context
            .getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
            )
            .edit()
            .putBoolean(
                DARK_MODE_KEY,
                enabled
            )
            .apply()
    }
}