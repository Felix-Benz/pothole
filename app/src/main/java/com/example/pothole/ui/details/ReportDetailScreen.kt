package com.example.pothole.ui.details

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.R
import com.example.pothole.data.CampusCoordinates
import com.example.pothole.data.Coordinates
import com.example.pothole.data.Report
import com.example.pothole.data.ReportStatus
import com.example.pothole.data.canBeConfirmedBy
import com.example.pothole.data.distanceMilesFrom
import com.example.pothole.ui.components.BackTopBar
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.CardWhite
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.MapBackground
import com.example.pothole.ui.theme.MapBlock
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme
import com.example.pothole.ui.theme.Teal

@Composable
fun ReportDetailScreen(
    report: Report?,
    currentUserId: String,
    userLocation: Coordinates,
    onBackClick: () -> Unit,
    onConfirm: () -> Unit,
    onFixInProgress: () -> Unit,
    onResolved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackTopBar(title = "Report details", onBackClick = onBackClick)
        if (report != null) {
            val isOwnReport = report.reporterId == currentUserId
            val hasConfirmed = currentUserId in report.confirmedBy
            val hasVotedRepair = currentUserId in report.fixInProgressBy
            val hasVotedResolved = currentUserId in report.resolvedBy
            Spacer(Modifier.height(16.dp))
            ReportStatusSection(report.status)
            Spacer(Modifier.height(16.dp))
            ReportDetailHeader(report)
            Spacer(Modifier.height(18.dp))
            ReportLocationMap(
                milesAway = report.distanceMilesFrom(userLocation.latitude, userLocation.longitude),
            )
            if (report.description.isNotBlank()) {
                Spacer(Modifier.height(26.dp))
                Text(
                    text = "About this issue",
                    color = ForestGreen,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = report.description,
                    color = MutedText,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                )
            }
            reportedOnLabel(report.createdAt)?.let { reportedOn ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = reportedOn,
                    color = MutedText,
                    fontSize = 11.sp,
                )
            }
            Spacer(Modifier.height(18.dp))
            ReportTrackingCard(
                report.status,
                report.confirmations,
                isOwnReport,
                hasConfirmed,
                hasVotedRepair,
                hasVotedResolved,
            )
            Spacer(Modifier.height(22.dp))
            ConfirmSection(
                confirmations = report.confirmations,
                canConfirm = report.canBeConfirmedBy(currentUserId),
                hasConfirmed = hasConfirmed,
                hasVotedFixInProgress = hasVotedRepair,
                hasVotedResolved = hasVotedResolved,
                isOwnReport = isOwnReport,
                onSeeThisToo = onConfirm,
                onFixInProgress = onFixInProgress,
                onResolved = onResolved,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ReportTrackingCard(
    status: ReportStatus,
    confirmations: Int,
    isOwnReport: Boolean,
    hasConfirmed: Boolean,
    hasVotedRepair: Boolean,
    hasVotedResolved: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(CardWhite)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_check_stroke),
            contentDescription = null,
            tint = Teal,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = trackingTitle(status, confirmations, hasVotedRepair, hasVotedResolved),
                color = ForestGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = trackingSubtitle(status, confirmations, isOwnReport, hasConfirmed, hasVotedRepair, hasVotedResolved),
                color = MutedText,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun ReportLocationMap(milesAway: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(171.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MapBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val road = 14.dp.toPx()
            val gap = 9.dp.toPx()
            val corner = CornerRadius(9.dp.toPx())
            val road1X = size.width * 0.286f
            val road2X = size.width * 0.637f
            val roadY = size.height * 0.386f
            val columns = listOf(0f to road1X, road1X + road to road2X, road2X + road to size.width)
            val rows = listOf(0f to roadY, roadY + road to size.height)

            drawRect(CardWhite, Offset(road1X, 0f), Size(road, size.height))
            drawRect(CardWhite, Offset(road2X, 0f), Size(road, size.height))
            drawRect(CardWhite, Offset(0f, roadY), Size(size.width, road))

            for ((left, right) in columns) {
                for ((top, bottom) in rows) {
                    drawRoundRect(
                        color = MapBlock,
                        topLeft = Offset(left + gap, top + gap),
                        size = Size((right - left - 2 * gap).coerceAtLeast(0f), (bottom - top - 2 * gap).coerceAtLeast(0f)),
                        cornerRadius = corner,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 50.dp)
                .size(42.dp)
                .clip(CircleShape)
                .background(Teal),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_place),
                contentDescription = null,
                tint = CardWhite,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = "${"%.1f".format(milesAway)} miles away",
            color = ForestGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 15.dp, bottom = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CardWhite)
                .padding(horizontal = 11.dp, vertical = 5.dp),
        )
    }
}

internal val previewReport = Report(
    id = "1",
    issueType = "Pothole",
    description = "Pothole in the middle of the street.\nPlease approach with care.",
    street = "Over There Road",
    latitude = 39.7051,
    longitude = -75.73117,
    status = ReportStatus.Confirmed,
    confirmations = 12,
    createdAt = 1_792_756_800_000,
)

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReportDetailScreenPreview() {
    PotholeTheme {
        ReportDetailScreen(
            report = previewReport,
            currentUserId = "me",
            userLocation = CampusCoordinates,
            onBackClick = {},
            onConfirm = {},
            onFixInProgress = {},
            onResolved = {},
        )
    }
}
