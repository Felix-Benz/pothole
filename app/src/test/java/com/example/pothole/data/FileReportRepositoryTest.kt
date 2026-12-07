package com.example.pothole.data

import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileReportRepositoryTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val lat = 39.68
    private val lon = -75.75
    private val seed = File("src/main/assets/reports.json").readText()
    private val file by lazy { File(tmp.root, "reports.json") }

    private fun repository() = FileReportRepository(file, seedJson = { seed })

    @Test
    fun seedReportsAreSortedWithPrototypeDistances() = runBlocking {
        val distances = repository().nearbyReports(lat, lon).first().map { it.distanceMilesFrom(lat, lon) }
        val expected = listOf(2.0, 2.2, 4.0, 4.1, 4.3, 4.7, 5.4)
        assertEquals(expected.size, distances.size)
        expected.zip(distances).forEach { (want, got) -> assertEquals(want, got, 0.05) }
    }

    @Test
    fun submittedReportSurvivesRestart() = runBlocking {
        assertTrue(repository().myReports().first().isEmpty())
        val saved = repository().submit(Report(issueType = "Pothole", latitude = lat, longitude = lon))

        val reopened = repository()
        assertEquals(listOf(saved), reopened.myReports().first())
        assertEquals(8, reopened.nearbyReports(lat, lon).first().size)
    }

    @Test
    fun confirmSurvivesRestart() = runBlocking {
        repository().confirm("1")
        val saved = repository().report("1").first()
        assertEquals(13, saved?.confirmations)
        assertEquals(listOf("me"), saved?.confirmedBy)
    }

    @Test
    fun confirmingAgainRemovesTheConfirmation() = runBlocking {
        val repo = repository()
        repo.confirm("1")
        repo.confirm("1")
        val saved = repository().report("1").first()
        assertEquals(12, saved?.confirmations)
        assertTrue(saved!!.confirmedBy.isEmpty())
        assertTrue(saved.canBeConfirmedBy("me"))
    }

    @Test
    fun removedConfirmationCanBeAddedAgain() = runBlocking {
        val repo = repository()
        repo.confirm("1")
        repo.confirm("1")
        repo.confirm("1")
        val saved = repo.report("1").first()
        assertEquals(13, saved?.confirmations)
        assertEquals(listOf("me"), saved?.confirmedBy)
    }

    @Test
    fun userCannotConfirmOwnReport() = runBlocking {
        val repo = repository()
        val saved = repo.submit(Report(issueType = "Pothole", latitude = lat, longitude = lon))
        repo.confirm(saved.id)
        val reopened = repository().report(saved.id).first()
        assertEquals(0, reopened?.confirmations)
        assertTrue(reopened!!.confirmedBy.isEmpty())
        assertFalse(reopened.canBeConfirmedBy("me"))
    }

    @Test
    fun statusUpdateSurvivesRestart() = runBlocking {
        repository().updateStatus("1", ReportStatus.FixInProgress)
        assertEquals(ReportStatus.FixInProgress, repository().report("1").first()?.status)

        repository().updateStatus("1", ReportStatus.Resolved)
        val reopened = repository().report("1").first()
        assertEquals(ReportStatus.Resolved, reopened?.status)
        assertEquals(12, reopened?.confirmations)
    }

    @Test
    fun selectingTheCurrentStatusClearsIt() = runBlocking {
        val repo = repository()
        repo.updateStatus("1", ReportStatus.FixInProgress)
        repo.updateStatus("1", ReportStatus.FixInProgress)
        assertEquals(ReportStatus.Active, repository().report("1").first()?.status)

        repo.updateStatus("1", ReportStatus.Resolved)
        repo.updateStatus("1", ReportStatus.Resolved)
        val reopened = repository().report("1").first()
        assertEquals(ReportStatus.Active, reopened?.status)
        assertEquals(12, reopened?.confirmations)
    }

    @Test
    fun statusUpdateLeavesOtherReportsAlone() = runBlocking {
        repository().updateStatus("1", ReportStatus.Resolved)
        assertEquals(ReportStatus.Resolved, repository().report("1").first()?.status)
        assertEquals(ReportStatus.Active, repository().report("2").first()?.status)
        assertEquals(ReportStatus.InReview, repository().report("3").first()?.status)
    }
}
