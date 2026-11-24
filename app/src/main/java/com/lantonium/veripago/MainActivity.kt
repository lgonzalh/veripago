package com.lantonium.veripago

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.lantonium.veripago.ui.VeriPagoApp
import com.lantonium.veripago.ui.theme.VeriPagoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            VeriPagoTheme { VeriPagoApp(this) }
        }
    }
}
