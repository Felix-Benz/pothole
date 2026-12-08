package com.example.pothole

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.pothole.ui.PotholeApp
import com.example.pothole.ui.reporting.LocationPermissions
import com.example.pothole.ui.reporting.hasLocationPermission
import com.example.pothole.ui.theme.PotholeTheme

// MainActivity class
class MainActivity : ComponentActivity() {
    private var locationGranted by mutableStateOf(false)

    // Banana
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
                PotholeApp(
                    repository = (application as PotholeApplication).reports,
                    hasLocationPermission = locationGranted,
                )
            }
        }
    }
}
