package com.example.newweatherapp.data

/** A place to show the weather for. */
data class Location(
    val name: String,
    val region: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double
) {
    /** e.g. "Pirkanmaa, Finland". Helps tell apart places with the same name. */
    val description: String
        get() = listOfNotNull(region, country).joinToString(", ")

    companion object {
        /** Shown when the app starts */
        val Default = Location("Tampere", "Pirkanmaa", "Finland", 61.4978, 23.7610)
    }
}
