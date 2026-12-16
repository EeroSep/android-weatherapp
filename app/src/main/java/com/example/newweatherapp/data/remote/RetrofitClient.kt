package com.example.newweatherapp.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Creates the Retrofit API objects once and shares them. */
object RetrofitClient {

    // ignoreUnknownKeys: the JSON has fields we don't need (latitude, units...), skip them
    private val json = Json { ignoreUnknownKeys = true }

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val forecastApi: OpenMeteoApi =
        retrofit("https://api.open-meteo.com/").create(OpenMeteoApi::class.java)

    val geocodingApi: GeocodingApi =
        retrofit("https://geocoding-api.open-meteo.com/").create(GeocodingApi::class.java)

    val airQualityApi: AirQualityApi =
        retrofit("https://air-quality-api.open-meteo.com/").create(AirQualityApi::class.java)
}
