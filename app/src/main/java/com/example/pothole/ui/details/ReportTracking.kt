package com.example.pothole.ui.details

import com.example.pothole.data.ReportStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun trackingTitle(
    status: ReportStatus,
    confirmations: Int,
    hasVotedRepair: Boolean,
    hasVotedResolved: Boolean,
): String = when {
    status == ReportStatus.Resolved || hasVotedResolved -> "Resolved"
    status == ReportStatus.InRepair || hasVotedRepair -> "Under repair"
    confirmations > 0 -> "Report confirmed"
    else -> "Report received"
}

fun trackingSubtitle(
    status: ReportStatus,
    confirmations: Int,
    isOwnReport: Boolean,
    hasConfirmed: Boolean,
    hasVotedRepair: Boolean,
    hasVotedResolved: Boolean,
): String = when {
    hasVotedResolved -> "Thank you for marking this as resolved."
    status == ReportStatus.Resolved -> "This issue is resolved."
    hasVotedRepair -> "Thank you for marking this as under repair."
    status == ReportStatus.InRepair -> "This issue is under repair."
    confirmations > 0 -> when {
        isOwnReport -> "Your neighbors have verified your report."
        hasConfirmed -> "Thank you for confirming this report."
        else -> "Your neighbors have confirmed this report."
    }
    else -> "Waiting for community review"
}

fun seeThisTooLabel(hasConfirmed: Boolean, confirmations: Int): String =
    if (hasConfirmed) "Confirmed • $confirmations • Tap to undo" else "I see this too · $confirmations"

fun reportedOnLabel(createdAt: Long): String? {
    if (createdAt <= 0L) return null
    val formatted = SimpleDateFormat("MMMM d", Locale.getDefault()).format(Date(createdAt))
    return "Reported $formatted"
}
