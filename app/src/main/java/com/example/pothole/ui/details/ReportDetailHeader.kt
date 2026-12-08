package com.example.pothole.ui.details

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.pothole.data.Report
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme

@Composable
fun ReportDetailHeader(report: Report, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = report.issueType,
            color = ForestGreen,
            fontSize = 32.sp,
            lineHeight = 43.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = report.street,
            color = MutedText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ReportDetailHeaderPreview() {
    PotholeTheme {
        ReportDetailHeader(previewReport)
    }
}
