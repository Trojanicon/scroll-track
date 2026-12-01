package com.scrolltrack.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.scrolltrack.R
import com.scrolltrack.designsystem.components.PhasePendingScreen

@Composable
fun DashboardScreen() {
    PhasePendingScreen(
        title = stringResource(R.string.nav_dashboard),
        phase = 6,
        tag = "screen_dashboard",
    )
}
