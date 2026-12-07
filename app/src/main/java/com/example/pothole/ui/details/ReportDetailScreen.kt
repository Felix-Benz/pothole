package com.example.pothole.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pothole.data.Report
import com.example.pothole.data.ReportStatus
import com.example.pothole.data.canBeConfirmedBy
import com.example.pothole.ui.components.BackTopBar
import com.example.pothole.ui.theme.PotholeTheme

@Composable
fun ReportDetailScreen(
    report: Report?,
    currentUserId: String,
    onBackClick: () -> Unit,
    onConfirm: () -> Unit,
    onUpdateStatus: (ReportStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        BackTopBar(title = "Report", onBackClick = onBackClick)
        if (report != null) {
            Spacer(Modifier.height(24.dp))
            ReportDetailHeader(report)
            Spacer(Modifier.height(24.dp))
            ReportStatusSection(report.status)
            Spacer(Modifier.height(24.dp))
            ConfirmSection(
                confirmations = report.confirmations,
                status = report.status,
                canConfirm = report.canBeConfirmedBy(currentUserId),
                hasConfirmed = currentUserId in report.confirmedBy,
                isOwnReport = report.reporterId == currentUserId,
                onSeeThisToo = onConfirm,
                onFixInProgress = { onUpdateStatus(ReportStatus.FixInProgress) },
                onResolved = { onUpdateStatus(ReportStatus.Resolved) },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

internal val previewReport = Report(
    id = "1",
    issueType = "Pothole",
    description = "Pothole in the middle of the street.\nPlease approach with care.",
    street = "Over There Road",
    status = ReportStatus.InReview,
    confirmations = 12,
)

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReportDetailScreenPreview() {
    PotholeTheme {
        ReportDetailScreen(
            report = previewReport,
            currentUserId = "me",
            onBackClick = {},
            onConfirm = {},
            onUpdateStatus = {},
        )
    }
}
