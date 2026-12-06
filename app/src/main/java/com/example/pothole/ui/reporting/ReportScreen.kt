package com.example.pothole.ui.reporting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pothole.R
import com.example.pothole.ui.theme.PotholeTheme

@Composable
fun ReportScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    hasLocationPermission: Boolean = false,
    onSubmit: (issueType: String, location: String) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    var issueType by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }

    // Identifies user location if allowed
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission && location.isEmpty()) {
            fetchCurrentLocation(context) { result ->
                if (result != null && location.isEmpty()) {
                    location = "%.5f, %.5f".format(result.latitude, result.longitude)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        ReportTopBar(onBackClick = onBackClick)

        Spacer(Modifier.height(24.dp))
        Text(
            text = "What needs fixing?",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(Modifier.height(32.dp))
        FieldLabel()
        Spacer(Modifier.height(8.dp))
        ReportTextField(
            value = issueType,
            onValueChange = { issueType = it },
            iconRes = R.drawable.ic_warning,
        )

        Spacer(Modifier.height(20.dp))
        FieldLabel("Location")
        Spacer(Modifier.height(8.dp))
        ReportTextField(
            value = location,
            onValueChange = { location = it },
            placeholder = "Enter a location",
            iconRes = R.drawable.ic_place,
        )

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                onSubmit(issueType, location)
                issueType = ""
            },
            enabled = issueType.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("Submit report", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun FieldLabel(text: String = "Issue type") {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
    )
}

// Issue inputting field w/ hazard icon
@Composable
private fun ReportTextField(
    value: String,
    onValueChange: (String) -> Unit,
    iconRes: Int,
    placeholder: String = "Enter an issue",
) {
    val colors = MaterialTheme.colorScheme
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = colors.primary,
            )
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedPlaceholderColor = colors.onSurfaceVariant,
            unfocusedPlaceholderColor = colors.onSurfaceVariant,
            cursorColor = colors.primary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

// Back button to return to home screen
@Composable
private fun ReportTopBar(onBackClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_left),
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = "New report",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReportScreenPreview() {
    PotholeTheme {
        ReportScreen()
    }
}
