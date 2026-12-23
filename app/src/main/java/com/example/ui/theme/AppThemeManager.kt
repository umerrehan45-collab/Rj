package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb

// CODE NO. 2 - THEME SYSTEM
// Purana code / data delete nahi hoga, sirf theme add hoga

data class AppThemeData(
    val name: String,
    val primary: Color,
    val background: Color,
    val card: Color = Color.White
) {
    companion object {
        val Blue = AppThemeData("Blue", Color(0xFF0D47A1), Color(0xFFE3F2FD), Color.White)
        val Green = AppThemeData("Green", Color(0xFF00695C), Color(0xFFE0F2F1), Color.White)
        val BlackGold = AppThemeData("Black Gold", Color(0xFF000000), Color(0xFFFFF8E1), Color.White)
        val Maroon = AppThemeData("Maroon", Color(0xFF880E4F), Color(0xFFFCE4EC), Color.White)
        val Purple = AppThemeData("Purple", Color(0xFF4A148C), Color(0xFFF3E5F5), Color.White)

        val themes = listOf(Blue, Green, BlackGold, Maroon, Purple)
    }
}

class ThemeManager private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE)

    var current by mutableStateOf<AppThemeData?>(null)
        private set

    init {
        load()
    }

    // Apni marzi ka color
    fun setCustomColor(color: Color) {
        val tintedBg = color.copy(alpha = 0.08f).compositeOver(Color.White)
        current = AppThemeData("Custom", color, tintedBg, Color.White)
        save()
    }

    fun setTheme(theme: AppThemeData) {
        current = theme
        save()
    }

    fun resetToDefault() {
        current = null
        prefs.edit().remove(PREF_KEY_THEME_COLOR).remove(PREF_KEY_THEME_NAME).apply()
    }

    private fun save() {
        val curr = current ?: return
        val argb = curr.primary.toArgb()
        prefs.edit()
            .putInt(PREF_KEY_THEME_COLOR, argb)
            .putString(PREF_KEY_THEME_NAME, curr.name)
            .apply()
    }

    fun load() {
        if (prefs.contains(PREF_KEY_THEME_COLOR)) {
            val colorInt = prefs.getInt(PREF_KEY_THEME_COLOR, 0)
            val name = prefs.getString(PREF_KEY_THEME_NAME, "Saved") ?: "Saved"
            val color = Color(colorInt)
            val matched = AppThemeData.themes.firstOrNull { it.primary.toArgb() == colorInt }
            val tintedBg = color.copy(alpha = 0.08f).compositeOver(Color.White)
            current = matched ?: AppThemeData(name, color, tintedBg, Color.White)
        }
    }

    companion object {
        private const val PREF_KEY_THEME_COLOR = "theme_color"
        private const val PREF_KEY_THEME_NAME = "theme_name"

        @Volatile
        private var instance: ThemeManager? = null

        fun getInstance(context: Context): ThemeManager =
            instance ?: synchronized(this) {
                instance ?: ThemeManager(context).also { instance = it }
            }
    }
}
