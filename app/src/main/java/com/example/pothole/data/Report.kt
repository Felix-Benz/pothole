package com.example.pothole.data

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class ReportStatus(val label: String) {
    Active("Active"),
    InReview("In review"),
    Resolved("Resolved"),
}

data class Report(
    val id: String = "",
    val reporterId: String = "",
    val issueType: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val street: String = "",
    val status: ReportStatus = ReportStatus.Active,
    val createdAt: Long = 0L,
    val confirmations: Int = 0,
    val photoUrl: String? = null,
)

fun Report.distanceMilesFrom(latitude: Double, longitude: Double): Double {
    val dLat = Math.toRadians(this.latitude - latitude)
    val dLon = Math.toRadians(this.longitude - longitude)
    val a = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(latitude)) * cos(Math.toRadians(this.latitude)) * sin(dLon / 2).pow(2)
    return 2 * EARTH_RADIUS_MILES * asin(sqrt(a))
}

private const val EARTH_RADIUS_MILES = 3958.8

data class Coordinates(val latitude: Double, val longitude: Double)

/** Where the seed reports are placed; used when the phone's location isn't available. */
val CampusCoordinates = Coordinates(39.68, -75.75)
