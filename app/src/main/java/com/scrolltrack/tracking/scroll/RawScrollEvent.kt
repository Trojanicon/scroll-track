package com.scrolltrack.tracking.scroll

data class RawScrollEvent(
    val packageName: String,
    val className: String,
    val eventTimeMs: Long,
    val scrollX: Int,
    val scrollY: Int,
    val deltaX: Int,
    val deltaY: Int,
)
