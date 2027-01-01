package com.mmbsmm.tgcompose.ui.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi
import com.mmbsmm.tgcompose.core.Route
import com.mmbsmm.tgcompose.tdlib.ChatItem
import com.mmbsmm.tgcompose.ui.kit.M3eUi

@Composable
fun ChatListScreen() {
    val s = LocalServices.current
    val ui = LocalTgUi.current
    val chats by s.repo.chats.collectAsState()
    val account by s.td.account.collectAsState()
    val connection by s.td.connection.collectAsState()
    val appearance by s.appearance.state
    var query by remember { mutableStateOf("") }
    val shown = chats.filter { it.title.contains(query, ignoreCase = true) || it.lastMessage.contains(query, ignoreCase = true) }

    ui.Screen(
        title = "TG Compose",
        subtitle = if (s.td.live) connection else "演示模式 · 未连接 TDLib",
        drawer = {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Box(
                    Modifier.size(56.dp).clip(CircleShape)
                        .background(appearance.palette.accent),
                    contentAlignment = Alignment.Center,
                ) { ui.BodyText(account.name.take(1).ifEmpty { "T" }) }
                Spacer(Modifier.size(10.dp))
                ui.BodyText(account.name.ifEmpty { "未登录" })
                ui.BodyText(account.phone.ifEmpty { "演示数据" }, secondary = true)
            }
            Spacer(Modifier.size(8.dp))
            ui.NavRow("收藏的消息", dot = appearance.palette.accent) {
                s.nav.push(Route.Chat(1L, "收藏的消息"))
            }
            ui.NavRow("外观设置", subtitle = "风格、莫奈取色、内置配色") { s.nav.push(Route.Appearance) }
            ui.NavRow("设置", subtitle = "账号、通知、隐私、数据") { s.nav.push(Route.Settings) }
            ui.NavRow("深色模式", trailing = if (appearance.followSystemDark) "跟随系统" else if (appearance.dark) "开" else "关") {
                s.appearance.set { it.copy(followSystemDark = false, dark = !it.dark) }
            }
        },
        floatingActionButton = {
            if (ui is M3eUi) FloatingActionButton(onClick = { }) { Icon(Icons.Filled.Add, "新建消息") }
        },
        content = { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    ui.Edit(query, { query = it }, "搜索会话")
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(shown, key = { it.id }) { chat ->
                        ChatRow(chat) { s.nav.push(Route.Chat(chat.id, chat.title)) }
                    }
                    if (shown.isEmpty()) item { Box(Modifier.padding(24.dp)) { ui.BodyText("没有会话", secondary = true) } }
                }
            }
        },
    )
}

@Composable
private fun ChatRow(chat: ChatItem, onClick: () -> Unit) {
    val ui = LocalTgUi.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(chat.accent),
            contentAlignment = Alignment.Center,
        ) { ui.BodyText(chat.title.take(1)) }
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            ui.BodyText(chat.title)
            ui.BodyText(chat.lastMessage, secondary = true)
        }
        Column(horizontalAlignment = Alignment.End) {
            ui.BodyText(chat.time, secondary = true)
            if (chat.unread > 0) {
                Spacer(Modifier.size(4.dp))
                Box(
                    Modifier.size(22.dp).clip(CircleShape).background(chat.accent),
                    contentAlignment = Alignment.Center,
                ) { ui.BodyText("${chat.unread}") }
            }
        }
    }
}
