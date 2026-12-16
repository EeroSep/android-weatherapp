package com.example.newweatherapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// DTOs (Data Transfer Objects) have the same shape as the JSON from Open-Meteo.
// @SerialName is the name in the JSON, the property name is what we call it in Kotlin.
// The UI never uses these directly: WeatherMapper turns them into the app's own models.

@Serializable
data class ForecastDto(
    val current: CurrentDto,
    val hourly: HourlyDto,
    val daily: DailyDto
)

@Serializable
data class CurrentDto(
    val time: String, // e.g. "2026-12-08T13:45"
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("relative_humidity_2m") val humidity: Int,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("wind_speed_10m") val windSpeed: Double,
    @SerialName("wind_direction_10m") val windDirection: Int,
    @SerialName("pressure_msl") val pressure: Double
)

/**
 * Hourly data comes as parallel lists: time[5] belongs with temperature[5] and so on.
 * Values can be null, so the list items are nullable.
 */
@Serializable
data class HourlyDto(
    val time: List<String>, // e.g. "2026-12-08T14:00"
    @SerialName("temperature_2m") val temperature: List<Double?>,
    @SerialName("apparent_temperature") val apparentTemperature: List<Double?>,
    @SerialName("relative_humidity_2m") val humidity: List<Int?>,
    @SerialName("weather_code") val weatherCode: List<Int?>,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int?>,
    @SerialName("wind_speed_10m") val windSpeed: List<Double?>,
    @SerialName("wind_direction_10m") val windDirection: List<Int?>,
    @SerialName("uv_index") val uvIndex: List<Double?>,
    @SerialName("visibility") val visibility: List<Double?>, // meters
    @SerialName("pressure_msl") val pressure: List<Double?>
)

/** Daily data, also as parallel lists. Index 0 is today. */
@Serializable
data class DailyDto(
    val time: List<String>, // e.g. "2026-12-08"
    @SerialName("weather_code") val weatherCode: List<Int?>,
    @SerialName("temperature_2m_max") val temperatureMax: List<Double?>,
    @SerialName("temperature_2m_min") val temperatureMin: List<Double?>,
    @SerialName("apparent_temperature_max") val apparentTemperatureMax: List<Double?>,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>,
    val sunrise: List<String>, // e.g. "2026-12-08T09:27"
    val sunset: List<String>,
    @SerialName("uv_index_max") val uvIndexMax: List<Double?>,
    @SerialName("wind_speed_10m_max") val windSpeedMax: List<Double?>,
    @SerialName("wind_direction_10m_dominant") val windDirectionDominant: List<Int?>
)
