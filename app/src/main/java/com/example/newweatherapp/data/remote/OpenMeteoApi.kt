package com.example.newweatherapp.data.remote

import com.example.newweatherapp.data.remote.dto.AirQualityDto
import com.example.newweatherapp.data.remote.dto.ForecastDto
import com.example.newweatherapp.data.remote.dto.GeocodingDto
import retrofit2.http.GET
import retrofit2.http.Query

// Retrofit interfaces: describe the requests, Retrofit writes the code that sends them.
// Open-Meteo is free and needs no API key.

/** https://api.open-meteo.com/v1/forecast */
interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "temperature_2m,apparent_temperature,relative_humidity_2m,weather_code," +
                "wind_speed_10m,wind_direction_10m,pressure_msl",
        @Query("hourly") hourly: String =
            "temperature_2m,apparent_temperature,relative_humidity_2m,weather_code," +
                "precipitation_probability,wind_speed_10m,wind_direction_10m,uv_index,visibility,pressure_msl",
        @Query("daily") daily: String =
            "weather_code,temperature_2m_max,temperature_2m_min,apparent_temperature_max," +
                "precipitation_probability_max,sunrise,sunset,uv_index_max,wind_speed_10m_max," +
                "wind_direction_10m_dominant",
        // Units come from the settings. Visibility is always in meters, the mapper converts it.
        @Query("temperature_unit") temperatureUnit: String = "celsius",
        @Query("wind_speed_unit") windSpeedUnit: String = "ms",
        @Query("timezone") timezone: String = "auto", // times in the location's own time zone
        @Query("forecast_days") forecastDays: Int = 8 // today + 7 days
    ): ForecastDto
}

/** City search: https://geocoding-api.open-meteo.com */
interface GeocodingApi {

    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 5,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): GeocodingDto
}

/** Air quality is a separate Open-Meteo service: https://air-quality-api.open-meteo.com */
interface AirQualityApi {

    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "european_aqi"
    ): AirQualityDto
}
