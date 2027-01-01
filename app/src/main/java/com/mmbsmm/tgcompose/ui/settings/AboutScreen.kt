package com.mmbsmm.tgcompose.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi

@Composable
fun AboutScreen() {
    val s = LocalServices.current
    val ui = LocalTgUi.current
    ui.Screen(
        title = "关于",
        onBack = { s.nav.pop() },
        content = { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ui.Section("TG Compose") {
                    ui.NavRow("版本", "0.2.0") {}
                    ui.NavRow("TDLib", if (s.td.live) "已加载 · Boost 1.0" else "未加载 · 演示模式") {}
                    ui.NavRow("界面", "Material 3 Expressive / Miuix") {}
                }
                ui.Section("开源组件") {
                    ui.NavRow("TDLib", "Telegram · Boost Software License 1.0") {}
                    ui.NavRow("Miuix", "compose-miuix-ui · Apache-2.0") {}
                    ui.NavRow("Jetpack Compose", "Google · Apache-2.0") {}
                }
                ui.Section("声明") {
                    ui.BodyText("非官方客户端。按 Telegram 源码使用要求，需使用自己的 api_id、不得冒用 Telegram 名称与纸飞机图标，并保持源码公开。", secondary = true)
                }
                Spacer(Modifier.size(24.dp))
            }
        },
    )
}
