package com.hxposed.ovo.hook

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hxposed.ovo.ui.SettingsPage
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.extra.SuperSwitch

@Composable
internal fun SettingsScreen(
    avatars: Boolean,
    onAvatarsChange: (Boolean) -> Unit,
    theme: DialogThemeMode,
    onThemeChange: (DialogThemeMode) -> Unit,
    onBack: () -> Unit
) {
    SettingsPage(
        title = "HXposed",
        sectionTitle = "界面设置",
        themeTitle = "主题",
        themeLabels = DialogThemeMode.entries.map { it.label },
        selectedTheme = theme.ordinal,
        onThemeChange = { onThemeChange(DialogThemeMode.entries[it]) },
        onBack = onBack
    ) {
        SmallTitle("聊天功能")
        Card(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
            SuperSwitch(
                title = "消息头像",
                summary = "让聊天里每条消息都显示头像",
                checked = avatars,
                onCheckedChange = onAvatarsChange
            )
        }
    }
}
