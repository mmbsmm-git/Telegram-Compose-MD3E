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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi
import com.mmbsmm.tgcompose.core.Route

private data class ToggleSpec(val key: String, val title: String, val subtitle: String? = null, val default: Boolean = false)

private fun toggles(route: Route): List<ToggleSpec> = when (route) {
    Route.General -> listOf(
        ToggleSpec("enter_send", "回车发送", "关闭则用发送按钮", false),
        ToggleSpec("gif_autoplay", "自动播放 GIF", null, true),
        ToggleSpec("save_gallery", "保存到相册", null, true),
        ToggleSpec("power_saving", "省电模式", "降低动画与后台刷新"),
    )
    Route.Notifications -> listOf(
        ToggleSpec("notify_private", "私聊通知", null, true),
        ToggleSpec("notify_group", "群组通知", null, true),
        ToggleSpec("notify_channel", "频道通知", null, true),
        ToggleSpec("notify_preview", "显示消息预览", null, true),
        ToggleSpec("notify_sound", "提示音", null, true),
    )
    Route.Privacy -> listOf(
        ToggleSpec("read_receipts", "已读回执", null, true),
        ToggleSpec("last_seen", "最后上线时间", null, true),
        ToggleSpec("blocked_list", "阻止的用户", "0 位用户"),
        ToggleSpec("two_step", "两步验证", "由服务端管理"),
    )
    Route.DataStorage -> listOf(
        ToggleSpec("auto_media", "自动下载媒体", null, true),
        ToggleSpec("auto_mobile", "使用移动数据时下载", null, false),
        ToggleSpec("auto_roaming", "漫游时下载", null, false),
        ToggleSpec("save_cache", "保留缓存", null, true),
    )
    else -> emptyList()
}

private fun titleOf(route: Route): String = when (route) {
    Route.General -> "通用"
    Route.Notifications -> "通知和声音"
    Route.Privacy -> "隐私和安全"
    Route.DataStorage -> "数据和存储"
    Route.Devices -> "设备"
    Route.Language -> "语言"
    else -> "设置"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryScreen(route: Route) {
    val s = LocalServices.current
    val ui = LocalTgUi.current
    val specs = toggles(route)

    ui.Screen(
        title = titleOf(route),
        onBack = { s.nav.pop() },
        content = { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (specs.isNotEmpty()) {
                    ui.Section {
                        specs.forEach { spec ->
                            ui.SwitchRow(spec.title, spec.subtitle, s.prefs.bool(spec.key, spec.default)) {
                                s.prefs.toggle(spec.key, spec.default)
                            }
                        }
                    }
                }
                when (route) {
                    Route.Devices -> ui.Section("当前设备") {
                        ui.NavRow("本机 · TG Compose", "当前会话，最近活动：现在") {}
                        ui.BodyText("其它会话由 TDLib 的活动会话列表管理", secondary = true)
                    }
                    Route.Language -> {
                        ui.Section("界面语言") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                listOf("zh" to "简体中文", "en" to "English", "ru" to "Русский").forEach { (k, label) ->
                                    ui.Chip(label, s.prefs.string("language", "zh") == k) { s.prefs.set("language", k) }
                                }
                            }
                        }
                    }
                    else -> {}
                }
                ui.Section("说明") {
                    ui.BodyText("本页选项保存在本地偏好中；与账号相关的策略仍以 Telegram 服务端为准。", secondary = true)
                }
                Spacer(Modifier.size(24.dp))
            }
        },
    )
}
