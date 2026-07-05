package com.olds.model

import java.time.Instant

data class SensorReading(
    val id: Int,
    val temperature: Double?,
    val pressure: Double?,
    val humidity: Double?,
    val lux: Double?,
    val timestampUtc: Instant
)
