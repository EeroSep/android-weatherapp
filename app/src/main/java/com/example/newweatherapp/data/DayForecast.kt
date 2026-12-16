package com.example.newweatherapp.data

data class DayForecast(
    val day: String, // "Today", "Tomorrow", "Saturday"...
    val condition: WeatherCondition,
    val rainChance: Int,
    val high: Int,
    val low: Int,
    val details: WeatherDetails,
    /** All 24 hours of this day */
    val hours: List<HourForecast>
)
