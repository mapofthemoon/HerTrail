package com.example.hertrail.network

import com.google.gson.annotations.SerializedName

// The JSON returned by Open-Meteo has a nested "daily" object.
data class WeatherResponseDto(
    @SerializedName("daily") val daily: DailyForecastDto? = null
)

data class DailyForecastDto(
    @SerializedName("time") val time: List<String>? = null,
    @SerializedName("temperature_2m_max") val maxTemperatures: List<Double?>? = null,
    @SerializedName("temperature_2m_min") val minTemperatures: List<Double?>? = null,
    @SerializedName("precipitation_probability_max") val precipitationProbabilities: List<Int?>? = null,
    @SerializedName("weather_code") val weatherCodes: List<Int?>? = null
)
