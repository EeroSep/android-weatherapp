package com.example.newweatherapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirQualityDto(
    val current: CurrentAirQualityDto
)

@Serializable
data class CurrentAirQualityDto(
    // European Air Quality Index: 0–20 good, 20–40 fair, 40–60 moderate...
    @SerialName("european_aqi") val europeanAqi: Int? = null
)
