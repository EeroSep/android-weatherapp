package com.example.newweatherapp.data

import com.example.newweatherapp.data.mapper.toLocation
import com.example.newweatherapp.data.mapper.toWeatherData
import com.example.newweatherapp.data.remote.AirQualityApi
import com.example.newweatherapp.data.remote.GeocodingApi
import com.example.newweatherapp.data.remote.OpenMeteoApi
import com.example.newweatherapp.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException

/**
 * The one place the app gets data from: API -> DTO -> mapper -> model.
 * The ViewModel only talks to this class.
 */
class WeatherRepository(
    private val forecastApi: OpenMeteoApi = RetrofitClient.forecastApi,
    private val geocodingApi: GeocodingApi = RetrofitClient.geocodingApi,
    private val airQualityApi: AirQualityApi = RetrofitClient.airQualityApi
) {

    /** Throws an exception if the forecast can't be loaded (no internet, server error...). */
    suspend fun getWeather(location: Location, units: Units): WeatherData {
        val forecast = forecastApi.getForecast(
            latitude = location.latitude,
            longitude = location.longitude,
            temperatureUnit = units.unitSystem.apiTemperatureUnit,
            windSpeedUnit = units.windSpeedUnit.apiValue
        )

        // Air quality is extra: if it fails, show the weather without it
        val europeanAqi = try {
            airQualityApi.getAirQuality(location.latitude, location.longitude).current.europeanAqi
        } catch (e: CancellationException) {
            throw e // don't swallow coroutine cancellation
        } catch (e: Exception) {
            null
        }

        return forecast.toWeatherData(location.name, europeanAqi, units, System.currentTimeMillis())
    }

    /** Up to 5 places whose name matches [query]. Throws if the request fails. */
    suspend fun searchCities(query: String): List<Location> =
        geocodingApi.searchCities(query).results.map { it.toLocation() }
}
