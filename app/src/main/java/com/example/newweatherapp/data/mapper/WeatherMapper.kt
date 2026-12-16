package com.example.newweatherapp.data.mapper

import com.example.newweatherapp.data.DayForecast
import com.example.newweatherapp.data.HourForecast
import com.example.newweatherapp.data.WeatherCondition
import com.example.newweatherapp.data.WeatherData
import com.example.newweatherapp.data.WeatherDetails
import com.example.newweatherapp.data.Units
import com.example.newweatherapp.data.remote.dto.ForecastDto
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

// Turns the API's DTOs into the app's own models (DTO -> model).
// The screens only know the models, so if the API changes, only this file and the DTOs change.

fun ForecastDto.toWeatherData(
    locationName: String,
    europeanAqi: Int?,
    units: Units,
    fetchedAt: Long
): WeatherData {
    // Visibility comes in meters: divide by 1000 for km or 1609.344 for miles
    val metersPerUnit = units.unitSystem.metersPerDistanceUnit
    // Hourly lists start from midnight. Find the current hour: "2026-12-08T13:45" -> "2026-12-08T13:00"
    val nowIndex = hourly.time.indexOf(current.time.take(13) + ":00").coerceAtLeast(0)

    val allDays = daily.time.indices.map { dayIndex -> toDay(dayIndex, metersPerUnit) }
    val today = allDays.first()

    // "Now" uses the current values, which are more exact than the hourly ones
    val currentDetails = WeatherDetails(
        feelsLike = current.apparentTemperature.roundToInt(),
        humidity = current.humidity,
        windSpeed = current.windSpeed.roundToInt(),
        uvIndex = hourly.uvIndex.doubleAt(nowIndex).roundToInt(),
        rainChance = hourly.precipitationProbability.intAt(nowIndex),
        visibility = (hourly.visibility.doubleAt(nowIndex) / metersPerUnit).roundToInt(),
        windDirection = compassDirection(current.windDirection),
        pressure = current.pressure.roundToInt(),
        sunrise = today.details.sunrise,
        sunset = today.details.sunset,
        airQuality = europeanAqi?.let { airQualityLabel(it) }
    )
    val now = HourForecast(
        time = "Now",
        temperature = current.temperature.roundToInt(),
        condition = weatherCondition(current.weatherCode),
        rainChance = currentDetails.rainChance,
        details = currentDetails
    )
    // The 23 hours after now, so the list covers the next 24 hours
    val nextHours = (nowIndex + 1 until minOf(nowIndex + 24, hourly.time.size)).map { toHour(it, metersPerUnit) }

    return WeatherData(
        locationName = locationName,
        hours = listOf(now) + nextHours,
        today = today,
        days = allDays.drop(1),
        units = units,
        fetchedAt = fetchedAt
    )
}

/** One hour from the hourly lists. [i] is the position in the lists. */
private fun ForecastDto.toHour(i: Int, metersPerUnit: Double): HourForecast {
    // Which day this hour belongs to, for its sunrise and sunset
    val dayIndex = daily.time.indexOf(hourly.time[i].take(10)).coerceAtLeast(0)
    val rainChance = hourly.precipitationProbability.intAt(i)
    return HourForecast(
        time = hourly.time[i].substringAfter('T'), // "2026-12-08T14:00" -> "14:00"
        temperature = hourly.temperature.doubleAt(i).roundToInt(),
        condition = weatherCondition(hourly.weatherCode.intAt(i)),
        rainChance = rainChance,
        details = WeatherDetails(
            feelsLike = hourly.apparentTemperature.doubleAt(i).roundToInt(),
            humidity = hourly.humidity.intAt(i),
            windSpeed = hourly.windSpeed.doubleAt(i).roundToInt(),
            uvIndex = hourly.uvIndex.doubleAt(i).roundToInt(),
            rainChance = rainChance,
            visibility = (hourly.visibility.doubleAt(i) / metersPerUnit).roundToInt(),
            windDirection = compassDirection(hourly.windDirection.intAt(i)),
            pressure = hourly.pressure.doubleAt(i).roundToInt(),
            sunrise = clockTime(daily.sunrise.getOrNull(dayIndex)),
            sunset = clockTime(daily.sunset.getOrNull(dayIndex))
        )
    )
}

