package com.evcharger.kiosk

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.evcharger.kiosk.presentation.common.theme.EVChargerKioskTheme
import com.evcharger.kiosk.presentation.navigation.KioskNavGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        enableEdgeToEdge()
        setContent {
            EVChargerKioskTheme {
                KioskNavGraph(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
