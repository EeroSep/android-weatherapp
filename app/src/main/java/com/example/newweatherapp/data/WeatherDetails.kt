package com.example.newweatherapp.data

/** Detail values for the Details screen: the current weather, one hour, or a whole day. */
data class WeatherDetails(
    val feelsLike: Int,
    val humidity: Int,
    val windSpeed: Int,
    val uvIndex: Int,
    val rainChance: Int,
    val visibility: Int, // km or miles, see Units
    // Insights
    val windDirection: String,
    val pressure: Int,
    val sunrise: String,
    val sunset: String,
    // Only known for the current weather. Otherwise the rain chance is shown instead.
    val airQuality: String? = null
)
