package com.mmbsmm.tgcompose

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.mmbsmm.tgcompose.core.AppServices
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi
import com.mmbsmm.tgcompose.core.Route
import com.mmbsmm.tgcompose.theme.AppTheme
import com.mmbsmm.tgcompose.theme.UiStyle
import com.mmbsmm.tgcompose.ui.auth.AuthScreen
import com.mmbsmm.tgcompose.ui.chat.ChatScreen
import com.mmbsmm.tgcompose.ui.chats.ChatListScreen
import com.mmbsmm.tgcompose.ui.kit.M3eUi
import com.mmbsmm.tgcompose.ui.kit.MiuixUi
import com.mmbsmm.tgcompose.ui.settings.AboutScreen
import com.mmbsmm.tgcompose.ui.settings.AppearanceScreen
import com.mmbsmm.tgcompose.ui.settings.CategoryScreen
import com.mmbsmm.tgcompose.ui.settings.SettingsScreen

@Composable
fun TgApp(services: AppServices) {
    val appearance by services.appearance.state
    val ui = remember(appearance.style) {
        if (appearance.style == UiStyle.MIUIX) MiuixUi() else M3eUi()
    }
    val nav = services.nav
    val stack by nav.stack

    AppTheme(a = appearance) {
        CompositionLocalProvider(LocalServices provides services, LocalTgUi provides ui) {
            BackHandler(enabled = stack.size > 1) { nav.pop() }
            key(stack.last()) {
                when (val route = nav.current) {
                    Route.Auth -> AuthScreen()
                    Route.Chats -> ChatListScreen()
                    is Route.Chat -> ChatScreen(route.chatId, route.title)
                    Route.Settings -> SettingsScreen()
                    Route.Appearance -> AppearanceScreen()
                    Route.About -> AboutScreen()
                    else -> CategoryScreen(route)
                }
            }
        }
    }
}
