package com.scrolltrack.ui.analytics

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.scrolltrack.R
import com.scrolltrack.designsystem.components.PhasePendingScreen

@Composable
fun AnalyticsScreen() {
    PhasePendingScreen(
        title = stringResource(R.string.nav_analytics),
        phase = 6,
        tag = "screen_analytics",
    )
}
