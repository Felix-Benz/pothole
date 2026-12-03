package com.example.pothole

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.pothole.ui.home.HomeScreen
import com.example.pothole.ui.reporting.LocationPermissions
import com.example.pothole.ui.reporting.ReportScreen
import com.example.pothole.ui.reporting.hasLocationPermission
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.PotholeTheme

private enum class Screen { Home, Report }

class MainActivity : ComponentActivity() {
    private var locationGranted by mutableStateOf(false)

    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            locationGranted = results.values.any { it }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        locationGranted = hasLocationPermission(this)
        if (!locationGranted && savedInstanceState == null) {
            locationPermissionRequest.launch(LocationPermissions)
        }

        setContent {
            PotholeTheme {
                var currentScreen by rememberSaveable { mutableStateOf(Screen.Home) }

                BackHandler(enabled = currentScreen != Screen.Home) {
                    currentScreen = Screen.Home
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Background,
                ) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding)
                    when (currentScreen) {
                        Screen.Home -> HomeScreen(
                            modifier = screenModifier,
                            onReportClick = { currentScreen = Screen.Report },
                        )
                        Screen.Report -> ReportScreen(
                            modifier = screenModifier,
                            onBackClick = { currentScreen = Screen.Home },
                            hasLocationPermission = locationGranted,
                        )
                    }
                }
            }
        }
    }
}
