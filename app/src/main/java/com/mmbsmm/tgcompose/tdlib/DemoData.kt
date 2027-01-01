package com.mmbsmm.tgcompose.tdlib

import androidx.compose.ui.graphics.Color

/** Local data used when native TDLib is unavailable or API credentials are not configured. */
object DemoData {
    val chats = listOf(
        ChatItem(1, "收藏的消息", "把配色表存这里", "09:41", 0, 100L, Color(0xFF6E93B8)),
        ChatItem(2, "TG Compose 开发组", "MD3E 和 Miuix 都能切了", "09:12", 3, 95L, Color(0xFF7D9A6B)),
        ChatItem(3, "配色灵感", "奶油蓝 / 樱花粉 / 抹茶绿", "昨天", 0, 90L, Color(0xFFE0899E)),
        ChatItem(4, "Android 12+ 莫奈", "壁纸取色已接入", "昨天", 1, 85L, Color(0xFF4E8FA8)),
        ChatItem(5, "CI 构建通知", "assembleDebug 通过", "周三", 0, 80L, Color(0xFFE8823C)),
    )

    fun messages(chatId: Long): List<MessageItem> = when (chatId) {
        1L -> listOf(
            MessageItem(1, "收藏的消息只有自己能看到", "09:30", false),
            MessageItem(2, "把 7 套预设配色表存这里", "09:41", true),
        )
        2L -> listOf(
            MessageItem(3, "双主题切换已经跑通了", "09:05", false, "阿明"),
            MessageItem(4, "莫奈取色在 Android 12+ 上跟壁纸走", "09:08", false, "小雪"),
            MessageItem(5, "Miuix 那套用 ThemeController 的 keyColor 接预设", "09:12", true),
        )
        else -> listOf(
            MessageItem(10, "这是一条演示消息", "昨天", false),
            MessageItem(11, "真实数据需要配置 api_id / api_hash 后登录", "昨天", true),
        )
    }
}
