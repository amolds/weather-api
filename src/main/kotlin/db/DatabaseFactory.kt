package com.olds.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped

object DatabaseFactory {
    fun create(application: Application): HikariDataSource {
        val appConfig = application.environment.config

        fun required(env: String? = null, vararg keys: String): String {
            env?.let { name ->
                System.getenv(name)?.takeIf { it.isNotBlank() }?.let { return it }
            }
            for (key in keys) {
                appConfig.propertyOrNull(key)?.getString()?.let { return it }
            }
            throw IllegalStateException("Missing required database config. Tried keys: ${keys.joinToString()}")
        }

        fun optional(env: String? = null, vararg keys: String): String? {
            env?.let { name ->
                System.getenv(name)?.takeIf { it.isNotBlank() }?.let { return it }
            }
            for (key in keys) {
                appConfig.propertyOrNull(key)?.getString()?.let { return it }
            }
            return null
        }

        val config = HikariConfig().apply {
            jdbcUrl = required("DB_JDBC_URL", "db.jdbcUrl", "ktor.db.jdbcUrl")
            username = required("DB_USERNAME", "db.username", "ktor.db.username")
            password = required("DB_PASSWORD", "db.password", "ktor.db.password")
            driverClassName = required(null, "db.driverClassName", "ktor.db.driverClassName")

            maximumPoolSize = optional(null, "db.maximumPoolSize", "ktor.db.maximumPoolSize")?.toInt() ?: 10
            minimumIdle = optional(null, "db.minimumIdle", "ktor.db.minimumIdle")?.toInt() ?: 2
            connectionTimeout = optional(
                null,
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