package com.mmbsmm.tgcompose.core

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf

/** Same information architecture as the official client: auth -> chat list -> chat, plus a settings tree. */
sealed interface Route {
    data object Auth : Route
    data object Chats : Route
    data class Chat(val chatId: Long, val title: String) : Route
    data object Settings : Route
    data object Appearance : Route
    data object Notifications : Route
    data object Privacy : Route
    data object DataStorage : Route
    data object Devices : Route
    data object Language : Route
    data object General : Route
    data object About : Route
}

class NavState(initial: Route) {
    private val _stack: MutableState<List<Route>> = mutableStateOf(listOf(initial))
    val stack: State<List<Route>> get() = _stack
    val current: Route get() = _stack.value.last()

    fun push(route: Route) { _stack.value = _stack.value + route }
    fun pop(): Boolean {
        if (_stack.value.size <= 1) return false
        _stack.value = _stack.value.dropLast(1)
        return true
    }
    fun replace(route: Route) { _stack.value = listOf(route) }
    fun popTo(route: Route) {
        val i = _stack.value.indexOfLast { it == route }
        if (i >= 0) _stack.value = _stack.value.take(i + 1)
    }
}
