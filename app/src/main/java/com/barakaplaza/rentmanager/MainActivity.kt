package com.barakaplaza.rentmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.barakaplaza.rentmanager.navigation.AppNavHost
import com.barakaplaza.rentmanager.ui.theme.BarakaPlazaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BarakaPlazaTheme {
                AppNavHost()
            }
        }
    }
}
