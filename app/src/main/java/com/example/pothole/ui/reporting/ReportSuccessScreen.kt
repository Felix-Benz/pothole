package com.example.pothole.ui.reporting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.R
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.CardWhite
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.Lime
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme
import com.example.pothole.ui.theme.SoftGreen
import com.example.pothole.ui.theme.Teal
import kotlin.math.cos
import kotlin.math.sin

/**
 * Screen displayed immediately after a user successfully submits a pothole report.
 * Features success messaging, gamification/rewards card (+100 XP), and styled action buttons.
 */
@Composable
fun ReportSuccessScreen(
    onViewReport: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top status label
        Text(
            text = "REPORT SUBMITTED",
            color = Teal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start),
        )
        Spacer(Modifier.height(44.dp))

        // Success checkmark icon container in Lime
        Box(
            modifier = Modifier
                .size(112.dp)
                .background(Lime, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Teal,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(28.dp))

        // Congratulatory headline
        Text(
            text = "Good catch,\nneighbor!",
            color = ForestGreen,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))

        // Subtitle message
        Text(
            text = "Your report is in. Thanks for helping\nmake your neighborhood safer.",
            color = MutedText,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))

        // Gamification reward card
        PrototypeRewardCard()
        Spacer(Modifier.height(36.dp))

        // Primary confirmation action ("View your report")
        ConfirmationButton(
            text = "View your report",
            onClick = onViewReport,
            primary = true,
        )
        Spacer(Modifier.height(14.dp))

        // Secondary confirmation action ("Back to home")
        ConfirmationButton(
            text = "Back to home",
            onClick = onBackToHome,
            primary = false,
        )
    }
}

/**
 * Reward card component displaying earned XP and neighborhood rank.
 */
@Composable
private fun PrototypeRewardCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ForestGreen, RoundedCornerShape(24.dp))
            .padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // XP Earned badge
            Text(
                text = "+100 XP EARNED",
                color = ForestGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(Lime, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            // Drawn Star icon using Canvas
            Canvas(modifier = Modifier.size(30.dp)) {
                val star = Path()
                repeat(10) { point ->
                    val angle = Math.PI * point / 5 - Math.PI / 2
                    val radius = size.minDimension * if (point % 2 == 0) 0.48f else 0.23f
                    val x = center.x + cos(angle).toFloat() * radius
                    val y = center.y + sin(angle).toFloat() * radius
                    if (point == 0) star.moveTo(x, y) else star.lineTo(x, y)
                }
                star.close()
                drawPath(star, Lime, style = Stroke(2.dp.toPx()))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Level 3 unlocked",
            color = CardWhite,
            fontSize = 25.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Neighborhood champion",
            color = SoftGreen,
            fontSize = 15.sp,
        )
        Spacer(Modifier.height(12.dp))
    }
}

/**
 * Reusable styled confirmation button for success actions.
 * Primary buttons use a vibrant Lime background with Forest Green text/icon;
 * secondary buttons use a solid Forest Green background with Card White text and Lime icon.
 */
@Composable
private fun ConfirmationButton(text: String, onClick: () -> Unit, primary: Boolean) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Lime else ForestGreen,
            contentColor = if (primary) ForestGreen else CardWhite,
        ),
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = if (primary) ForestGreen else Lime,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReportSuccessScreenPreview() {
    PotholeTheme {
        ReportSuccessScreen(onViewReport = {}, onBackToHome = {})
    }
}
