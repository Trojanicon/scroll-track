package com.scrolltrack.tracking.scroll

enum class MeasurementSource {
    ReportedDelta,
    PositionDifference,
}

sealed interface ScrollMeasurement {
    data class Measured(
        val horizontalPx: Int,
        val verticalPx: Int,
        val source: MeasurementSource,
    ) : ScrollMeasurement

    data class ExcludedJump(val pixels: Int) : ScrollMeasurement

    data object Unmeasured : ScrollMeasurement

    data object NoMovement : ScrollMeasurement
}
