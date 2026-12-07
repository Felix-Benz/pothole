package com.example.pothole.data

import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
        assertEquals(13, repository().report("1").first()?.confirmations)
    }
}
