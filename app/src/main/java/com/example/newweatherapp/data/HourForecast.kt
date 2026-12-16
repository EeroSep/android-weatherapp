package com.example.newweatherapp.data

enum class WeatherCondition(val label: String) {
    Sunny("Sunny"),
    PartlyCloudy("Partly cloudy"),
    Cloudy("Cloudy"),
    Rain("Rain"),
    Snow("Snow"),
    Unknown("Unknown")
}

data class HourForecast(
    val time: String, // "Now" or "14:00"
    val temperature: Int,
    val condition: WeatherCondition,
    val rainChance: Int,
    // Shown on the Details screen when this hour is tapped
    val details: WeatherDetails
)
