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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi
import com.mmbsmm.tgcompose.core.Route

@Composable
fun SettingsScreen() {
    val s = LocalServices.current
    val ui = LocalTgUi.current
    val account by s.td.account.collectAsState()
    val appearance by s.appearance.state

    ui.Screen(
        title = "设置",
        subtitle = if (s.td.live) account.phone else "演示模式",
        onBack = { s.nav.pop() },
        content = { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ui.Section("账号") {
                    ui.NavRow(account.name.ifEmpty { "未登录" }, account.phone.ifEmpty { "演示数据" }, dot = appearance.palette.accent) {}
                }
                ui.Section("常规") {
                    ui.NavRow("通用", "消息、媒体与省电") { s.nav.push(Route.General) }
                    ui.NavRow("通知和声音", "私聊、群组、频道") { s.nav.push(Route.Notifications) }
                    ui.NavRow("隐私和安全", "已读回执、最后上线时间") { s.nav.push(Route.Privacy) }
                    ui.NavRow("数据和存储", "自动下载、缓存") { s.nav.push(Route.DataStorage) }
                    ui.NavRow("设备", "活跃会话") { s.nav.push(Route.Devices) }
                    ui.NavRow("语言", "界面语言") { s.nav.push(Route.Language) }
                }
                ui.Section("外观") {
                    ui.NavRow("外观设置", "${appearance.style.label} · ${appearance.palette.label}") { s.nav.push(Route.Appearance) }
                }
                ui.Section("其他") {
                    ui.NavRow("关于", "版本与开源许可") { s.nav.push(Route.About) }
                    if (s.td.live) ui.Button("退出登录", primary = false) {
                        s.td.logout()
                        s.nav.replace(Route.Auth)
                    }
                }
                Spacer(Modifier.size(24.dp))
            }
        },
    )
}
