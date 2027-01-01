package com.mmbsmm.tgcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.mmbsmm.tgcompose.theme.AppTheme
import com.mmbsmm.tgcompose.theme.rememberAppearanceController
import com.mmbsmm.tgcompose.ui.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val controller = rememberAppearanceController(applicationContext)
            val a by controller.state
            var showSettings by remember { mutableStateOf(false) }
            AppTheme(a = a) {
                AppRoot(controller, showSettings) { showSettings = it }
            }
        }
    }
}
