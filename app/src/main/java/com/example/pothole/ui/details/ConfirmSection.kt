package com.example.pothole.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.R
import com.example.pothole.data.ReportStatus
import com.example.pothole.ui.theme.CardWhite
import com.example.pothole.ui.theme.ForestGreen
import com.example.pothole.ui.theme.Lime
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme
import com.example.pothole.ui.theme.SoftGreen
import com.example.pothole.ui.theme.Teal

@Composable
fun ConfirmSection(
    confirmations: Int,
    status: ReportStatus,
    canConfirm: Boolean,
    hasConfirmed: Boolean,
    isOwnReport: Boolean,
    onSeeThisToo: () -> Unit,
    onFixInProgress: () -> Unit,
    onResolved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardWhite)
            .padding(20.dp)
    ) {
        Text(
            text = "Verify Issue",
            color = ForestGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "$confirmations confirmations by neighbors",
            color = MutedText,
            fontSize = 14.sp,
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onSeeThisToo,
            enabled = canConfirm || hasConfirmed,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hasConfirmed) SoftGreen else Lime,
                contentColor = ForestGreen,
                disabledContainerColor = if (hasConfirmed) SoftGreen else Lime.copy(alpha = 0.45f),
                disabledContentColor = ForestGreen.copy(alpha = if (hasConfirmed) 1f else 0.55f),
            ),
        ) {
            if (canConfirm || hasConfirmed) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = if (hasConfirmed) Teal else ForestGreen,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = "I see this too",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        if (isOwnReport) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "You can't confirm your own report",
                color = MutedText,
                fontSize = 14.sp,
            )
        }

        Spacer(Modifier.height(10.dp))

        StatusOptionButton(
            text = "Fix in progress",
            selected = status == ReportStatus.FixInProgress,
            onClick = onFixInProgress,
        )

        Spacer(Modifier.height(10.dp))

        StatusOptionButton(
            text = "Issue resolved",
            selected = status == ReportStatus.Resolved,
            onClick = onResolved,
        )
    }
}

@Composable
private fun StatusOptionButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (selected) Teal else SoftGreen),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) SoftGreen else CardWhite,
            contentColor = ForestGreen,
        ),
    ) {
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Teal,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ConfirmSectionPreview() {
    PotholeTheme {
        ConfirmSection(
            confirmations = 12,
            status = ReportStatus.FixInProgress,
            canConfirm = true,
            hasConfirmed = false,
            isOwnReport = false,
            onSeeThisToo = {},
            onFixInProgress = {},
            onResolved = {},
        )
    }
}
