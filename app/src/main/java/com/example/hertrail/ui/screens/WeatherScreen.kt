package com.example.hertrail.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.hertrail.repository.WeatherDay
import com.example.hertrail.viewmodel.WeatherUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WeatherScreen(state: WeatherUiState, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Weather before your hike", style = MaterialTheme.typography.titleLarge)
        Text(
            "7-day forecast · Almaty, Kazakhstan",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        when (state) {
            WeatherUiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Text("Loading forecast…", modifier = Modifier.padding(top = 12.dp))
                }
            }
            is WeatherUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Couldn't load the forecast", style = MaterialTheme.typography.titleMedium)
                    Text(
                        state.message,
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = onRefresh) { Text("Retry") }
                }
            }
            is WeatherUiState.Success -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onRefresh) { Text("Refresh") }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.days, key = { it.date }) { day ->
                        WeatherDayCard(day)
                    }
                    item {
                        Text(
                            "Forecast: Open-Meteo. This is for Almaty city, not a mountain summit. " +
                                "Check local mountain conditions before hiking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherDayCard(day: WeatherDay) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(prettyDate(day.date), fontWeight = FontWeight.SemiBold)
                Text(weatherDescription(day.weatherCode), color = MaterialTheme.colorScheme.primary)
            }
            Text(
                "High: ${temperatureText(day.maximumCelsius)}    Low: ${temperatureText(day.minimumCelsius)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Chance of precipitation: ${day.precipitationChance?.let { "$it%" } ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun temperatureText(value: Double?): String =
    value?.let { "${it.roundToInt()}°C" } ?: "N/A"

private fun prettyDate(iso: String): String = runCatching {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH))
}.getOrDefault(iso)

private fun weatherDescription(code: Int?): String = when (code) {
    0 -> "Clear ☀️"
    1, 2, 3 -> "Cloudy ⛅"
    45, 48 -> "Fog 🌫️"
    51, 53, 55, 56, 57 -> "Drizzle 🌦️"
    61, 63, 65, 66, 67, 80, 81, 82 -> "Rain 🌧️"
    71, 73, 75, 77, 85, 86 -> "Snow ❄️"
    95, 96, 99 -> "Thunderstorm ⛈️"
    else -> "Conditions unavailable"
}
