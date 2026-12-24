package com.hxposed.ovo.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.hxposed.ovo.BuildConfig
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperDropdown
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.ArrowRight
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val PROJECT_URL = "https://github.com/XiaoHanOvO6/HXposed"

@Composable
internal fun SettingsPage(
    title: String,
    sectionTitle: String,
    themeTitle: String,
    themeLabels: List<String>,
    selectedTheme: Int,
    onThemeChange: (Int) -> Unit,
    onBack: (() -> Unit)? = null,
    extraSettings: (@Composable () -> Unit)? = null
) {
    val scrollBehavior = MiuixScrollBehavior()
    Scaffold(
        topBar = {
            TopAppBar(
                title = title,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp).size(48.dp)) {
                            Icon(
                                imageVector = MiuixIcons.Basic.ArrowRight,
                                contentDescription = "返回",
                                modifier = Modifier.size(15.dp, 24.dp).rotate(180f),
                                tint = MiuixTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { insets ->
        Column(
            Modifier.fillMaxSize()
                .padding(insets)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            extraSettings?.invoke()
            SmallTitle(sectionTitle)
            Card(Modifier.padding(horizontal = 12.dp)) {
                SuperDropdown(
                    title = themeTitle,
                    items = themeLabels,
                    selectedIndex = selectedTheme,
                    onSelectedIndexChange = onThemeChange
                )
            }

            SmallTitle("关于", Modifier.padding(top = 12.dp))
            AboutCard()
        }
    }
}

@Composable
private fun AboutCard() {
    val context = LocalContext.current
    val valueColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
    Card(Modifier.padding(horizontal = 12.dp)) {
        BasicComponent(
            title = "模块版本",
            endActions = { Text(BuildConfig.VERSION_NAME, color = valueColor) }
        )
        BasicComponent(
            title = "适配版本",
            endActions = { Text("TIM 4.1.0", color = valueColor) }
        )
        SuperArrow(
            title = "GitHub",
            onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, PROJECT_URL.toUri()))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "未找到可打开链接的应用", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
