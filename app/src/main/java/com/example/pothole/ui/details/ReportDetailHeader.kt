package com.example.pothole.ui.details

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.pothole.data.Report
import com.example.pothole.ui.theme.PotholeTheme

@Composable
fun ReportDetailHeader(report: Report, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(report.issueType, style = MaterialTheme.typography.headlineMedium)
        Text(report.street)
        if (report.description.isNotBlank()) Text(report.description)
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ReportDetailHeaderPreview() {
    PotholeTheme {
        ReportDetailHeader(previewReport)
    }
}
