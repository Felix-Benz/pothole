package com.example.pothole

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.pothole.ui.home.HomeScreen
import com.example.pothole.ui.map.MapScreen
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.PotholeTheme
import org.osmdroid.config.Configuration
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize osmdroid configuration
        val osmConfig = Configuration.getInstance()
        osmConfig.load(
            applicationContext,
            applicationContext.getSharedPreferences("osmdroid", MODE_PRIVATE)
        )
        osmConfig.userAgentValue = "PotholeApp/1.0 (Android; com.example.pothole; contact@example.com)"

        // Clear osmdroid cache to remove any previously cached "Access Blocked" error tiles
        try {
            val cacheDir = File(cacheDir, "osmdroid")
            if (cacheDir.exists()) {
                cacheDir.deleteRecursively()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        enableEdgeToEdge()
        setContent {
            PotholeTheme {
                var currentScreen by remember { mutableStateOf("home") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Background,
                ) { innerPadding ->
                    when (currentScreen) {
                        "home" -> HomeScreen(
                            modifier = Modifier.padding(innerPadding),
                            onMapClick = { currentScreen = "map" },
                            onViewAllClick = { currentScreen = "map" }
                        )
                        "map" -> MapScreen(
                            modifier = Modifier.padding(innerPadding),
                            onBackClick = { currentScreen = "home" }
                        )
                    }
                }
            }
        }
    }
}

