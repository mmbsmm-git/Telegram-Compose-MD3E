package com.mmbsmm.tgcompose.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmbsmm.tgcompose.theme.AppearanceController
import com.mmbsmm.tgcompose.theme.UiStyle

@Composable
fun AppRoot(controller: AppearanceController, showSettings: Boolean, onSettingsChanged: (Boolean) -> Unit) {
    val a by controller.state
    if (showSettings) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            TextButton(onClick = { onSettingsChanged(false) }) { Text("返回") }
            Text("外观设置：风格切换与配色选项在主界面上")
        }
    } else {
        when (a.style) {
            UiStyle.MD3E -> M3eRoot(controller, a) { onSettingsChanged(true) }
            UiStyle.MIUIX -> MiuixRoot(controller, a)
        }
    }
}
