package com.olds.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

fun String.parseUtcParam(isEndBoundary: Boolean): Instant? {
    // Accept exact UTC instants first (e.g. 2026-07-01T00:00:00Z).
    runCatching { Instant.parse(this) }.getOrNull()?.let { return it }

    // Accept date-only values (yyyy-MM-dd) as UTC day boundaries.
    val date = runCatching { LocalDate.parse(this) }.getOrNull() ?: return null
    return if (isEndBoundary) {
        date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusNanos(1)
    } else {
        date.atStartOfDay().toInstant(ZoneOffset.UTC)
    }
}

