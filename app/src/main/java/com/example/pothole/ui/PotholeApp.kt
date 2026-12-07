package com.example.pothole.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pothole.ui.explore.ExploreScreen
import com.example.pothole.ui.home.HomeScreen
import com.example.pothole.ui.navigation.PlaceholderScreen
import com.example.pothole.ui.navigation.PotholeBottomBar
import com.example.pothole.ui.navigation.TopLevelDestination
import com.example.pothole.ui.reporting.ReportScreen
import com.example.pothole.ui.theme.Background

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
fun PotholeApp(hasLocationPermission: Boolean = false) {
    val navController = rememberNavController()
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
                    onReportClick = { navController.navigateToTab(TopLevelDestination.Report) },
                    onViewAllClick = { navController.navigateToTab(TopLevelDestination.Explore) },
                    onMapClick = { navController.navigateToTab(TopLevelDestination.Explore) },
                    onProfileClick = { navController.navigateToTab(TopLevelDestination.Profile) },
                )
            }
            // TODO: Swap in the real screens as they're merged (see the steps above).
            composable(TopLevelDestination.Explore.route) { ExploreScreen() }
            composable(TopLevelDestination.Report.route) {
                ReportScreen(
                    onBackClick = { navController.navigateToTab(TopLevelDestination.Home) },
                    hasLocationPermission = hasLocationPermission,
                )
            }
            composable(TopLevelDestination.Profile.route) { PlaceholderScreen(title = "Profile") }
        }
    }
}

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
