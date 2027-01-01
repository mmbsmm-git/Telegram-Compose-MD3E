package com.mmbsmm.tgcompose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.mmbsmm.tgcompose.tdlib.ChatPreview
import com.mmbsmm.tgcompose.tdlib.DemoTdlibGateway
import com.mmbsmm.tgcompose.theme.Appearance
import com.mmbsmm.tgcompose.theme.AppearanceController
import com.mmbsmm.tgcompose.theme.ColorSource
import com.mmbsmm.tgcompose.theme.UiStyle

/** Miuix (HyperOS) rendition of the same screen, built from miuix components. */
@Composable
fun MiuixRoot(controller: AppearanceController, a: Appearance) {
    val chats by DemoTdlibGateway().chats().collectAsState(initial = emptyList())
    Scaffold(
        topBar = { SmallTopAppBar(title = "TG Compose") },
        content = { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = padding.calculateTopPadding() + 12.dp, start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { MiuixAppearanceCard(a, controller) }
                item { Text("聊天", color = MiuixTheme.colorScheme.onBackground) }
                items(chats, key = { it.id }) { chat -> MiuixChatCard(chat) }
            }
        },
    )
}

@Composable
private fun MiuixAppearanceCard(a: Appearance, c: AppearanceController) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(4.dp)) {
            SwitchPreference(
                title = "使用 Miuix 风格",
                summary = "关闭则切回 Material 3 Expressive",
                checked = a.style == UiStyle.MIUIX,
                onCheckedChange = { on -> c.set { it.copy(style = if (on) UiStyle.MIUIX else UiStyle.MD3E) } },
            )
            SwitchPreference(
                title = "系统莫奈取色",
                summary = if (a.monetAvailable) "跟随壁纸生成配色" else "需要 Android 12 及以上",
                checked = a.colorSource == ColorSource.MONET,
                onCheckedChange = { on -> c.set { it.copy(colorSource = if (on) ColorSource.MONET else ColorSource.BUILT_IN) } },
                enabled = a.monetAvailable,
            )
            Spacer(Modifier.height(4.dp))
            Text("内置配色", color = MiuixTheme.colorScheme.onSurfaceVariantSummary, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(6.dp))
            com.mmbsmm.tgcompose.theme.BuiltInPalette.entries.forEach { p ->
                SwitchPreference(
                    title = p.label,
                    checked = a.colorSource == ColorSource.BUILT_IN && a.palette == p,
                    onCheckedChange = { c.set { it.copy(colorSource = ColorSource.BUILT_IN, palette = p) } },
                )
            }
        }
    }
}

@Composable
private fun MiuixChatCard(chat: ChatPreview) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.layout.Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) { Text(chat.title.take(1), color = MiuixTheme.colorScheme.primary) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(chat.title, color = MiuixTheme.colorScheme.onSurface)
                Text(chat.lastMessage, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            }
            Text(chat.time, color = MiuixTheme.colorScheme.onSurfaceVariantActions)
        }
    }
}
