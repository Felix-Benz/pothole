package com.example.pothole.ui.explore

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.R
import com.example.pothole.data.Coordinates
import com.example.pothole.data.Report
import com.example.pothole.data.ReportStatus
import com.example.pothole.data.distanceMilesFrom
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.CardWhite
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme
import com.example.pothole.ui.theme.SoftGreen
import com.example.pothole.ui.theme.Teal

private enum class ExploreTab { Nearby, Yours }

data class NearbyReport(
    val issue: String,
    val street: String,
    val distanceMiles: Double,
    val status: ReportStatus,
    @param:DrawableRes val icon: Int = R.drawable.ic_warning,
    val id: String = "",
    val isYours: Boolean = false,
)

fun Report.toNearbyReport(from: Coordinates, currentUserId: String) = NearbyReport(
    issue = issueType,
    street = street,
    distanceMiles = distanceMilesFrom(from.latitude, from.longitude),
    status = status,
    icon = if (issueType == "Streetlight") R.drawable.ic_flag else R.drawable.ic_warning,
    id = id,
    isYours = reporterId == currentUserId,
)

private val sampleNearbyReports = listOf(
    NearbyReport("Pothole", "Over There Road", 2.0, ReportStatus.Confirmed, isYours = true),
    NearbyReport("Streetlight", "Fix It Avenue", 2.2, ReportStatus.Reported, R.drawable.ic_flag),
    NearbyReport("Curb", "Oak Street", 4.0, ReportStatus.Reported),
    NearbyReport("Pothole", "Park Lane", 4.1, ReportStatus.Reported),
    NearbyReport("Pothole", "Cedar Road", 4.3, ReportStatus.Reported),
    NearbyReport("Broken glass", "West Avenue", 4.7, ReportStatus.InRepair),
    NearbyReport("Traffic light", "North Road", 5.4, ReportStatus.Reported),
)

@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier,
    nearbyReports: List<NearbyReport> = sampleNearbyReports,
    yourReports: List<NearbyReport> = emptyList(),
    onReportClick: (NearbyReport) -> Unit = {},
    submittedReportId: String? = null,
) {
    var selectedTab by rememberSaveable { mutableStateOf(ExploreTab.Nearby) }
    val listState = rememberLazyListState()
    LaunchedEffect(submittedReportId) {
        if (submittedReportId != null) {
            selectedTab = ExploreTab.Yours
            listState.scrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 24.dp)
    ) {
        item {
            Column {
                Spacer(Modifier.height(48.dp))
                Text(
                    text = "YOUR NEIGHBORHOOD",
                    color = Teal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Reports near you.",
                    color = ForestGreen,
                    fontSize = 36.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "See what’s happening around you.",
                    color = MutedText,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(28.dp))
                TabToggle(
                    selectedTab = selectedTab,
                    nearbyReportCount = nearbyReports.size,
                    onSelect = { selectedTab = it },
                )
                Spacer(Modifier.height(24.dp))
            }
        }

        if (selectedTab == ExploreTab.Nearby) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Nearest to you",
                        color = ForestGreen,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "DISTANCE",
                        color = MutedText,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp,
                    )
                }
            }
            items(nearbyReports) { report ->
                ReportCard(
                    report = report,
                    onClick = { onReportClick(report) },
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }
        } else if (yourReports.isEmpty()) {
            item { NoReportsMessage() }
        } else {
            items(yourReports) { report ->
                ReportCard(
                    report = report,
                    onClick = { onReportClick(report) },
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun NoReportsMessage() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardWhite)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(SoftGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_place),
                contentDescription = null,
                tint = Teal,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "No reports yet",
            color = ForestGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Reports you submit will show up here.",
            color = MutedText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ReportCard(
    report: NearbyReport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardWhite)
                .clickable(onClick = onClick)
                .padding(12.dp)
                .padding(end = if (report.isYours) 16.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftGreen),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(report.icon),
                    contentDescription = null,
                    tint = Teal,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.issue,
                    color = ForestGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${report.street} · ${"%.1f".format(report.distanceMiles)} mi",
                    color = MutedText,
                    fontSize = 14.sp,
                )
                Text(
                    text = report.status.label,
                    color = Teal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MutedText,
            )
        }
        if (report.isYours) {
            Icon(
                painter = painterResource(R.drawable.ic_star_outline),
                contentDescription = "Your report",
                tint = Teal,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 10.dp)
                    .size(16.dp),
            )
        }
    }
}

@Composable
private fun TabToggle(
    selectedTab: ExploreTab,
    nearbyReportCount: Int,
    onSelect: (ExploreTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SoftGreen)
            .padding(4.dp)
            .selectableGroup()
    ) {
        ExploreTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) CardWhite else Color.Transparent)
                    .selectable(selected = selected, onClick = { onSelect(tab) }, role = Role.Tab),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (tab == ExploreTab.Nearby) "Nearby · $nearbyReportCount" else "Your reports",
                    color = if (selected) Teal else MutedText,
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ExploreScreenPreview() {
    PotholeTheme {
        ExploreScreen()
    }
}
