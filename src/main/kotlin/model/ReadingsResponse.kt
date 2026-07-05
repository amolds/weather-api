package com.olds.model

import kotlinx.serialization.Serializable

@Serializable
data class SensorReadingResponse(
    val id: Int,
    val temperature: Double?,
    val pressure: Double?,
    val humidity: Double?,
    val lux: Double?,
    val timestampUtc: String
)

@Serializable
data class ReadingsResponse(
    val readings: List<SensorReadingResponse>
)

