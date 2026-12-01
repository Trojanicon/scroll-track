package com.scrolltrack.tracking.scroll

data class PackageDiagnostics(
    val packageName: String,
    val events: Int,
    val measured: Int,
    val meters: Double,
)

data class ScrollDiagnosticsSnapshot(
    val eventsReceived: Int = 0,
    val measuredByDelta: Int = 0,
    val measuredByPosition: Int = 0,
    val unmeasured: Int = 0,
    val noMovement: Int = 0,
    val excludedJumps: Int = 0,
    val totalMeters: Double = 0.0,
    val packages: List<PackageDiagnostics> = emptyList(),
) {
    val measuredTotal: Int get() = measuredByDelta + measuredByPosition

    val coverage: Double?
        get() {
            val attempted = measuredTotal + unmeasured
            return if (attempted == 0) null else measuredTotal.toDouble() / attempted
        }
}

class ScrollDiagnosticsAggregator(private val maxPackages: Int = 200) {
    private class MutableStats {
        var events = 0
        var measured = 0
        var meters = 0.0
    }

    private val perPackage = LinkedHashMap<String, MutableStats>()
    private var received = 0
    private var measuredByDelta = 0
    private var measuredByPosition = 0
    private var unmeasured = 0
    private var noMovement = 0
    private var excludedJumps = 0
    private var totalMeters = 0.0

    fun record(packageName: String, measurement: ScrollMeasurement, xdpi: Float, ydpi: Float) {
        received++
        val stats = perPackage[packageName]
            ?: if (perPackage.size < maxPackages) MutableStats().also { perPackage[packageName] = it } else null
        if (stats != null) stats.events++

        when (measurement) {
            is ScrollMeasurement.Measured -> {
                val meters = DistanceConverter.pixelsToMeters(measurement.horizontalPx, xdpi) +
                    DistanceConverter.pixelsToMeters(measurement.verticalPx, ydpi)
                when (measurement.source) {
                    MeasurementSource.ReportedDelta -> measuredByDelta++
                    MeasurementSource.PositionDifference -> measuredByPosition++
                }
                totalMeters += meters
                if (stats != null) {
                    stats.measured++
                    stats.meters += meters
                }
            }
            ScrollMeasurement.Unmeasured -> unmeasured++
            ScrollMeasurement.NoMovement -> noMovement++
            is ScrollMeasurement.ExcludedJump -> excludedJumps++
        }
    }

    fun snapshot(): ScrollDiagnosticsSnapshot = ScrollDiagnosticsSnapshot(
        eventsReceived = received,
        measuredByDelta = measuredByDelta,
        measuredByPosition = measuredByPosition,
        unmeasured = unmeasured,
        noMovement = noMovement,
        excludedJumps = excludedJumps,
        totalMeters = totalMeters,
        packages = perPackage
            .map { (name, s) -> PackageDiagnostics(name, s.events, s.measured, s.meters) }
            .sortedByDescending { it.events },
    )

    fun reset() {
        perPackage.clear()
        received = 0
        measuredByDelta = 0
        measuredByPosition = 0
        unmeasured = 0
        noMovement = 0
        excludedJumps = 0
        totalMeters = 0.0
    }
}
