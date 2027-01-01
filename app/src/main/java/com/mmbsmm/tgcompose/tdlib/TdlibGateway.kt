package com.mmbsmm.tgcompose.tdlib

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Boundary to TDLib. This scaffold ships a demo source so the UI/theme work
 * can be built and verified on CI without cross-compiling libtdjson.so.
 *
 * To go live: add the TDLib Android artifacts (or build example/android and
 * drop the .so files into app/src/main/jniLibs/<abi>/), then replace
 * DemoTdlibGateway with a JNI-backed implementation that forwards
 * sendRequest / receive updates into the same ChatPreview model.
 */
data class ChatPreview(val id: Long, val title: String, val lastMessage: String, val unread: Int, val time: String)

interface TdlibGateway {
    fun chats(): Flow<List<ChatPreview>>
    val displayName: String
}

class DemoTdlibGateway : TdlibGateway {
    override val displayName = "演示数据（未连接 TDLib）"
    override fun chats(): Flow<List<ChatPreview>> = flowOf(
        listOf(
            ChatPreview(1, "收藏的消息", "把配色表存这里", 0, "09:41"),
            ChatPreview(2, "TG Compose 开发组", "MD3E 和 Miuix 都能切了", 3, "09:12"),
            ChatPreview(3, "配色灵感", "奶油蓝 / 樱花粉 / 抹茶绿", 0, "昨天"),
            ChatPreview(4, "Android 12+ 莫奈", "壁纸取色已接入", 1, "昨天"),
            ChatPreview(5, "CI 构建通知", "assembleDebug 通过", 0, "周三"),
        )
    )
}
