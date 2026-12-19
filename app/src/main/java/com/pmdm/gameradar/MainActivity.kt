package com.pmdm.gameradar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.pmdm.gameradar.ui.JuegosScreen
import com.pmdm.gameradar.ui.theme.GameRadarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameRadarTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    JuegosScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
