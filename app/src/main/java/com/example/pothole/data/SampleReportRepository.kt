package com.example.pothole.data

import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class SampleReportRepository(
    centerLatitude: Double,
    centerLongitude: Double,
    private val currentUserId: String = "sample-user",
) : ReportRepository {

    private val reports = MutableStateFlow(sampleReportsAround(centerLatitude, centerLongitude))

    override fun nearbyReports(latitude: Double, longitude: Double): Flow<List<Report>> =
        reports.map { list -> list.sortedBy { it.distanceMilesFrom(latitude, longitude) } }

    override fun myReports(): Flow<List<Report>> =
        reports.map { list -> list.filter { it.reporterId == currentUserId } }

    override fun report(id: String): Flow<Report?> =
        reports.map { list -> list.find { it.id == id } }

    override suspend fun submit(report: Report): Report {
        val saved = report.copy(
            id = UUID.randomUUID().toString(),
            reporterId = currentUserId,
            createdAt = System.currentTimeMillis(),
        )
        reports.update { it + saved }
        return saved
    }

    override suspend fun confirm(id: String) {
        reports.update { list ->
            list.map { if (it.id == id) it.copy(confirmations = it.confirmations + 1) else it }
        }
    }
}

private const val OCTOBER_23_2026 = 1_792_756_800_000L
private const val MILES_PER_DEGREE_LATITUDE = 69.0

private fun sampleReportsAround(latitude: Double, longitude: Double): List<Report> {
    fun report(
        id: String,
        issueType: String,
        street: String,
        miles: Double,
        bearingDegrees: Double,
        status: ReportStatus = ReportStatus.Active,
        description: String = "",
        confirmations: Int = 0,
    ): Report {
        val bearing = Math.toRadians(bearingDegrees)
        val milesPerDegreeLongitude = MILES_PER_DEGREE_LATITUDE * cos(Math.toRadians(latitude))
        return Report(
            id = id,
            reporterId = "neighbor-$id",
            issueType = issueType,
            description = description,
            latitude = latitude + miles * cos(bearing) / MILES_PER_DEGREE_LATITUDE,
            longitude = longitude + miles * sin(bearing) / milesPerDegreeLongitude,
            street = street,
            status = status,
            createdAt = OCTOBER_23_2026,
            confirmations = confirmations,
        )
    }

    return listOf(
        report(
            "1", "Pothole", "Over There Road", 2.0, 30.0,
            description = "Pothole in the middle of the street.\nPlease approach with care.",
            confirmations = 12,
        ),
        report("2", "Streetlight", "Fix It Avenue", 2.2, 120.0),
        report("3", "Curb", "Oak Street", 4.0, 200.0, ReportStatus.InReview),
        report("4", "Pothole", "Park Lane", 4.1, 280.0),
        report("5", "Pothole", "Cedar Road", 4.3, 340.0),
        report("6", "Broken glass", "West Avenue", 4.7, 260.0, ReportStatus.InReview),
        report("7", "Traffic light", "North Road", 5.4, 10.0),
    )
}
