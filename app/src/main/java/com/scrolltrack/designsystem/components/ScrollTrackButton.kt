package com.scrolltrack.designsystem.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.scrolltrack.designsystem.theme.ScrollTrackTheme

@Composable
fun ScrollTrackButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val colors = ScrollTrackTheme.colors
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = ScrollTrackTheme.spacing.minTouchTarget),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (destructive) colors.error else colors.primary,
            contentColor = if (destructive) colors.onError else colors.onPrimary,
            disabledContainerColor = colors.surfaceElevated,
            disabledContentColor = colors.disabled,
        ),
    ) {
        Text(text)
    }
}
