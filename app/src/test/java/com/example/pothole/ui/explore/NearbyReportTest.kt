package com.example.pothole.ui.explore

import com.example.pothole.data.Coordinates
import com.example.pothole.data.Report
import com.example.pothole.data.ReportStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NearbyReportTest {
    @Test
    fun cardKeepsCurrentStatusAndMarksTheReportersOwnReport() {
        val report = Report(
            id = "2",
            reporterId = "me",
            issueType = "Broken glass",
            street = "West Avenue",
            status = ReportStatus.Reported,
            confirmations = 3,
            fixInProgressBy = listOf("neighbor"),
        )

        val yours = report.toNearbyReport(Coordinates(0.0, 0.0), currentUserId = "me")
        assertEquals(ReportStatus.Reported, yours.status)
        assertEquals("Broken glass", yours.issue)
        assertTrue(yours.isYours)

        val theirs = report.toNearbyReport(Coordinates(0.0, 0.0), currentUserId = "neighbor")
        assertFalse(theirs.isYours)
    }
}
