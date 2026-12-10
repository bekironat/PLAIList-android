package com.onat.plailist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.onat.plailist.ui.PlaiListRootScreen
import com.onat.plailist.ui.theme.PlaiListTheme
import com.onat.plailist.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF131315.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF131315.toInt())
        )

        setContent {
            PlaiListTheme {
                PlaiListRootScreen(viewModel = viewModel)
            }
        }
    }
}
