package com.example.newweatherapp.data

/** Everything the screens need, in one object. This is what the repository returns. */
data class WeatherData(
    val locationName: String,
    /** The next 24 hours, starting from "Now" */
    val hours: List<HourForecast>,
    /** Today as a whole: high/low, sunset... */
    val today: DayForecast,
    /** Upcoming days, starting from tomorrow */
    val days: List<DayForecast>,
    /** The units the numbers are in */
    val units: Units,
    /** When the data was loaded, System.currentTimeMillis() */
    val fetchedAt: Long
)
