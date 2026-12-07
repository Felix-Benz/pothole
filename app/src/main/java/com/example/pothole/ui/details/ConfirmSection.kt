package com.example.pothole.ui.details

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.pothole.ui.theme.PotholeTheme

@Composable
fun ConfirmSection(confirmations: Int, onConfirm: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text("Confirmations: $confirmations")
        Button(onClick = onConfirm) {
            Text("Confirm it's still there")
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ConfirmSectionPreview() {
    PotholeTheme {
        ConfirmSection(confirmations = 12, onConfirm = {})
    }
}
