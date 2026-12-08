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

/**
 * Main Activity for the Pothole application.
 * Responsible for initializing system-level UI (edge-to-edge), requesting runtime
 * location permissions, and setting up the root Jetpack Compose UI container.
 */
class MainActivity : ComponentActivity() {
    // State tracking whether location permissions are granted
    private var locationGranted by mutableStateOf(false)

    // Launcher to request runtime location permissions (fine and coarse)
    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            locationGranted = results.values.any { it }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check if location permission is already granted; request if not
        locationGranted = hasLocationPermission(this)
        if (!locationGranted && savedInstanceState == null) {
            locationPermissionRequest.launch(LocationPermissions)
        }

        // Set the root Compose content for the activity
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
