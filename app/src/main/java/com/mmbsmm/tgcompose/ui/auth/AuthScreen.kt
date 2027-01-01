package com.mmbsmm.tgcompose.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.core.LocalServices
import com.mmbsmm.tgcompose.core.LocalTgUi
import com.mmbsmm.tgcompose.core.Route
import com.mmbsmm.tgcompose.tdlib.AuthStep
import org.drinkless.tdlib.TdApi

@Composable
fun AuthScreen() {
    val s = LocalServices.current
    val ui = LocalTgUi.current
    val auth by s.td.auth.collectAsState()
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(auth.step) {
        if (auth.step == AuthStep.READY) s.nav.replace(Route.Chats)
        if (auth.step != AuthStep.UNAVAILABLE) input = ""
    }

    ui.Screen(
        title = when (auth.step) {
            AuthStep.PHONE -> "输入手机号"
            AuthStep.CODE -> "输入验证码"
            AuthStep.PASSWORD -> "两步验证"
            AuthStep.OTHER_DEVICE -> "在其他设备确认"
            AuthStep.REGISTRATION -> "注册"
            AuthStep.UNAVAILABLE -> "演示模式"
            else -> "TG Compose"
        },
        subtitle = auth.hint.ifEmpty { "基于 TDLib 的非官方客户端" },
        content = { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (auth.step) {
                    AuthStep.LOADING -> ui.BodyText("正在连接 TDLib…", secondary = true)
                    AuthStep.UNAVAILABLE -> {
                        ui.Section("当前状态") {
                            ui.BodyText(auth.hint.ifEmpty { "未配置 Telegram API 凭据" }, secondary = true)
                        }
                        ui.Section("说明") {
                            ui.BodyText("在 local.properties 填入 telegram.apiId 与 telegram.apiHash 后重新编译，即可走完整登录流程。", secondary = true)
                        }
                        ui.Button("进入演示界面") { s.nav.replace(Route.Chats) }
                    }
                    AuthStep.PHONE -> {
                        ui.Edit(input, { input = it }, "+86 手机号")
                        ui.Button("下一步") {
                            s.td.launchSend(
                                TdApi.SetAuthenticationPhoneNumber(input.trim(), null)
                            ) { error = it }
                        }
                    }
                    AuthStep.CODE -> {
                        ui.Edit(input, { input = it }, "验证码")
                        ui.Button("提交验证码") {
                            s.td.launchSend(TdApi.CheckAuthenticationCode(input.trim())) { error = it }
                        }
                    }
                    AuthStep.PASSWORD -> {
                        ui.Edit(input, { input = it }, "密码${if (auth.hint.isNotEmpty()) "（提示：${auth.hint}）" else ""}")
                        ui.Button("登录") {
                            s.td.launchSend(TdApi.CheckAuthenticationPassword(input)) { error = it }
                        }
                    }
                    AuthStep.OTHER_DEVICE -> {
                        ui.Section("确认链接") { ui.BodyText(auth.link, secondary = true) }
                        ui.BodyText("在已登录的 Telegram 设备上确认本次登录，界面会自动跳转。", secondary = true)
                    }
                    AuthStep.REGISTRATION -> ui.BodyText("当前账号需要注册，请在官方客户端完成注册后再登录。", secondary = true)
                    AuthStep.READY -> ui.BodyText("登录成功，正在进入会话列表…")
                }
                error?.let { ui.BodyText("错误：$it", secondary = true) }
                Spacer(Modifier.height(8.dp))
                ui.BodyText("TDLib 由 Telegram 官方提供，遵循 Boost Software License 1.0。", secondary = true)
            }
        },
    )
}
