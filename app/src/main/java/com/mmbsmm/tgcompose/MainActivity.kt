package com.mmbsmm.tgcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.mmbsmm.tgcompose.core.AppServices

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val services = remember { AppServices(applicationContext).also { it.start() } }
            TgApp(services)
        }
    }
}
