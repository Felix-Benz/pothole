package com.example.pothole.ui.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pothole.R
import com.example.pothole.ui.theme.CardWhite
import com.example.pothole.ui.theme.MutedText
import com.example.pothole.ui.theme.PotholeTheme
import com.example.pothole.ui.theme.SoftGreen
import com.example.pothole.ui.theme.Teal

/** The four tabs of the bottom navigation bar, in the order they appear. */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    @param:DrawableRes val icon: Int,
) {
    Home(route = "home", label = "Home", icon = R.drawable.ic_home),
    Explore(route = "explore", label = "Explore", icon = R.drawable.ic_place),
    Report(route = "report", label = "Report", icon = R.drawable.ic_add),
    Profile(route = "profile", label = "Profile", icon = R.drawable.ic_person),
}

/**
 * Bottom navigation bar from the Figma prototype: white bar with a thin divider on top.
 * The selected tab gets a soft green rounded background and Teal icon + label;
 * the others are muted gray.
 */
@Composable
fun PotholeBottomBar(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CardWhite)
    ) {
        HorizontalDivider(thickness = 1.dp, color = SoftGreen)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // Keeps the tabs above the gesture bar / system buttons (the app is edge-to-edge).
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TopLevelDestination.entries.forEach { destination ->
                BottomBarItem(
                    destination = destination,
                    selected = destination == selected,
                    onClick = { onSelect(destination) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    destination: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) Teal else MutedText

    Column(
        modifier = modifier
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) SoftGreen else Color.Transparent)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(destination.icon),
            // The label below already names the tab for screen readers.
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = destination.label,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun PotholeBottomBarPreview() {
    PotholeTheme {
        var selected by remember { mutableStateOf(TopLevelDestination.Home) }
        PotholeBottomBar(selected = selected, onSelect = { selected = it })
    }
}
