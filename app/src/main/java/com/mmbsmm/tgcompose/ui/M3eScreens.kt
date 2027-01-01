package com.mmbsmm.tgcompose.ui

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.tdlib.ChatPreview
import com.mmbsmm.tgcompose.tdlib.DemoTdlibGateway
import com.mmbsmm.tgcompose.theme.Appearance
import com.mmbsmm.tgcompose.theme.AppearanceController
import com.mmbsmm.tgcompose.theme.BlendMode
import com.mmbsmm.tgcompose.theme.BuiltInPalette
import com.mmbsmm.tgcompose.theme.ColorSource
import com.mmbsmm.tgcompose.theme.UiStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3eRoot(controller: AppearanceController, a: Appearance, onOpenSettings: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val chats by DemoTdlibGateway().chats().collectAsState(initial = emptyList())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("TG Compose", fontWeight = FontWeight.Bold) },
                actions = {
                    androidx.compose.material3.IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "外观设置")
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenSettings,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ) { Icon(Icons.Filled.Palette, contentDescription = "主题") }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { StyleSwitchRow(a, controller) }
            item { PaletteChipRow(a, controller) }
            item { Spacer(Modifier.height(4.dp)); Text("聊天", style = MaterialTheme.typography.titleLarge) }
            items(chats, key = { it.id }) { chat -> ChatCard(chat) }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun StyleSwitchRow(a: Appearance, c: AppearanceController) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("界面风格", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                UiStyle.entries.forEachIndexed { i, s ->
                    SegmentedButton(
                        selected = a.style == s,
                        onClick = { c.set { it.copy(style = s) } },
                        shape = SegmentedButtonDefaults.itemShape(i, UiStyle.entries.size),
                    ) { Text(if (s == UiStyle.MD3E) "MD3E" else "Miuix") }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("系统莫奈取色", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(
                    checked = a.colorSource == ColorSource.MONET,
                    onCheckedChange = { on -> c.set { it.copy(colorSource = if (on) ColorSource.MONET else ColorSource.BUILT_IN) } },
                    enabled = a.monetAvailable,
                )
            }
            if (!a.monetAvailable) {
                Text("当前系统低于 Android 12，自动回退到内置配色", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun PaletteChipRow(a: Appearance, c: AppearanceController) {
    Column {
        Text("内置配色 · 7 套", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp))
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BuiltInPalette.entries.forEach { p ->
                FilterChip(
                    selected = a.palette == p && a.colorSource == ColorSource.BUILT_IN,
                    onClick = { c.set { it.copy(colorSource = ColorSource.BUILT_IN, palette = p) } },
                    label = { Text(p.label) },
                    leadingIcon = {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(p.accent))
                    },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("调和算法：${a.blendMode.name}", style = MaterialTheme.typography.bodySmall)
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BlendMode.entries.forEach { m ->
                FilterChip(
                    selected = a.blendMode == m,
                    onClick = { c.set { it.copy(blendMode = m) } },
                    label = { Text(m.name.take(4)) },
                )
            }
        }
    }
}

@Composable
private fun ChatCard(chat: ChatPreview) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) { Text(chat.title.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(chat.title, style = MaterialTheme.typography.titleMedium)
                Text(chat.lastMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(chat.time, style = MaterialTheme.typography.bodySmall)
                if (chat.unread > 0) {
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) { Text("${chat.unread}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary) }
                }
            }
        }
    }
}
