package com.hxposed.ovo.hook

import android.app.AndroidAppHelper
import android.content.Context

// 设置页和 Hook 共用 TIM 的偏好文件。保留旧头像键，未设置的功能一律关闭。
internal enum class ChatFeature(private val key: String) {
    AVATAR("chat_avatar_enabled"),
    STICKER_AS_IMAGE("sticker_as_image_enabled");

    @Suppress("DEPRECATION")
    fun isEnabled(context: Context? = AndroidAppHelper.currentApplication()): Boolean =
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.getBoolean(key, false) ?: false

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(key, enabled).apply()
    }

    private companion object {
        const val PREFS_NAME = "hxposed_hook_prefs"
    }
}
