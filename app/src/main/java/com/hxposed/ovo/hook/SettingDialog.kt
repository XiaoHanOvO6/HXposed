package com.hxposed.ovo.hook

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentDialog
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import java.lang.ref.WeakReference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

object SettingDialog {
    private var current = WeakReference<ComponentDialog>(null)

    fun show(context: Context) {
        val activity = context.findActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            Toast.makeText(context, "请重新打开 TIM 设置页", Toast.LENGTH_SHORT).show()
            return
        }
        if (current.get()?.isShowing == true) return

        try {
            val dialog = SettingsWindow(activity)
            dialog.show()
            current = WeakReference(dialog)
        } catch (_: WindowManager.BadTokenException) {
            Toast.makeText(context, "请重新打开 TIM 设置页", Toast.LENGTH_SHORT).show()
        }
    }

    private fun Context.findActivity(): Activity? {
        var current: Context = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}

// ComponentDialog 在模块自己的视图树上提供 Compose 生命周期、状态保存和返回事件分发。
private class SettingsWindow(private val activity: Activity) :
    ComponentDialog(activity, android.R.style.Theme_Material_Light_NoActionBar),
    ViewModelStoreOwner {

    override val viewModelStore = ViewModelStore()

    // 在系统移除宿主窗口前关闭，避免旋转屏幕或重建 Activity 时泄漏窗口。
    private val hostLifecycle = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityDestroyed(host: Activity) {
            if (host === activity) dismiss()
        }

        override fun onActivityCreated(host: Activity, state: Bundle?) = Unit
        override fun onActivityStarted(host: Activity) = Unit
        override fun onActivityResumed(host: Activity) = Unit
        override fun onActivityPaused(host: Activity) = Unit
        override fun onActivityStopped(host: Activity) = Unit
        override fun onActivitySaveInstanceState(host: Activity, state: Bundle) = Unit
    }

    init {
        val window = requireNotNull(window)
        WindowCompat.enableEdgeToEdge(window)
        window.setWindowAnimations(android.R.style.Animation_Activity)
        val view = ComposeView(context).apply {
            setViewTreeViewModelStoreOwner(this@SettingsWindow)
            setContent {
                var theme by remember { mutableStateOf(DialogThemeStore.load(activity)) }
                var avatars by remember { mutableStateOf(ChatAvatarSwitch.isEnabled(activity)) }
                val dark = when (theme) {
                    DialogThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                    DialogThemeMode.LIGHT -> false
                    DialogThemeMode.DARK -> true
                }
                SideEffect {
                    WindowCompat.getInsetsController(window, this).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
                MiuixTheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
                    SettingsScreen(
                        avatars = avatars,
                        onAvatarsChange = {
                            ChatAvatarSwitch.setEnabled(activity, it)
                            avatars = it
                        },
                        theme = theme,
                        onThemeChange = {
                            DialogThemeStore.save(activity, it)
                            theme = it
                        },
                        onBack = { dismiss() }
                    )
                }
            }
        }
        setContentView(view)
        window.setLayout(MATCH_PARENT, MATCH_PARENT)
    }

    override fun show() {
        super.show()
        activity.application.registerActivityLifecycleCallbacks(hostLifecycle)
    }

    override fun onStop() {
        activity.application.unregisterActivityLifecycleCallbacks(hostLifecycle)
        super.onStop()
        viewModelStore.clear()
    }
}

internal enum class DialogThemeMode(val label: String) {
    FOLLOW_SYSTEM("跟随系统"),
    LIGHT("浅色"),
    DARK("深色")
}

private object DialogThemeStore {

    private const val PREFS_NAME = "hxposed_dialog_prefs"
    private const val KEY_THEME = "dialog_theme_mode"

    fun load(context: Context): DialogThemeMode {
        val name = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME, null)
        return DialogThemeMode.entries.firstOrNull { it.name == name } ?: DialogThemeMode.FOLLOW_SYSTEM
    }

    fun save(context: Context, mode: DialogThemeMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, mode.name)
            .apply()
    }
}
