package com.hxposed.ovo.hook

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hxposed.ovo.ui.SettingsPage
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.extra.SuperSwitch

@Composable
internal fun SettingsScreen(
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
            FeatureSwitch(ChatFeature.AVATAR, "消息头像", "让聊天里每条消息都显示头像")
            FeatureSwitch(ChatFeature.STICKER_AS_IMAGE, "以图片方式打开表情", "点击表情时使用图片查看器预览")
        }
    }
}

@Composable
private fun FeatureSwitch(feature: ChatFeature, title: String, summary: String) {
    val context = LocalContext.current
    var enabled by remember(context, feature) { mutableStateOf(feature.isEnabled(context)) }
    SuperSwitch(
        title = title,
        summary = summary,
        checked = enabled,
        onCheckedChange = {
            feature.setEnabled(context, it)
            enabled = it
        }
    )
}
