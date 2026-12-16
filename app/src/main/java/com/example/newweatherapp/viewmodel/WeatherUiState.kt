package com.example.newweatherapp.viewmodel

import com.example.newweatherapp.data.Location
import com.example.newweatherapp.data.UnitSystem
import com.example.newweatherapp.data.WeatherData
import com.example.newweatherapp.data.WindSpeedUnit

/**
 * What the weather screens are showing right now. Only one of these at a time,
 * so the UI can't for example show old data and an error at once.
 */
sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val data: WeatherData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

/** State of the city search screen. */
data class SearchState(
    val query: String = "",
    val results: List<Location> = emptyList(),
    val isSearching: Boolean = false,
    val error: String? = null
)

/** The choices made on the Settings screen. */
data class SettingsState(
    val unitSystem: UnitSystem = UnitSystem.Metric,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.MetersPerSecond
)
