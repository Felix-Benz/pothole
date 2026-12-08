package com.example.pothole.data

import android.content.Context
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Starts from the bundled seed reports, then keeps every change in [file] so it survives restarts. */
class FileReportRepository(
    private val file: File,
    seedJson: () -> String,
    override val currentUserId: String = "me",
) : ReportRepository {

    private val reports = MutableStateFlow(parseReports(if (file.exists()) file.readText() else seedJson()))
    private val writeLock = Mutex()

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
            status = ReportStatus.Reported,
            confirmations = 0,
            confirmedBy = emptyList(),
            fixInProgressBy = emptyList(),
            resolvedBy = emptyList(),
        )
        updateAndSave { it + saved }
        return saved
    }

    override suspend fun confirm(id: String) {
        updateAndSave { list ->
            list.map { report ->
                when {
                    report.id != id -> report
                    currentUserId in report.confirmedBy && currentUserId in report.fixInProgressBy -> report
                    currentUserId in report.confirmedBy -> report.copy(
                        confirmations = (report.confirmations - 1).coerceAtLeast(0),
                        confirmedBy = report.confirmedBy - currentUserId,
                    ).withDerivedStatus()
                    report.canBeConfirmedBy(currentUserId) -> report.copy(
                        confirmations = report.confirmations + 1,
                        confirmedBy = report.confirmedBy + currentUserId,
                    ).withDerivedStatus()
                    else -> report
                }
            }
        }
    }

    override suspend fun toggleFixInProgress(id: String) {
        updateAndSave { list ->
            list.map { report ->
                if (report.id != id) {
                    report
                } else if (currentUserId in report.fixInProgressBy) {
                    report.copy(fixInProgressBy = report.fixInProgressBy - currentUserId).withDerivedStatus()
                } else {
                    val confirmsToo = report.canBeConfirmedBy(currentUserId)
                    report.copy(
                        fixInProgressBy = report.fixInProgressBy + currentUserId,
                        resolvedBy = report.resolvedBy - currentUserId,
                        confirmations = if (confirmsToo) report.confirmations + 1 else report.confirmations,
                        confirmedBy = if (confirmsToo) report.confirmedBy + currentUserId else report.confirmedBy,
                    ).withDerivedStatus()
                }
            }
        }
    }

    override suspend fun toggleResolved(id: String) {
        updateAndSave { list ->
            list.map { report ->
                if (report.id != id) {
                    report
                } else if (currentUserId in report.resolvedBy) {
                    report.copy(resolvedBy = report.resolvedBy - currentUserId).withDerivedStatus()
                } else {
                    report.copy(
                        resolvedBy = report.resolvedBy + currentUserId,
                        fixInProgressBy = report.fixInProgressBy - currentUserId,
                    ).withDerivedStatus()
                }
            }
        }
    }

    // Publish only after writing succeeds, so a failed save never appears as a submitted report.
    private suspend fun updateAndSave(transform: (List<Report>) -> List<Report>) = writeLock.withLock {
        val updated = transform(reports.value)
        withContext(Dispatchers.IO) { file.writeText(updated.toJson()) }
        reports.value = updated
    }

    companion object {
        private const val FILE_NAME = "reports.json"

        fun create(context: Context) = FileReportRepository(
            file = File(context.filesDir, FILE_NAME),
            seedJson = { context.assets.open(FILE_NAME).bufferedReader().use { it.readText() } },
        )
    }
}

internal fun parseReports(json: String): List<Report> {
    val array = JSONArray(json)
    return List(array.length()) { i ->
        val o = array.getJSONObject(i)
        Report(
            id = o.getString("id"),
            reporterId = o.optString("reporterId"),
            issueType = o.getString("issueType"),
            description = o.optString("description"),
            latitude = o.getDouble("latitude"),
            longitude = o.getDouble("longitude"),
            street = o.optString("street"),
            createdAt = o.optLong("createdAt"),
            confirmations = o.optInt("confirmations"),
            confirmedBy = o.optJSONArray("confirmedBy").toStringList(),
            fixInProgressBy = o.optJSONArray("fixInProgressBy").toStringList(),
            resolvedBy = o.optJSONArray("resolvedBy").toStringList(),
            photoUrl = if (o.isNull("photoUrl")) null else o.getString("photoUrl"),
        ).withoutOverlappingVotes().withDerivedStatus()
    }
}

internal fun List<Report>.toJson(): String = JSONArray(
    map {
        JSONObject()
            .put("id", it.id)
            .put("reporterId", it.reporterId)
            .put("issueType", it.issueType)
            .put("description", it.description)
            .put("latitude", it.latitude)
            .put("longitude", it.longitude)
            .put("street", it.street)
            .put("status", it.status.name)
            .put("createdAt", it.createdAt)
            .put("confirmations", it.confirmations)
            .put("confirmedBy", JSONArray(it.confirmedBy))
            .put("fixInProgressBy", JSONArray(it.fixInProgressBy))
            .put("resolvedBy", JSONArray(it.resolvedBy))
            .put("photoUrl", it.photoUrl)
    },
).toString(2)

private fun JSONArray?.toStringList(): List<String> =
    if (this == null) emptyList() else List(length()) { getString(it) }
