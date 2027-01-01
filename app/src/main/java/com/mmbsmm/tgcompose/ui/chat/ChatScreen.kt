package com.mmbsmm.tgcompose.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi
import com.mmbsmm.tgcompose.tdlib.MessageItem
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(chatId: Long, title: String) {
    val s = LocalServices.current
    val ui = LocalTgUi.current
    val all by s.repo.messages.collectAsState()
    val messages = all[chatId].orEmpty()
    val connection by s.td.connection.collectAsState()
    val appearance by s.appearance.state
    var draft by remember(chatId) { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(chatId) { s.repo.openChat(chatId) }
    DisposableEffect(chatId) { onDispose { s.repo.closeChat(chatId) } }
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1) }

    ui.Screen(
        title = title,
        subtitle = if (s.td.live) "$connection · ${messages.size} 条消息" else "演示模式 · 本地消息",
        onBack = { s.nav.pop() },
        content = { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(messages, key = { it.id }) { m -> Bubble(m, appearance.palette.accent) }
                    if (messages.isEmpty()) item { ui.BodyText("暂无消息，发一条试试", secondary = true) }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) { ui.Edit(draft, { draft = it }, "输入消息…") }
                    Spacer(Modifier.size(8.dp))
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(appearance.palette.accent)
                            .clickable {
                                scope.launch {
                                    error = s.repo.sendText(chatId, draft)
                                    if (error == null) draft = ""
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) { ui.BodyText("➤") }
                }
                error?.let { ui.BodyText("发送失败：$it", secondary = true) }
            }
        },
    )
}

@Composable
private fun Bubble(m: MessageItem, accent: androidx.compose.ui.graphics.Color) {
    val ui = LocalTgUi.current
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (m.outgoing) Alignment.End else Alignment.Start,
    ) {
        Box(
            Modifier.widthIn(max = 280.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                .background(if (m.outgoing) accent.copy(alpha = .85f) else accent.copy(alpha = .16f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column {
                if (!m.sender.isNullOrEmpty()) ui.BodyText(m.sender, secondary = true)
                ui.BodyText(m.text)
                ui.BodyText(if (m.pending) "发送中…" else m.time, secondary = true)
            }
        }
    }
}
