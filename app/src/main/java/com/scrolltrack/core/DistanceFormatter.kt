package com.scrolltrack.core

import java.util.Locale
import kotlin.math.roundToInt

object DistanceFormatter {
    fun format(meters: Double): String {
        if (meters < 1.0) return "0 m"
        if (meters < 10.0) return "about ${meters.roundToInt()} m"
        if (meters < 1000.0) return "about ${(meters / 10.0).roundToInt() * 10} m"
        return "about " + String.format(Locale.ROOT, "%.1f", meters / 1000.0) + " km"
    }
}
