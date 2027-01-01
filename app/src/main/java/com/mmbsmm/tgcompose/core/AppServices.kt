package com.mmbsmm.tgcompose.core

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.mmbsmm.tgcompose.tdlib.TdManager
import com.mmbsmm.tgcompose.tdlib.TdRepository
import com.mmbsmm.tgcompose.theme.Appearance
import com.mmbsmm.tgcompose.theme.AppearanceController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Application-scoped services, created once in MainActivity. */
class AppServices(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val td = TdManager(context)
    val repo = TdRepository(td)
    val appearance = AppearanceController(context, scope, Appearance())
    val prefs = SettingsPrefs(context, scope)
    val nav = NavState(Route.Auth)

    fun start() {
        td.start()
        repo.start()
    }
}

val LocalServices = staticCompositionLocalOf<AppServices> { error("No AppServices provided") }
