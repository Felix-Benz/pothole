package com.example.pothole.ui.details

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.R
import com.example.pothole.ui.theme.Background
import com.example.pothole.ui.theme.CardWhite
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme
import com.example.pothole.ui.theme.SoftGreen
import com.example.pothole.ui.theme.Teal

@Composable
fun ConfirmSection(
    confirmations: Int,
    canConfirm: Boolean,
    hasConfirmed: Boolean,
    hasVotedFixInProgress: Boolean,
    hasVotedResolved: Boolean,
    isOwnReport: Boolean,
    onSeeThisToo: () -> Unit,
    onFixInProgress: () -> Unit,
    onResolved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        val canSeeThisToo = canConfirm || hasConfirmed
        val canUndoConfirmation = hasConfirmed && !hasVotedFixInProgress
        val confirmContent = when {
            !canSeeThisToo -> Teal.copy(alpha = 0.45f)
            hasConfirmed -> CardWhite
            else -> Teal
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (hasConfirmed && canSeeThisToo) Teal else SoftGreen)
                .border(1.dp, if (canSeeThisToo) Teal else Teal.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .clickable(enabled = canConfirm || canUndoConfirmation, onClick = onSeeThisToo)
                .padding(horizontal = 17.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_up),
                contentDescription = null,
                tint = confirmContent,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = seeThisTooLabel(hasConfirmed, confirmations, canUndo = canUndoConfirmation),
                color = confirmContent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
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

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VoteButton(
                text = "Repair In Progress",
                icon = R.drawable.ic_wrench,
                selected = hasVotedFixInProgress,
                onClick = onFixInProgress,
                modifier = Modifier.weight(1f),
            )
            VoteButton(
                text = "Resolved",
                icon = R.drawable.ic_check_mark,
                selected = hasVotedResolved,
                onClick = onResolved,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun VoteButton(
    text: String,
    @DrawableRes icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val contentColor = when {
        !enabled -> Teal.copy(alpha = 0.45f)
        selected -> CardWhite
        else -> Teal
    }
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected && enabled) Teal else SoftGreen)
            .border(1.dp, if (enabled) Teal else Teal.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ConfirmSectionPreview() {
    PotholeTheme {
        Column(
            Modifier
                .background(Background)
                .padding(24.dp),
        ) {
            ConfirmSection(
                confirmations = 12,
                canConfirm = true,
                hasConfirmed = false,
                hasVotedFixInProgress = false,
                hasVotedResolved = false,
                isOwnReport = false,
                onSeeThisToo = {},
                onFixInProgress = {},
                onResolved = {},
            )
        }
    }
}
