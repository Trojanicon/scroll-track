package com.scrolltrack.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.scrolltrack.R
import com.scrolltrack.designsystem.components.ScrollTrackIcons

const val DIAGNOSTICS_ROUTE = "diagnostics"

sealed class Destination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    data object Dashboard : Destination("dashboard", R.string.nav_dashboard, Icons.Filled.Home)
    data object Analytics : Destination("analytics", R.string.nav_analytics, ScrollTrackIcons.Analytics)
    data object Goals : Destination("goals", R.string.nav_goals, Icons.Filled.CheckCircle)
    data object Achievements : Destination("achievements", R.string.nav_achievements, Icons.Filled.Star)
    data object Settings : Destination("settings", R.string.nav_settings, Icons.Filled.Settings)

    companion object {
        val topLevel: List<Destination>
            get() = listOf(Dashboard, Analytics, Goals, Achievements, Settings)
    }
}
