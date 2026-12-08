package com.example.pothole.ui.details

import com.example.pothole.data.ReportStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReportTrackingTest {
    @Test
    fun receivedReportWaitsForCommunityReview() {
        assertEquals("Report received", trackingTitle(ReportStatus.Reported, confirmations = 0, hasVotedRepair = false, hasVotedResolved = false))
        assertEquals(
            "Waiting for community review",
            trackingSubtitle(ReportStatus.Reported, confirmations = 0, isOwnReport = false, hasConfirmed = false, hasVotedRepair = false, hasVotedResolved = false),
        )
    }

    @Test
    fun oneConfirmationChangesTheCardBeforeTheStatusPill() {
        assertEquals("Report confirmed", trackingTitle(ReportStatus.Reported, confirmations = 1, hasVotedRepair = false, hasVotedResolved = false))
        assertEquals(
            "Thank you for confirming this report.",
            trackingSubtitle(ReportStatus.Reported, confirmations = 1, isOwnReport = false, hasConfirmed = true, hasVotedRepair = false, hasVotedResolved = false),
        )
        assertEquals(
            "Your neighbors have confirmed this report.",
            trackingSubtitle(ReportStatus.Reported, confirmations = 1, isOwnReport = false, hasConfirmed = false, hasVotedRepair = false, hasVotedResolved = false),
        )
        assertEquals(
            "Your neighbors have verified your report.",
            trackingSubtitle(ReportStatus.Reported, confirmations = 1, isOwnReport = true, hasConfirmed = false, hasVotedRepair = false, hasVotedResolved = false),
        )
    }

    @Test
    fun confirmedReportKeepsTheSameCardCopy() {
        assertEquals("Report confirmed", trackingTitle(ReportStatus.Confirmed, confirmations = 10, hasVotedRepair = false, hasVotedResolved = false))
        assertEquals(
            "Thank you for confirming this report.",
            trackingSubtitle(ReportStatus.Confirmed, confirmations = 10, isOwnReport = false, hasConfirmed = true, hasVotedRepair = false, hasVotedResolved = false),
        )
    }

    @Test
    fun underRepairCopyDependsOnWhetherYouMarkedIt() {
        assertEquals("Under repair", trackingTitle(ReportStatus.InRepair, confirmations = 10, hasVotedRepair = true, hasVotedResolved = false))
        assertEquals(
            "Thank you for marking this as under repair.",
            trackingSubtitle(ReportStatus.InRepair, confirmations = 10, isOwnReport = false, hasConfirmed = true, hasVotedRepair = true, hasVotedResolved = false),
        )
        assertEquals(
            "This issue is under repair.",
            trackingSubtitle(ReportStatus.InRepair, confirmations = 10, isOwnReport = false, hasConfirmed = true, hasVotedRepair = false, hasVotedResolved = false),
        )
    }

    @Test
    fun yourRepairVoteChangesTheCardBeforeTenNeighbors() {
        assertEquals("Marked as under repair", trackingTitle(ReportStatus.Reported, confirmations = 0, hasVotedRepair = true, hasVotedResolved = false))
        assertEquals(
            "Waiting on neighbors to confirm",
            trackingSubtitle(ReportStatus.Reported, confirmations = 0, isOwnReport = true, hasConfirmed = false, hasVotedRepair = true, hasVotedResolved = false),
        )
        assertEquals(
            "Waiting on neighbors to confirm",
            trackingSubtitle(ReportStatus.Reported, confirmations = 1, isOwnReport = false, hasConfirmed = true, hasVotedRepair = true, hasVotedResolved = false),
        )
    }

    @Test
    fun resolvedCopyDependsOnWhetherYouMarkedIt() {
        assertEquals("Resolved", trackingTitle(ReportStatus.Resolved, confirmations = 10, hasVotedRepair = false, hasVotedResolved = true))
        assertEquals(
            "Thank you for marking this as resolved.",
            trackingSubtitle(ReportStatus.Resolved, confirmations = 10, isOwnReport = false, hasConfirmed = false, hasVotedRepair = false, hasVotedResolved = true),
        )
        assertEquals(
            "This issue is resolved.",
            trackingSubtitle(ReportStatus.Resolved, confirmations = 10, isOwnReport = true, hasConfirmed = false, hasVotedRepair = false, hasVotedResolved = false),
        )
    }

    @Test
    fun yourResolvedVoteChangesTheCardBeforeTenNeighbors() {
        assertEquals("Marked as resolved", trackingTitle(ReportStatus.Reported, confirmations = 0, hasVotedRepair = false, hasVotedResolved = true))
        assertEquals(
            "Waiting on neighbors to confirm",
            trackingSubtitle(ReportStatus.Reported, confirmations = 0, isOwnReport = true, hasConfirmed = false, hasVotedRepair = false, hasVotedResolved = true),
        )
        assertEquals(
            "Waiting on neighbors to confirm",
            trackingSubtitle(ReportStatus.Reported, confirmations = 1, isOwnReport = false, hasConfirmed = true, hasVotedRepair = false, hasVotedResolved = true),
        )
    }

    @Test
    fun seeThisTooLabelChangesAfterConfirming() {
        assertEquals("I see this too · 3", seeThisTooLabel(hasConfirmed = false, confirmations = 3))
        assertEquals("Confirmed • 4 • Tap to undo", seeThisTooLabel(hasConfirmed = true, confirmations = 4))
        assertEquals("Confirmed • 4", seeThisTooLabel(hasConfirmed = true, confirmations = 4, canUndo = false))
    }

    @Test
    fun missingReportDateIsOmitted() {
        assertNull(reportedOnLabel(0L))
    }
}
