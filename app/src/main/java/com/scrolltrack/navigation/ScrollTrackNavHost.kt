package com.scrolltrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.scrolltrack.ui.achievements.AchievementsScreen
import com.scrolltrack.ui.analytics.AnalyticsScreen
import com.scrolltrack.ui.dashboard.DashboardScreen
import com.scrolltrack.ui.goals.GoalsScreen
import com.scrolltrack.ui.settings.SettingsScreen
import com.scrolltrack.ui.settings.TrackingDiagnosticsScreen

@Composable
fun ScrollTrackNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Destination.Dashboard.route,
        modifier = modifier,
    ) {
        composable(Destination.Dashboard.route) { DashboardScreen() }
        composable(Destination.Analytics.route) { AnalyticsScreen() }
        composable(Destination.Goals.route) { GoalsScreen() }
        composable(Destination.Achievements.route) { AchievementsScreen() }
        composable(Destination.Settings.route) {
            SettingsScreen(onOpenDiagnostics = { navController.navigate(DIAGNOSTICS_ROUTE) })
        }
        composable(DIAGNOSTICS_ROUTE) { TrackingDiagnosticsScreen() }
    }
}
