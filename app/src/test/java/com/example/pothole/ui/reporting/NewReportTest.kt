package com.example.pothole.ui.reporting

import com.example.pothole.data.Coordinates
import com.example.pothole.data.ReportStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class NewReportTest {
    private val here = Coordinates(39.68, -75.75)

    @Test
    fun autoFilledCoordinatesAreUsed() {
        val report = newReport(" Pothole ", "39.70000, -75.73000", here)
        assertEquals("Pothole", report.issueType)
        assertEquals(ReportStatus.Reported, report.status)
        assertEquals("Near you", report.street)
        assertEquals(39.7, report.latitude, 0.0)
        assertEquals(-75.73, report.longitude, 0.0)
    }

    @Test
    fun typedAddressIsPlacedAtUserLocation() {
        val report = newReport("Curb", "Main Street", here)
        assertEquals("Main Street", report.street)
        assertEquals(here, Coordinates(report.latitude, report.longitude))
    }
}
