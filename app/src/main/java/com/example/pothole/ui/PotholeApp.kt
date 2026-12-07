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
import com.example.pothole.ui.reporting.fetchCurrentLocation
import com.example.pothole.ui.reporting.newReport
import com.example.pothole.ui.theme.Background
import kotlinx.coroutines.launch

/**
 * App shell: the bottom navigation bar plus the screen for the selected tab.
 *
 * Connecting a teammate's screen to its tab:
 *  1. Merge their branch.
 *  2. In the NavHost below, replace that tab's PlaceholderScreen(...) with their screen,
 *     e.g. `composable(TopLevelDestination.Report.route) { ReportScreen() }`, and import it.
 *  3. Their screen should NOT have its own bottom bar or system-bar padding: this Scaffold
 *     already draws the bar and pads the content. It can just fill the space it's given.
 *  4. To jump to another tab from inside a screen (e.g. "Back to home"), give the screen a
 *     callback parameter like `onBackToHome: () -> Unit` and pass
 *     `{ navController.navigateToTab(TopLevelDestination.Home) }` here, the same way
 *     HomeScreen's buttons are wired up.
 */
@Composable
fun PotholeApp(repository: ReportRepository, hasLocationPermission: Boolean = false) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
            PotholeBottomBar(
                selected = selectedTab,
                onSelect = { navController.navigateToTab(it) },
            )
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
            // TODO: Swap in the real screens as they're merged (see the steps above).
            navigation(startDestination = EXPLORE_LIST_ROUTE, route = TopLevelDestination.Explore.route) {
                composable(EXPLORE_LIST_ROUTE) {
                    ExploreScreen(
                        nearbyReports = nearbyReports.map { it.toNearbyReport(userLocation) },
                        yourReports = myReports.sortedByDescending { it.createdAt }.map { it.toNearbyReport(userLocation) },
                        onReportClick = { navController.navigate("$REPORT_DETAIL_PREFIX${it.id}") },
                    )
                }
                composable("$REPORT_DETAIL_PREFIX{id}") { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    val report by remember(id) { repository.report(id) }.collectAsState(initial = null)
                    ReportDetailScreen(
                        report = report,
                        onBackClick = { navController.popBackStack() },
                        onConfirm = { scope.launch { repository.confirm(id) } },
                    )
                }
            }
            composable(TopLevelDestination.Report.route) {
                ReportScreen(
                    onBackClick = { navController.navigateToTab(TopLevelDestination.Home) },
                    hasLocationPermission = hasLocationPermission,
                    onSubmit = { issueType, location ->
                        scope.launch {
                            repository.submit(newReport(issueType, location, userLocation))
                            navController.navigateToTab(TopLevelDestination.Explore)
                        }
                    },
                )
            }
            composable(TopLevelDestination.Profile.route) { PlaceholderScreen(title = "Profile") }
        }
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
