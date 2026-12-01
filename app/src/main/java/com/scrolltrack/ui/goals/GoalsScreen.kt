package com.scrolltrack.ui.goals

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.scrolltrack.R
import com.scrolltrack.designsystem.components.PhasePendingScreen

@Composable
fun GoalsScreen() {
    PhasePendingScreen(
        title = stringResource(R.string.nav_goals),
        phase = 8,
        tag = "screen_goals",
    )
}
