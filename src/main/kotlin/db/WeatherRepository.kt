package com.olds.db

import com.olds.model.SensorReading
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.sql.DataSource

class WeatherRepository(
    private val dataSource: DataSource
) {
    /* FOR REFERENCE (TABLE STRUCTURE)
    CREATE TABLE SensorReadings (
        Id INT IDENTITY(1,1) PRIMARY KEY,
        Temperature FLOAT,
        Pressure FLOAT,
        Humidity FLOAT,
        Lux FLOAT,
        Timestamp DATETIME
    );
     */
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

    // SensorReadings.Timestamp values are stored as UTC in SQL Server.
    fun readingsByUtcRange(startUtc: Instant, endUtc: Instant): List<SensorReading> {
        require(!endUtc.isBefore(startUtc)) { "endUtc must be greater than or equal to startUtc" }

        val sql = """
            SELECT Id, Temperature, Pressure, Humidity, Lux, Timestamp
            FROM dbo.SensorReadings
            WHERE Timestamp >= ? AND Timestamp <= ?
            ORDER BY Timestamp ASC
        """.trimIndent()

        val results = mutableListOf<SensorReading>()
        dataSource.connection.use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setObject(1, LocalDateTime.ofInstant(startUtc, ZoneOffset.UTC))
                statement.setObject(2, LocalDateTime.ofInstant(endUtc, ZoneOffset.UTC))

                statement.executeQuery().use { resultSet ->
                    while (resultSet.next()) {
                        val timestampUtc = resultSet
                            .getObject("Timestamp", LocalDateTime::class.java)
                            .toInstant(ZoneOffset.UTC)

                        results += SensorReading(
                            id = resultSet.getInt("Id"),
                            temperature = resultSet.getObject("Temperature") as? Double,
                            pressure = resultSet.getObject("Pressure") as? Double,
                            humidity = resultSet.getObject("Humidity") as? Double,
                            lux = resultSet.getObject("Lux") as? Double,
                            timestampUtc = timestampUtc
                        )
                    }
                }
            }
        }

        return results
    }
}