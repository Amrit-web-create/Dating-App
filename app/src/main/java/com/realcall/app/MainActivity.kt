package com.realcall.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        Store.init(this)
        setContent { App() }
    }
}

@Composable
fun App() {
    var web by remember { mutableStateOf<WebReq?>(null) }
    var premium by remember { mutableStateOf(false) }
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = BG) {
            when {
                web != null -> WebScreen(web!!) { web = null }
                Store.userId.isEmpty() -> StartScreen { web = it }
                premium -> { BackHandler { premium = false }; PremiumScreen { premium = false } }
                else -> MainScreen(
                    openWeb = { web = it },
                    openPremium = { premium = true },
                    startCall = {
                        if (Store.diamonds >= Config.COST_PER_MIN) web = WebReq(Config.CALL_URL, true)
                        else premium = true
                    })
            }
        }
    }
}
