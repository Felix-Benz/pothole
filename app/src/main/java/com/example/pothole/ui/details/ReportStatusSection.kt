package com.example.pothole.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.data.ReportStatus
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.Lime
import com.example.pothole.ui.theme.PotholeTheme

@Composable
fun ReportStatusSection(status: ReportStatus, modifier: Modifier = Modifier) {
    Text(
        text = status.label,
        color = ForestGreen,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Lime)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ReportStatusSectionPreview() {
    PotholeTheme {
        ReportStatusSection(ReportStatus.Confirmed)
    }
}
