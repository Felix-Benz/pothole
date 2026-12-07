package com.example.pothole.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pothole.data.ReportStatus
import com.example.pothole.ui.theme.PotholeTheme

@Composable
fun ReportStatusSection(status: ReportStatus, modifier: Modifier = Modifier) {
    Text("Status: ${status.label}", modifier)
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ReportStatusSectionPreview() {
    PotholeTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            ReportStatus.entries.forEach { ReportStatusSection(it) }
        }
    }
}
