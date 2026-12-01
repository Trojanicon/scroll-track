package com.scrolltrack.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object ScrollTrackIcons {
    val Analytics: ImageVector by lazy {
        ImageVector.Builder(
            name = "Analytics",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(5f, 9f)
            lineTo(8f, 9f)
            lineTo(8f, 19f)
            lineTo(5f, 19f)
            close()
            moveTo(10.5f, 5f)
            lineTo(13.5f, 5f)
            lineTo(13.5f, 19f)
            lineTo(10.5f, 19f)
            close()
            moveTo(16f, 13f)
            lineTo(19f, 13f)
            lineTo(19f, 19f)
            lineTo(16f, 19f)
            close()
        }.build()
    }
}
