package com.example.pothole.data

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Votes required before a report can move to confirmed, under repair, or resolved. */
const val COMMUNITY_STATUS_THRESHOLD = 10

enum class ReportStatus(val label: String) {
    Reported("Reported"),
    Confirmed("Confirmed report"),
    InRepair("Under repair"),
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
    val status: ReportStatus = ReportStatus.Reported,
    val createdAt: Long = 0L,
    val confirmations: Int = 0,
    val confirmedBy: List<String> = emptyList(),
    val fixInProgressBy: List<String> = emptyList(),
    val resolvedBy: List<String> = emptyList(),
    val photoUrl: String? = null,
)

/** A neighbor has at most one confirmation on a report, and can remove it. The person who filed it cannot confirm it. */
fun Report.canBeConfirmedBy(userId: String): Boolean =
    reporterId != userId && userId !in confirmedBy

/**
 * A new report stays reported until [COMMUNITY_STATUS_THRESHOLD] neighbors confirm it.
 * The same number of repair votes moves it to under repair, and that many resolved votes
 * marks it resolved. A later stage wins when more than one applies.
 */
fun Report.derivedStatus(): ReportStatus = when {
    resolvedBy.size >= COMMUNITY_STATUS_THRESHOLD -> ReportStatus.Resolved
    fixInProgressBy.size >= COMMUNITY_STATUS_THRESHOLD -> ReportStatus.InRepair
    confirmations >= COMMUNITY_STATUS_THRESHOLD -> ReportStatus.Confirmed
    else -> ReportStatus.Reported
}

fun Report.withDerivedStatus(): Report {
    val derived = derivedStatus()
    return if (status == derived) this else copy(status = derived)
}

/** A stage neighbors have voted for, before enough votes change the report status. */
fun Report.reviewsInProgress(): List<String> = listOfNotNull(
    "Confirmed report under review".takeIf {
        confirmations in 1 until COMMUNITY_STATUS_THRESHOLD
    },
    "Repair in progress under review".takeIf {
        fixInProgressBy.size in 1 until COMMUNITY_STATUS_THRESHOLD
    },
    "Resolved under review".takeIf {
        resolvedBy.size in 1 until COMMUNITY_STATUS_THRESHOLD
    },
)

/** One neighbor can support fix-in-progress or resolved, not both. Resolved is kept when both were stored. */
fun Report.withoutOverlappingVotes(): Report {
    val resolved = resolvedBy.toSet()
    val fixVotes = fixInProgressBy.filter { it !in resolved }
    return if (fixVotes.size == fixInProgressBy.size) this else copy(fixInProgressBy = fixVotes)
}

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
