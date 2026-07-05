package com.olds

import com.olds.db.DatabaseFactory
import com.olds.db.WeatherRepository
import com.olds.model.ReadingsResponse
import com.olds.model.SensorReadingResponse
import com.olds.utils.parseUtcParam
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    install(ContentNegotiation) {
        json()
    }

    val dataSource = DatabaseFactory.create(this)
    val repository = WeatherRepository(dataSource = dataSource)

    routing {
        get("/") {
            call.respondText("Hello, World!")
        }

        get("/health") {
            call.respondText("OK", status = HttpStatusCode.OK)
        }

        get("/health/ready") {
            val dbOk = runCatching { repository.totalRecords() }.isSuccess
            if (dbOk) {
                call.respondText("OK", status = HttpStatusCode.OK)
            } else {
                call.respondText("Database not ready", status = HttpStatusCode.ServiceUnavailable)
            }
        }

        get("/test") {
            val result = repository.totalRecords()
            call.respondText(result.toString(), status = HttpStatusCode.OK)
        }

        get("/readings") {
            val startUtcRaw = call.request.queryParameters["startUtc"]
            val endUtcRaw = call.request.queryParameters["endUtc"]

            if (startUtcRaw == null || endUtcRaw == null) {
                call.respondText(
                    "Missing required query parameters: startUtc and endUtc (ISO-8601 UTC, e.g. 2026-07-01T00:00:00Z)",
                    status = HttpStatusCode.BadRequest
                )
                return@get
            }

            val startUtc = startUtcRaw.parseUtcParam(isEndBoundary = false)
            val endUtc = endUtcRaw.parseUtcParam(isEndBoundary = true)

            if (startUtc == null || endUtc == null) {
                call.respondText(
                    "Invalid datetime format. Use ISO-8601 UTC (e.g. 2026-07-01T00:00:00Z) or yyyy-MM-dd.",
                    status = HttpStatusCode.BadRequest
                )
                return@get
            }

            val readings = try {
                repository.readingsByUtcRange(startUtc = startUtc, endUtc = endUtc)
            } catch (e: IllegalArgumentException) {
                call.respondText(e.message ?: "Invalid date range", status = HttpStatusCode.BadRequest)
                return@get
            }

            val response = ReadingsResponse(
                readings = readings.map { reading ->
                    SensorReadingResponse(
                        id = reading.id,
                        temperature = reading.temperature,
                        pressure = reading.pressure,
                        humidity = reading.humidity,
                        lux = reading.lux,
                        timestampUtc = reading.timestampUtc.toString()
                    )
                }
            )

            call.respond(HttpStatusCode.OK, response)
        }


    }
}