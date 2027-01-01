package com.mmbsmm.tgcompose.tdlib

import android.content.Context
import com.mmbsmm.tgcompose.BuildConfig
import io.github.tdlibandroid.ktx.TdClient
import io.github.tdlibandroid.ktx.TdException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi

/**
 * Owns the single TDLib client, the authorization state machine and the update
 * stream. api_id / api_hash come from local.properties (see README); when they
 * are absent the app runs in an explicitly-labelled demo mode.
 */
class TdManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _auth = MutableStateFlow(AuthInfo(AuthStep.LOADING))
    val auth: StateFlow<AuthInfo> = _auth.asStateFlow()

    private val _connection = MutableStateFlow("正在初始化")
    val connection: StateFlow<String> = _connection.asStateFlow()

    private val _account = MutableStateFlow(AccountInfo("未登录", ""))
    val account: StateFlow<AccountInfo> = _account.asStateFlow()

    private val _errors = MutableStateFlow<String?>(null)
    val errors: StateFlow<String?> = _errors.asStateFlow()

    val client: TdClient? = run {
        if (BuildConfig.TG_API_ID == 0 || BuildConfig.TG_API_HASH.isEmpty()) {
            _auth.value = AuthInfo(AuthStep.UNAVAILABLE, "未配置 api_id / api_hash，当前为演示模式")
            null
        } else {
            try {
                TdClient(
                    filesDir = context.filesDir.absolutePath + "/tdlib",
                    verbosityLevel = 1,
                    apiId = BuildConfig.TG_API_ID,
                    apiHash = BuildConfig.TG_API_HASH,
                )
            } catch (t: Throwable) {
                _auth.value = AuthInfo(AuthStep.UNAVAILABLE, "TDLib 初始化失败：${t.message}")
                null
            }
        }
    }

    val live: Boolean get() = client != null
    val updates: SharedFlow<TdApi.Update>? get() = client?.updates

    fun start() {
        val c = client ?: return
        try {
            c.init()
        } catch (t: Throwable) {
            _auth.value = AuthInfo(AuthStep.UNAVAILABLE, "TDLib 启动失败：${t.message}")
            return
        }
        scope.launch { runCatching { c.send(TdApi.GetAuthorizationState()) } }
        scope.launch { c.updates.collect { onUpdate(it) } }
        scope.launch { c.errors.collect { t -> _errors.value = t.message ?: t.toString() } }
    }

    private suspend fun onUpdate(update: TdApi.Update) {
        when (update) {
            is TdApi.UpdateAuthorizationState -> handleAuth(update.authorizationState)
            is TdApi.UpdateConnectionState -> _connection.value = when (update.state.constructor) {
                TdApi.ConnectionStateReady.CONSTRUCTOR -> "已连接"
                TdApi.ConnectionStateConnecting.CONSTRUCTOR -> "连接中"
                TdApi.ConnectionStateConnectingToProxy.CONSTRUCTOR -> "通过代理连接"
                TdApi.ConnectionStateUpdating.CONSTRUCTOR -> "更新中"
                TdApi.ConnectionStateWaitingForNetwork.CONSTRUCTOR -> "等待网络"
                else -> "未知状态"
            }
        }
    }

    private suspend fun handleAuth(state: TdApi.AuthorizationState) {
        _auth.value = when (state) {
            is TdApi.AuthorizationStateWaitTdlibParameters -> AuthInfo(AuthStep.LOADING)
            is TdApi.AuthorizationStateWaitPhoneNumber -> AuthInfo(AuthStep.PHONE)
            is TdApi.AuthorizationStateWaitCode -> AuthInfo(AuthStep.CODE, "验证码已发送")
            is TdApi.AuthorizationStateWaitPassword -> AuthInfo(AuthStep.PASSWORD, state.passwordHint)
            is TdApi.AuthorizationStateWaitOtherDeviceConfirmation -> AuthInfo(AuthStep.OTHER_DEVICE, link = state.link)
            is TdApi.AuthorizationStateWaitRegistration -> AuthInfo(AuthStep.REGISTRATION, "需要注册新账号")
            is TdApi.AuthorizationStateReady -> {
                loadMe()
                AuthInfo(AuthStep.READY)
            }
            else -> AuthInfo(AuthStep.LOADING)
        }
    }

    private suspend fun loadMe() {
        val c = client ?: return
        runCatching {
            val me = c.send(TdApi.GetMe())
            _account.value = AccountInfo(
                name = listOf(me.firstName, me.lastName).filter { it.isNotEmpty() }.joinToString(" "),
                phone = me.phoneNumber,
                id = me.id,
            )
        }
    }

    suspend fun <T : TdApi.Object> send(function: TdApi.Function<T>): Result<T> {
        val c = client ?: return Result.failure(IllegalStateException("演示模式"))
        return try { Result.success(c.send(function)) }
        catch (e: TdException) { Result.failure(e) }
        catch (e: Exception) { Result.failure(e) }
    }

    fun <T : TdApi.Object> launchSend(function: TdApi.Function<T>, onResult: (String?) -> Unit) {
        val c = client ?: return
        scope.launch {
            val err = try { c.send(function); null }
            catch (e: TdException) { e.message }
            catch (e: Exception) { e.message }
            onResult(err)
        }
    }

    fun clearError() { _errors.value = null }

    fun logout() {
        launchSend(TdApi.LogOut()) { }
    }
}
