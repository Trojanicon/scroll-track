package com.scrolltrack.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.scrolltrack.R
import com.scrolltrack.designsystem.components.PhasePendingScreen
import com.scrolltrack.designsystem.components.ScrollTrackButton

@Composable
fun SettingsScreen(onOpenDiagnostics: () -> Unit) {
    PhasePendingScreen(
        title = stringResource(R.string.nav_settings),
        phase = 6,
        tag = "screen_settings",
    ) {
        ScrollTrackButton(
            text = stringResource(R.string.settings_open_diagnostics),
            onClick = onOpenDiagnostics,
        )
    }
}
