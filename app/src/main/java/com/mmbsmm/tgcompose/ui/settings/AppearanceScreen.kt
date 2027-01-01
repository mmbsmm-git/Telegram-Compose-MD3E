package com.mmbsmm.tgcompose.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi
import com.mmbsmm.tgcompose.theme.BlendMode
import com.mmbsmm.tgcompose.theme.BuiltInPalette
import com.mmbsmm.tgcompose.theme.ColorSource
import com.mmbsmm.tgcompose.theme.UiStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceScreen() {
    val s = LocalServices.current
    val ui = LocalTgUi.current
    val a by s.appearance.state

    ui.Screen(
        title = "外观设置",
        subtitle = "风格、取色与配色",
        onBack = { s.nav.pop() },
        content = { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ui.Section("界面风格") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        UiStyle.entries.forEach { style ->
                            ui.Chip(style.label, a.style == style) {
                                s.appearance.set { it.copy(style = style) }
                            }
                        }
                    }
                    ui.BodyText(
                        if (a.style == UiStyle.MD3E) "Material 3 Expressive：大圆角、强调排版与弹性动效"
                        else "Miuix：HyperOS 风格组件与卡片",
                        secondary = true,
                    )
                }

                ui.Section("颜色来源") {
                    ui.SwitchRow(
                        title = "系统莫奈取色",
                        subtitle = if (a.monetAvailable) "跟随壁纸生成配色（Android 12+）" else "当前系统低于 Android 12，自动回退内置配色",
                        checked = a.colorSource == ColorSource.MONET,
                        enabled = a.monetAvailable,
                    ) { on ->
                        s.appearance.set { it.copy(colorSource = if (on) ColorSource.MONET else ColorSource.BUILT_IN) }
                    }
                }

                ui.Section("内置配色 · 7 套") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        BuiltInPalette.entries.forEach { p ->
                            ui.Chip(p.label, a.palette == p && a.colorSource == ColorSource.BUILT_IN, dot = p.accent) {
                                s.appearance.set { it.copy(colorSource = ColorSource.BUILT_IN, palette = p) }
                            }
                        }
                    }
                }

                ui.Section("调和算法") {
                    ui.BodyText("从主色生成 6 色调和色板，影响 MD3E 的 primary / secondary / tertiary", secondary = true)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        BlendMode.entries.forEach { m ->
                            ui.Chip(m.name, a.blendMode == m) { s.appearance.set { it.copy(blendMode = m) } }
                        }
                    }
                }

                ui.Section("深色模式") {
                    ui.SwitchRow("跟随系统", checked = a.followSystemDark) { on ->
                        s.appearance.set { it.copy(followSystemDark = on) }
                    }
                    ui.SwitchRow("强制深色", enabled = !a.followSystemDark, checked = a.dark) { on ->
                        s.appearance.set { it.copy(dark = on) }
                    }
                }

                ui.Section("字号") {
                    val scale = s.prefs.string("font_scale", "1.0")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        listOf("0.9" to "小", "1.0" to "标准", "1.1" to "大", "1.2" to "超大").forEach { (v, label) ->
                            ui.Chip(label, scale == v) { s.prefs.set("font_scale", v) }
                        }
                    }
                    ui.BodyText("偏好已保存（排版缩放会在下一次渲染生效）", secondary = true)
                }
                Spacer(Modifier.size(24.dp))
            }
        },
    )
}
