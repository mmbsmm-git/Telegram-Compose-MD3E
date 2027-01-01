package com.mmbsmm.tgcompose.tdlib

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Chat list, message history and send path. Mirrors the official client's data flow. */
class TdRepository(private val manager: TdManager) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _chats = MutableStateFlow(if (manager.live) emptyList() else DemoData.chats)
    val chats: StateFlow<List<ChatItem>> = _chats.asStateFlow()

    private val _messages = MutableStateFlow<Map<Long, List<MessageItem>>>(emptyMap())
    val messages: StateFlow<Map<Long, List<MessageItem>>> = _messages.asStateFlow()

    private val chatMap = HashMap<Long, TdApi.Chat>()
    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dayFmt = SimpleDateFormat("MM/dd", Locale.getDefault())

    fun start() {
        if (!manager.live) return
        scope.launch { refreshChats() }
        scope.launch {
            manager.updates?.collect { u -> handleUpdate(u) }
        }
    }

    private fun timeOf(seconds: Int): String {
        if (seconds == 0) return ""
        val d = Date(seconds.toLong() * 1000L)
        val now = Date()
        val sameDay = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(d) ==
                SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(now)
        return if (sameDay) timeFmt.format(d) else dayFmt.format(d)
    }

    private fun textOf(message: TdApi.Message?): String {
        val m = message ?: return ""
        return when (val c = m.content) {
            is TdApi.MessageText -> c.text.text
            is TdApi.MessagePhoto -> "照片"
            is TdApi.MessageVideo -> "视频"
            is TdApi.MessageDocument -> "文件"
            is TdApi.MessageSticker -> "贴纸"
            is TdApi.MessageAnimation -> "GIF"
            is TdApi.MessageVoiceNote -> "语音消息"
            is TdApi.MessageAudio -> "音频"
            is TdApi.MessageLocation -> "位置"
            is TdApi.MessageContact -> "联系人"
            is TdApi.MessageCall -> "通话"
            else -> "消息"
        }
    }

    private fun toItem(c: TdApi.Chat): ChatItem {
        val order = c.positions.firstOrNull()?.order ?: 0L
        val accent = androidx.compose.ui.graphics.Color(0xFF6E93B8)
        return ChatItem(
            id = c.id,
            title = c.title.ifEmpty { "已删除的会话" },
            lastMessage = textOf(c.lastMessage),
            time = timeOf(c.lastMessage?.date ?: 0),
            unread = c.unreadCount,
            order = order,
            accent = accent,
            muted = c.notificationSettings?.muteFor?.let { it > 0 } ?: false,
        )
    }

    suspend fun refreshChats() {
        if (!manager.live) return
        val res = manager.send(TdApi.GetChats(TdApi.ChatListMain(), 100)).getOrNull() ?: return
        chatMap.clear()
        for (id in res.chatIds) {
            val chat = manager.send(TdApi.GetChat(id)).getOrNull() ?: continue
            chatMap[id] = chat
        }
        publishChats()
    }

    private fun publishChats() {
        _chats.value = chatMap.values.map { toItem(it) }.sortedByDescending { it.order }
    }

    private suspend fun handleUpdate(u: TdApi.Update) {
        when (u) {
            is TdApi.UpdateNewChat -> { chatMap[u.chat.id] = u.chat; publishChats() }
            is TdApi.UpdateChatTitle -> { chatMap[u.chatId]?.let { it.title = u.title }; publishChats() }
            is TdApi.UpdateChatLastMessage -> {
                chatMap[u.chatId]?.let { it.lastMessage = u.lastMessage }
                publishChats()
            }
            is TdApi.UpdateChatPosition -> publishChats()
            is TdApi.UpdateChatReadInbox -> { chatMap[u.chatId]?.let { it.unreadCount = u.unreadCount }; publishChats() }
            is TdApi.UpdateNewMessage -> appendMessage(u.message)
            is TdApi.UpdateMessageSendSucceeded -> replaceMessage(u.oldMessageId, u.message)
            is TdApi.UpdateDeleteMessages -> {
                if (u.isPermanent) {
                    val set = u.messageIds.toHashSet()
                    _messages.value = _messages.value.mapValues { (id, list) ->
                        if (id == u.chatId) list.filterNot { it.id in set } else list
                    }
                }
            }
        }
    }

    private fun toMessage(m: TdApi.Message, pending: Boolean = false): MessageItem = MessageItem(
        id = m.id,
        text = textOf(m),
        time = timeOf(m.date),
        outgoing = m.isOutgoing,
        sender = if (m.senderId is TdApi.MessageSenderUser) null else "",
        pending = pending,
    )

    private fun appendMessage(m: TdApi.Message) {
        val key = m.chatId
        val cur = _messages.value[key].orEmpty()
        if (cur.any { it.id == m.id }) return
        _messages.value = _messages.value + (key to (cur + toMessage(m)).sortedBy { it.id })
        scope.launch { refreshChats() }
    }

    private fun replaceMessage(oldId: Long, m: TdApi.Message) {
        val key = m.chatId
        val cur = _messages.value[key].orEmpty().filterNot { it.id == oldId }
        _messages.value = _messages.value + (key to (cur + toMessage(m)).sortedBy { it.id })
    }

    suspend fun openChat(chatId: Long) {
        if (!manager.live) {
            _messages.value = _messages.value + (chatId to DemoData.messages(chatId))
            return
        }
        manager.send(TdApi.OpenChat(chatId))
        val res = manager.send(TdApi.GetChatHistory(chatId, 0L, 0, 50, false)).getOrNull() ?: return
        _messages.value = _messages.value + (chatId to res.messages.reversed().map { toMessage(it) })
        manager.send(TdApi.ViewMessages(chatId, res.messages.map { it.id }.toLongArray(), TdApi.MessageSourceChatHistory(), false))
    }

    fun closeChat(chatId: Long) {
        if (manager.live) manager.launchSend(TdApi.CloseChat(chatId)) { }
    }

    suspend fun sendText(chatId: Long, text: String): String? {
        if (text.isBlank()) return null
        if (!manager.live) {
            val cur = _messages.value[chatId].orEmpty()
            val item = MessageItem(
                id = (cur.maxOfOrNull { it.id } ?: 0L) + 1L,
                text = text,
                time = timeFmt.format(Date()),
                outgoing = true,
            )
            _messages.value = _messages.value + (chatId to cur + item)
            _chats.value = _chats.value.map { if (it.id == chatId) it.copy(lastMessage = text, time = item.time) else it }
            return null
        }
        val content = TdApi.InputMessageText(
            TdApi.FormattedText(text, emptyArray<TdApi.TextEntity>()),
            null,
            false,
        )
        val res = manager.send(TdApi.SendMessage(chatId, null, null, null, null, content))
        return res.exceptionOrNull()?.message
    }
}
