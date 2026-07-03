package com.olds

import com.olds.db.DatabaseFactory
import com.olds.db.WeatherRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    val dataSource = DatabaseFactory.create(this)
    val repository = WeatherRepository(dataSource = dataSource)

    routing {
        get("/") {
            call.respondText("Hello, World!")
        }

        get("/test") {
            val result = repository.totalRecords()
            call.respondText(result.toString(), status = HttpStatusCode.OK)
        }
    }
}