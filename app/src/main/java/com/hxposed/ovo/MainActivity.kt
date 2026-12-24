package com.hxposed.ovo

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import com.hxposed.ovo.ui.SettingsPage
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

private const val PREFS_NAME = "hxposed_settings"
private const val KEY_THEME_MODE = "theme_mode"

private enum class ThemeMode(val labelRes: Int) {
    FOLLOW_SYSTEM(R.string.theme_follow_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var theme by remember { mutableStateOf(loadThemeMode(this)) }
            val dark = when (theme) {
                ThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            MiuixTheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
                SettingsPage(
                    title = stringResource(R.string.app_name),
                    sectionTitle = stringResource(R.string.section_general),
                    themeTitle = stringResource(R.string.setting_theme),
                    themeLabels = ThemeMode.entries.map { stringResource(it.labelRes) },
                    selectedTheme = theme.ordinal,
                    onThemeChange = { index ->
                        theme = ThemeMode.entries[index]
                        saveThemeMode(this, theme)
                    }
                )
            }
        }
    }
}

private fun loadThemeMode(context: Context): ThemeMode {
    val name = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_THEME_MODE, null)
    return ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.FOLLOW_SYSTEM
}

private fun saveThemeMode(context: Context, mode: ThemeMode) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_THEME_MODE, mode.name)
        .apply()
}
