package com.scrolltrack.designsystem.components

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.scrolltrack.designsystem.theme.ScrollTrackTheme

@Composable
fun ScrollTrackSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollTrackTheme.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onSecondary,
            checkedTrackColor = colors.secondary,
            checkedBorderColor = colors.secondary,
            uncheckedThumbColor = colors.textSecondary,
            uncheckedTrackColor = colors.surfaceElevated,
            uncheckedBorderColor = colors.outline,
        ),
    )
}
