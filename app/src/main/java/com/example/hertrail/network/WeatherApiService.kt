package com.example.hertrail.network

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    // Retrofit performs the HTTP request asynchronously from a coroutine.
    @GET("v1/forecast")
    suspend fun getDailyForecast(
        @Query("latitude") latitude: Double = 43.238949,
        @Query("longitude") longitude: Double = 76.889709,
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("timezone") timezone: String = "Asia/Almaty",
        @Query("forecast_days") days: Int = 7
    ): WeatherResponseDto
}
