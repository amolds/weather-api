package com.olds.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped

object DatabaseFactory {
    fun create(application: Application): HikariDataSource {
        val appConfig = application.environment.config

        fun required(vararg keys: String): String {
            for (key in keys) {
                appConfig.propertyOrNull(key)?.getString()?.let { return it }
            }
            throw IllegalStateException("Missing required database config. Tried keys: ${keys.joinToString()}")
        }

        fun optional(vararg keys: String): String? {
            for (key in keys) {
                appConfig.propertyOrNull(key)?.getString()?.let { return it }
            }
            return null
        }

        val config = HikariConfig().apply {
            jdbcUrl = required("db.jdbcUrl", "ktor.db.jdbcUrl")
            username = required("db.username", "ktor.db.username")
            password = required("db.password", "ktor.db.password")
            driverClassName = required("db.driverClassName", "ktor.db.driverClassName")

            maximumPoolSize = optional("db.maximumPoolSize", "ktor.db.maximumPoolSize")?.toInt() ?: 10
            minimumIdle = optional("db.minimumIdle", "ktor.db.minimumIdle")?.toInt() ?: 2
            connectionTimeout = optional(
                "db.connectionTimeoutMs",
                "db.connectionTimeout",
                "ktor.db.connectionTimeoutMs",
                "ktor.db.connectionTimeout"
            )?.toLong() ?: 30000L

            isAutoCommit = true
            validate()
        }

        val dataSource = HikariDataSource(config)

        // Ensure pool is closed cleanly when Ktor shuts down.
        application.environment.monitor.subscribe(ApplicationStopped) {
            dataSource.close()
        }

        return dataSource
    }
}