package com.example.newweatherapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.newweatherapp.data.Location
import com.example.newweatherapp.data.UnitSystem
import com.example.newweatherapp.data.WindSpeedUnit
import com.example.newweatherapp.viewmodel.SettingsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

// One DataStore file for the whole app ("user_preferences.preferences_pb").
// Must be created only once, so it's a top-level property on Context.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Saves the chosen city and the settings on the phone, so they survive closing the app.
 * DataStore is asynchronous: reading gives a Flow, writing is a suspend function.
 */
class UserPreferences(context: Context) {

    private val dataStore = context.applicationContext.dataStore

    private object Keys {
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val WIND_SPEED_UNIT = stringPreferencesKey("wind_speed_unit")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_REGION = stringPreferencesKey("city_region")
        val CITY_COUNTRY = stringPreferencesKey("city_country")
        val CITY_LATITUDE = doublePreferencesKey("city_latitude")
        val CITY_LONGITUDE = doublePreferencesKey("city_longitude")
    }

    // If the file can't be read, use the defaults instead of crashing
    private val preferences: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    /** The settings. Emits again every time they change. */
    val settings: Flow<SettingsState> = preferences.map { prefs ->
        SettingsState(
            // Enums are saved by name. An unknown name (e.g. renamed enum) falls back to the default.
            unitSystem = enumOrDefault(prefs[Keys.UNIT_SYSTEM], UnitSystem.Metric),
            windSpeedUnit = enumOrDefault(prefs[Keys.WIND_SPEED_UNIT], WindSpeedUnit.MetersPerSecond)
        )
    }

    /** The saved city, or [Location.Default] if none has been chosen yet. */
    suspend fun savedLocation(): Location {
        val prefs = preferences.first()
        val name = prefs[Keys.CITY_NAME]
        val latitude = prefs[Keys.CITY_LATITUDE]
        val longitude = prefs[Keys.CITY_LONGITUDE]
        if (name == null || latitude == null || longitude == null) return Location.Default
        return Location(name, prefs[Keys.CITY_REGION], prefs[Keys.CITY_COUNTRY], latitude, longitude)
    }

    suspend fun saveLocation(location: Location) {
        dataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = location.name
            prefs[Keys.CITY_LATITUDE] = location.latitude
            prefs[Keys.CITY_LONGITUDE] = location.longitude
            // Region and country can be missing, so remove the old value in that case
            if (location.region != null) prefs[Keys.CITY_REGION] = location.region else prefs.remove(Keys.CITY_REGION)
            if (location.country != null) prefs[Keys.CITY_COUNTRY] = location.country else prefs.remove(Keys.CITY_COUNTRY)
        }
    }

    suspend fun saveUnitSystem(unitSystem: UnitSystem) {
        dataStore.edit { it[Keys.UNIT_SYSTEM] = unitSystem.name }
    }

    suspend fun saveWindSpeedUnit(windSpeedUnit: WindSpeedUnit) {
        dataStore.edit { it[Keys.WIND_SPEED_UNIT] = windSpeedUnit.name }
    }
}

private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default