/** One day from the daily lists, with its hours. [d] is 0 for today. */
private fun ForecastDto.toDay(d: Int, metersPerUnit: Double): DayForecast {
    val date = daily.time[d]
    // Positions of this day's hours in the hourly lists
    val hourIndices = hourly.time.indices.filter { hourly.time[it].startsWith(date) }
    val rainChance = daily.precipitationProbabilityMax.intAt(d)

    val details = WeatherDetails(
        feelsLike = daily.apparentTemperatureMax.doubleAt(d).roundToInt(),
        // The API has no daily humidity, visibility or pressure, so use the average of the hours
        humidity = hourIndices.map { hourly.humidity.intAt(it).toDouble() }.averageOrZero().roundToInt(),
        windSpeed = daily.windSpeedMax.doubleAt(d).roundToInt(),
        uvIndex = daily.uvIndexMax.doubleAt(d).roundToInt(),
        rainChance = rainChance,
        visibility = (hourIndices.map { hourly.visibility.doubleAt(it) }.averageOrZero() / metersPerUnit).roundToInt(),
        windDirection = compassDirection(daily.windDirectionDominant.intAt(d)),
        pressure = hourIndices.map { hourly.pressure.doubleAt(it) }.averageOrZero().roundToInt(),
        sunrise = clockTime(daily.sunrise.getOrNull(d)),
        sunset = clockTime(daily.sunset.getOrNull(d))
    )
    return DayForecast(
        day = dayLabel(d, date),
        condition = weatherCondition(daily.weatherCode.intAt(d)),
        rainChance = rainChance,
        high = daily.temperatureMax.doubleAt(d).roundToInt(),
        low = daily.temperatureMin.doubleAt(d).roundToInt(),
        details = details,
        hours = hourIndices.map { toHour(it, metersPerUnit) }
    )
}

// --- Small helpers ---

// A missing (null) value becomes 0 instead of crashing
private fun List<Double?>.doubleAt(i: Int): Double = getOrNull(i) ?: 0.0
private fun List<Int?>.intAt(i: Int): Int = getOrNull(i) ?: 0
private fun List<Double>.averageOrZero(): Double = if (isEmpty()) 0.0 else average()

/** "2026-12-08T09:27" -> "09:27" */
private fun clockTime(dateTime: String?): String = dateTime?.substringAfter('T') ?: "–"

/** 0 -> "Today", 1 -> "Tomorrow", otherwise the weekday name from the date */
private fun dayLabel(index: Int, date: String): String = when (index) {
    0 -> "Today"
    1 -> "Tomorrow"
    else -> {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
        if (parsed != null) SimpleDateFormat("EEEE", Locale.ENGLISH).format(parsed) else date
    }
}

/** WMO weather codes used by Open-Meteo -> the app's conditions (which match the icons) */
private fun weatherCondition(code: Int): WeatherCondition = when (code) {
    0, 1 -> WeatherCondition.Sunny
    2 -> WeatherCondition.PartlyCloudy
    3, 45, 48 -> WeatherCondition.Cloudy // overcast and fog
    in 51..67, in 80..82, in 95..99 -> WeatherCondition.Rain // drizzle, rain, showers, thunder
    in 71..77, 85, 86 -> WeatherCondition.Snow
    else -> WeatherCondition.Unknown
}

/** Degrees -> compass direction, e.g. 292 -> "WNW" */
private fun compassDirection(degrees: Int): String {
    val directions = listOf(
        "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE",
        "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"
    )
    return directions[((degrees / 22.5) + 0.5).toInt() % 16]
}

/** European Air Quality Index -> word */
private fun airQualityLabel(aqi: Int): String = when {
    aqi <= 20 -> "Good"
    aqi <= 40 -> "Fair"
    aqi <= 60 -> "Moderate"
    aqi <= 80 -> "Poor"
    else -> "Very poor"
}
