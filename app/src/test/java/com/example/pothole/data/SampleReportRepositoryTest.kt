package com.example.pothole.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleReportRepositoryTest {
    private val lat = 39.68
    private val lon = -75.75
    private val repository = SampleReportRepository(lat, lon)

    @Test
    fun nearbyReportsAreSortedWithPrototypeDistances() = runBlocking {
        val distances = repository.nearbyReports(lat, lon).first().map { it.distanceMilesFrom(lat, lon) }
        val expected = listOf(2.0, 2.2, 4.0, 4.1, 4.3, 4.7, 5.4)
        expected.zip(distances).forEach { (want, got) -> assertEquals(want, got, 0.05) }
    }

    @Test
    fun submittedReportShowsUpInMyReports() = runBlocking {
        assertTrue(repository.myReports().first().isEmpty())
        val saved = repository.submit(Report(issueType = "Pothole", latitude = lat, longitude = lon))
        assertEquals(listOf(saved), repository.myReports().first())
        assertEquals(8, repository.nearbyReports(lat, lon).first().size)
    }

    @Test
    fun confirmAddsOne() = runBlocking {
        repository.confirm("1")
        assertEquals(13, repository.report("1").first()?.confirmations)
    }
}
