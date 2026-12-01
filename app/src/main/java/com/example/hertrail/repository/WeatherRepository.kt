package com.example.hertrail.repository

import com.example.hertrail.network.WeatherApiService
import java.io.IOException

// UI-facing representation of one day. DTOs remain in the network layer.
data class WeatherDay(
    val date: String,
    val maximumCelsius: Double?,
    val minimumCelsius: Double?,
    val precipitationChance: Int?,
    val weatherCode: Int?
)

class WeatherRepository(private val api: WeatherApiService) {
    suspend fun getForecast(): List<WeatherDay> {
        val response = api.getDailyForecast()
        val daily = response.daily ?: throw IOException("Forecast data was not included in the response")
        val dates = daily.time.orEmpty()
        if (dates.isEmpty()) throw IOException("No forecast days were returned")

        return dates.mapIndexed { index, date ->
            WeatherDay(
                date = date,
                maximumCelsius = daily.maxTemperatures?.getOrNull(index),
                minimumCelsius = daily.minTemperatures?.getOrNull(index),
                precipitationChance = daily.precipitationProbabilities?.getOrNull(index),
                weatherCode = daily.weatherCodes?.getOrNull(index)
            )
        }
    }
}
