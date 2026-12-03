package com.example.pothole

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.pothole.ui.home.HomeScreen
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.PotholeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PotholeTheme {
                // The bottom navigation bar will go in this Scaffold's bottomBar slot.
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Background,
                ) { innerPadding ->
                    HomeScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
