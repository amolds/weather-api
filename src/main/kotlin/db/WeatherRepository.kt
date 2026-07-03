package com.olds.db

import javax.sql.DataSource

class WeatherRepository(
    private val dataSource: DataSource
) {
    fun totalRecords(): Long {
        dataSource.connection.use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT COUNT(*) FROM dbo.SensorReadings").use { resultSet ->
                    resultSet.next()
                    return resultSet.getLong(1)
                }
            }
        }
    }
}