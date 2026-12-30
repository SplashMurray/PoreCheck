package com.porecheck.scanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.porecheck.scanner.ui.PoreCheckApp
import com.porecheck.scanner.ui.theme.PoreCheckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoreCheckTheme {
                PoreCheckApp()
            }
        }
    }
}
