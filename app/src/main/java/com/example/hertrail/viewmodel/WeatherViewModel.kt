package com.example.hertrail.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.hertrail.repository.WeatherDay
import com.example.hertrail.repository.WeatherRepository
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val days: List<WeatherDay>) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()
    private var fetchJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                _uiState.value = WeatherUiState.Success(repository.getForecast())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = when (e) {
                    is UnknownHostException -> "No internet connection. Check Wi-Fi and try again."
                    is HttpException -> "Weather service returned HTTP ${e.code()}. Please retry."
                    else -> e.localizedMessage ?: "Could not load the weather forecast."
                }
                _uiState.value = WeatherUiState.Error(message)
            }
        }
    }

    class Factory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return WeatherViewModel(repository) as T
        }
    }
}
