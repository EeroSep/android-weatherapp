package com.example.newweatherapp.data

/**
 * Units for temperature and distance.
 * [apiTemperatureUnit] is sent to Open-Meteo, [distanceLabel] is shown after visibility.
 */
enum class UnitSystem(
    val title: String,
    val description: String,
    val apiTemperatureUnit: String,
    val distanceLabel: String,
    val metersPerDistanceUnit: Double
) {
    Metric("Metric", "°C, km", "celsius", "km", 1000.0),
    Imperial("Imperial", "°F, miles", "fahrenheit", "mi", 1609.344)
}

/** Wind speed has its own setting, because m/s is common in Finland. [title] is also the label after the number. */
enum class WindSpeedUnit(val title: String, val description: String, val apiValue: String) {
    MetersPerSecond("m/s", "Meters per second", "ms"),
    KilometersPerHour("km/h", "Kilometers per hour", "kmh"),
    MilesPerHour("mph", "Miles per hour", "mph")
}

/** The units the weather data is in. Stored in WeatherData, so labels always match the numbers. */
data class Units(
    val unitSystem: UnitSystem = UnitSystem.Metric,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.MetersPerSecond
)
