package com.mmbsmm.tgcompose.tdlib

import androidx.compose.ui.graphics.Color

data class ChatItem(
    val id: Long,
    val title: String,
    val lastMessage: String,
    val time: String,
    val unread: Int,
    val order: Long,
    val accent: Color,
    val muted: Boolean = false,
    val verified: Boolean = false,
)

data class MessageItem(
    val id: Long,
    val text: String,
    val time: String,
    val outgoing: Boolean,
    val sender: String? = null,
    val pending: Boolean = false,
)

enum class AuthStep { LOADING, PHONE, CODE, PASSWORD, OTHER_DEVICE, REGISTRATION, READY, UNAVAILABLE }

data class AuthInfo(val step: AuthStep, val hint: String = "", val link: String = "")

data class AccountInfo(val name: String, val phone: String, val id: Long = 0L)
