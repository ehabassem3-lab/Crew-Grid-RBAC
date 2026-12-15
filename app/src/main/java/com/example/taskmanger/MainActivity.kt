package com.example.taskmanger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.taskmanger.core.routes.AppNavigation
import com.example.taskmanger.features.ui.theme.TaskMangerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()          // must be first
        super.onCreate(savedInstanceState)
        setContent {
            TaskMangerTheme {
                AppNavigation()
            }
        }
    }
}
