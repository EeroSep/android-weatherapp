package com.example.newweatherapp.data.mapper

import com.example.newweatherapp.data.Location
import com.example.newweatherapp.data.remote.dto.GeocodingResultDto

/** Search result DTO -> the app's Location */
fun GeocodingResultDto.toLocation() = Location(
    name = name,
    region = region,
    country = country,
    latitude = latitude,
    longitude = longitude
)
