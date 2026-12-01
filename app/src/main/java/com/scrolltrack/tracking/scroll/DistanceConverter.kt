package com.scrolltrack.tracking.scroll

object DistanceConverter {
    private const val METERS_PER_INCH = 0.0254

    fun pixelsToMeters(pixels: Int, dpi: Float, calibration: Double = 1.0): Double =
        pixelsToMeters(pixels.toLong(), dpi, calibration)

    fun pixelsToMeters(pixels: Long, dpi: Float, calibration: Double = 1.0): Double {
        if (pixels <= 0L || dpi <= 0f) return 0.0
        return pixels / dpi.toDouble() * METERS_PER_INCH * calibration
    }
}
