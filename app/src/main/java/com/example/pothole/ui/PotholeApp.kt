package com.example.pothole.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pothole.data.CampusCoordinates
import com.example.pothole.data.Coordinates
import com.example.pothole.data.ReportRepository
import com.example.pothole.ui.details.ReportDetailScreen
import com.example.pothole.ui.explore.ExploreScreen
import com.example.pothole.ui.explore.toNearbyReport
import com.example.pothole.ui.home.HomeScreen
import com.example.pothole.ui.navigation.PlaceholderScreen
import com.example.pothole.ui.navigation.PotholeBottomBar
import com.example.pothole.ui.navigation.TopLevelDestination
import com.example.pothole.ui.reporting.ReportScreen
import com.example.pothole.ui.reporting.ReportSuccessScreen
import com.example.pothole.ui.reporting.fetchCurrentLocation
import com.example.pothole.ui.reporting.newReport
import com.example.pothole.ui.theme.Background
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

/**
 * Owns navigation, shared report lists, and submission state. Screens send callbacks here;
 * the repository persists changes and its flows refresh Home and Explore automatically.
 * This scaffold supplies content padding and the bottom bar for the main tabs.
 */
@Composable
fun PotholeApp(repository: ReportRepository, hasLocationPermission: Boolean = false) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }
    var submissionError by remember { mutableStateOf<String?>(null) }
    var submittedReportId by rememberSaveable { mutableStateOf<String?>(null) }

    var userLocation by remember { mutableStateOf(CampusCoordinates) }
    LaunchedEffect(hasLocationPermission) {
        fetchCurrentLocation(context) { location ->
            if (location != null) userLocation = Coordinates(location.latitude, location.longitude)
        }
    }
    val nearbyReports by remember(userLocation) {
        repository.nearbyReports(userLocation.latitude, userLocation.longitude)
    }.collectAsState(initial = emptyList())
    val myReports by remember { repository.myReports() }.collectAsState(initial = emptyList())
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination

    // hierarchy also matches screens nested under a tab later (e.g. Report details under Explore).
    val selectedTab = TopLevelDestination.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Background,
        bottomBar = {
            if (currentDestination?.route != "report-success") {
                PotholeBottomBar(
                    selected = selectedTab,
                    onSelect = { navController.navigateToTab(it) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelDestination.Home.route) {
                HomeScreen(
                    nearbyReportCount = nearbyReports.size,
                    onReportClick = { navController.navigateToTab(TopLevelDestination.Report) },
                    onViewAllClick = { navController.navigateToTab(TopLevelDestination.Explore) },
                    onMapClick = { navController.navigateToTab(TopLevelDestination.Explore) },
                    onProfileClick = { navController.navigateToTab(TopLevelDestination.Profile) },
                )
            }
            navigation(startDestination = EXPLORE_LIST_ROUTE, route = TopLevelDestination.Explore.route) {
                composable(EXPLORE_LIST_ROUTE) {
                    ExploreScreen(
                        nearbyReports = nearbyReports.map { it.toNearbyReport(userLocation, repository.currentUserId) },
                        yourReports = myReports.sortedByDescending { it.createdAt }.map {
                            it.toNearbyReport(userLocation, repository.currentUserId)
                        },
                        onReportClick = { navController.navigate("$REPORT_DETAIL_PREFIX${it.id}") },
                        submittedReportId = submittedReportId,
                    )
                }
                composable("$REPORT_DETAIL_PREFIX{id}") { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    val report by remember(id) { repository.report(id) }.collectAsState(initial = null)
                    ReportDetailScreen(
                        report = report,
                        currentUserId = repository.currentUserId,
                        userLocation = userLocation,
                        onBackClick = { navController.popBackStack() },
                        onConfirm = { scope.launch { repository.confirm(id) } },
                        onFixInProgress = { scope.launch { repository.toggleFixInProgress(id) } },
                        onResolved = { scope.launch { repository.toggleResolved(id) } },
                    )
                }
            }
            composable(TopLevelDestination.Report.route) {
                ReportScreen(
                    onBackClick = { navController.navigateToTab(TopLevelDestination.Home) },
                    hasLocationPermission = hasLocationPermission,
                    isSubmitting = isSubmitting,
                    submissionError = submissionError,
                    onSubmit = { issueType, location ->
                        if (issueType.isBlank()) {
                            submissionError = "Please enter an issue type."
                        } else if (!isSubmitting) {
                            isSubmitting = true
                            submissionError = null
                            scope.launch {
                                try {
                                    val saved = repository.submit(newReport(issueType, location, userLocation))
                                    submittedReportId = saved.id
                                    navController.navigate("report-success") {
                                        popUpTo(TopLevelDestination.Report.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    submissionError = "Couldn't save your report. Please try again."
                                } finally {
                                    isSubmitting = false
                                }
                            }
                        }
                    },
                )
            }
            composable("report-success") {
                ReportSuccessScreen(
                    onViewReport = { navController.leaveConfirmation(TopLevelDestination.Explore) },
                    onBackToHome = { navController.leaveConfirmation(TopLevelDestination.Home) },
                )
            }
            composable(TopLevelDestination.Profile.route) { PlaceholderScreen(title = "Profile") }
        }
    }
}

/** Leave the completed form behind rather than restoring it on the next report. */
private fun NavHostController.leaveConfirmation(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
        restoreState = true
    }
}

private const val EXPLORE_LIST_ROUTE = "explore/list"
private const val REPORT_DETAIL_PREFIX = "explore/report/"

/**
 * Standard tab switching: keep only one copy of each tab on the back stack, and save /
 * restore each tab's state (scroll position etc.) when switching away and back.
 * Pressing back from any tab returns to Home before leaving the app.
 */
private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
