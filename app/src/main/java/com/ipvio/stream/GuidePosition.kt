package com.ipvio.stream

/** The selected group and channel survive a trip through the player. */
data class GuidePosition(val categoryKey: String = ALL, val channelId: String? = null) {
    companion object { const val ALL = "all" }
}

internal fun <T> guideIndex(entries: List<T>, key: String?, keyOf: (T) -> String): Int =
    entries.indexOfFirst { keyOf(it) == key }.coerceAtLeast(0)

internal fun guideNearbyIndices(size: Int, selected: Int, limit: Int): Sequence<Int> {
    if (size == 0 || limit <= 0) return emptySequence()
    val center = selected.coerceIn(0, size - 1)
    val count = minOf(size, limit)
    return sequence {
        yield(center)
        for (distance in 1 until count) {
            if (center - distance >= 0) yield(center - distance)
            if (center + distance < size) yield(center + distance)
        }
    }.take(count)
}
