package com.example.pothole.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme

/**
 * Stand-in for a tab whose real screen hasn't been merged in yet.
 * See PotholeApp for how to swap in the real screen.
 */
@Composable
fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        Text(
            text = title,
            color = ForestGreen,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Coming soon.",
            color = MutedText,
            fontSize = 16.sp,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PlaceholderScreenPreview() {
    PotholeTheme {
        PlaceholderScreen(title = "Explore")
    }
}
