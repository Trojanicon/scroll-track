package com.scrolltrack.ui.achievements

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.scrolltrack.R
import com.scrolltrack.designsystem.components.PhasePendingScreen

@Composable
fun AchievementsScreen() {
    PhasePendingScreen(
        title = stringResource(R.string.nav_achievements),
        phase = 9,
        tag = "screen_achievements",
    )
}
