package com.example.pothole.ui.home

import androidx.compose.foundation.Canvas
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
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.CardWhite
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.Lime
import com.example.pothole.ui.theme.MapBackground
import com.example.pothole.ui.theme.MapBlock
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme
import com.example.pothole.ui.theme.Teal

/**
 * Home tab (frame 1 of the Figma prototype).
 *
 * The click callbacks do nothing yet. They get connected to the other screens
 * once navigation is added, e.g. onReportClick -> "New report" screen.
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "User",
    nearbyReportCount: Int = 8,
    onReportClick: () -> Unit = {},
    onViewAllClick: () -> Unit = {},
    onMapClick: () -> Unit = {},
    onImpactClick: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        Text(
            text = "What’s happening,\n$userName?",
            color = ForestGreen,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(Modifier.height(32.dp))
        ReportCard(onReportClick = onReportClick)

        Spacer(Modifier.height(40.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Around your block",
                color = ForestGreen,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "View all",
                color = Teal,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onViewAllClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }

        Spacer(Modifier.height(16.dp))
        NeighborhoodMap(
            nearbyReportCount = nearbyReportCount,
            onClick = onMapClick,
        )

        Spacer(Modifier.height(20.dp))
        ImpactCard(onClick = onImpactClick)
        Spacer(Modifier.height(24.dp))
    }
}

/** Dark green card with the lime "Report an issue" button. */
@Composable
private fun ReportCard(onReportClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(ForestGreen)
            .padding(18.dp)
    ) {
        Text(
            text = "Fix your neighborhood,\nEarn rewards.",
            color = CardWhite,
            fontSize = 22.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Lime)
                .clickable(onClick = onReportClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "Report an issue",
                color = ForestGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                tint = ForestGreen,
            )
        }
    }
}

/** A drawn placeholder map (not a real map) with a pin and the nearby-report count. */
@Composable
private fun NeighborhoodMap(nearbyReportCount: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MapBackground)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val road = 14.dp.toPx()
            val gap = 9.dp.toPx()
            val corner = CornerRadius(8.dp.toPx())

            // Two vertical streets and one horizontal street split the map into 3 x 2 blocks.
            val road1X = size.width * 0.285f
            val road2X = size.width * 0.64f
            val roadY = size.height * 0.45f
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
                        size = Size(right - left - 2 * gap, bottom - top - 2 * gap),
                        cornerRadius = corner,
                    )
                }
            }
        }

        // Pin, centered over the horizontal street.
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(top = 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Teal),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_place),
                    contentDescription = null,
                    tint = CardWhite,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Text(
            text = "$nearbyReportCount nearby reports",
            color = ForestGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 10.dp)
                .width(140.dp)
                .clip(RoundedCornerShape(50))
                .background(CardWhite)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/** White "Small actions add up." card that leads to the profile/impact page. */
@Composable
private fun ImpactCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardWhite)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_star_outline),
            contentDescription = null,
            tint = Teal,
            modifier = Modifier.size(28.dp),
        )
        Spacer(Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Small actions add up.",
                color = ForestGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "See your community impact",
                color = MutedText,
                fontSize = 13.sp,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = Teal,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenPreview() {
    PotholeTheme {
        HomeScreen()
    }
}
