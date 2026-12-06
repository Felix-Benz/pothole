package com.example.pothole.ui.reporting

import com.example.pothole.data.Coordinates
import com.example.pothole.data.Report

private val coordinatePattern = Regex("""\s*(-?\d+(?:\.\d+)?)\s*,\s*(-?\d+(?:\.\d+)?)\s*""")

/** Uses the typed coordinates if there are any; a typed address is placed at [userLocation]. */
fun newReport(issueType: String, location: String, userLocation: Coordinates): Report {
    val typed = coordinatePattern.matchEntire(location)?.destructured
        ?.let { (lat, lon) -> Coordinates(lat.toDouble(), lon.toDouble()) }
    val at = typed ?: userLocation
    return Report(
        issueType = issueType.trim(),
        street = if (typed != null || location.isBlank()) "Near you" else location.trim(),
        latitude = at.latitude,
        longitude = at.longitude,
    )
}
