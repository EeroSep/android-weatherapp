package com.example.newweatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.newweatherapp.data.Location
import com.example.newweatherapp.data.UnitSystem
import com.example.newweatherapp.data.Units
import com.example.newweatherapp.data.WeatherRepository
import com.example.newweatherapp.data.WindSpeedUnit
import com.example.newweatherapp.data.local.DeviceLocationProvider
import com.example.newweatherapp.data.local.UserPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Searching starts when at least this many letters have been typed */
const val MIN_SEARCH_LENGTH = 2

/**
 * Holds the app's state and survives screen rotation.
 * Screens read the StateFlows and call the functions; they never change the state directly.
 */
class WeatherViewModel(
    private val repository: WeatherRepository,
    private val preferences: UserPreferences,
    private val locationProvider: DeviceLocationProvider
) : ViewModel() {

    // Private and changeable inside the ViewModel, public and read-only for the screens
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _settings = MutableStateFlow(SettingsState())
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()

    private val _search = MutableStateFlow(SearchState())
    val search: StateFlow<SearchState> = _search.asStateFlow()

    /** True while looking for the phone's location. The near me button shows a spinner. */
    private val _isLocating = MutableStateFlow(false)
    val isLocating: StateFlow<Boolean> = _isLocating.asStateFlow()

    /**
     * A short message for a snackbar, e.g. "Location permission denied".
     * The UI shows it and then calls [messageShown], so it isn't shown again.
     */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    /** The place whose weather is shown */
    private var location = Location.Default

    /** The search that is running, so it can be cancelled when the user types more */
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            // First read the saved city
            location = preferences.savedLocation()
            // DataStore is the source of truth for the settings: whenever they are saved,
            // the Flow emits the new values. The first value comes right away and starts
            // the first load; after that, every change loads the weather in the new units.
            preferences.settings
                .distinctUntilChanged()
                .collect { newSettings ->
                    _settings.value = newSettings
                    loadWeather()
                }
        }
    }

    /** Loads the weather for the current location. Also used by the "Try again" button. */
    fun loadWeather() {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            _uiState.value = try {
                val units = Units(_settings.value.unitSystem, _settings.value.windSpeedUnit)
                WeatherUiState.Success(repository.getWeather(location, units))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                WeatherUiState.Error("Could not load the weather. Check your connection and try again.")
            }
        }
    }

    // --- City search ---

    /** Called on every change in the search field. Searches when the user stops typing. */
    fun onSearchQueryChange(query: String) {
        searchJob?.cancel() // the old search is out of date now

        if (query.trim().length < MIN_SEARCH_LENGTH) {
            _search.value = SearchState(query = query)
            return
        }

        // isSearching = true right away, so "No cities found" doesn't flash while waiting
        _search.update { it.copy(query = query, isSearching = true, error = null) }

        searchJob = viewModelScope.launch {
            // Debounce: wait a moment. If another letter is typed, this job is cancelled
            // and no request is sent for the unfinished word.
            delay(300)
            try {
                val results = repository.searchCities(query.trim())
                _search.update { it.copy(results = results, isSearching = false) }
            } catch (e: CancellationException) {
                throw e // cancelled because the user kept typing, not an error
            } catch (e: Exception) {
                _search.update {
                    it.copy(
                        results = emptyList(),
                        isSearching = false,
                        error = "Search failed. Check your connection."
                    )
                }
            }
        }
    }

    /** A search result was tapped: show the weather for that place and remember it. */
    fun selectLocation(newLocation: Location) {
        location = newLocation
        clearSearch()
        loadWeather()
        viewModelScope.launch { preferences.saveLocation(newLocation) }
    }

    // --- Near me ---

    /** Shows the weather where the phone is. Call only when the location permission is granted. */
    fun useDeviceLocation() {
        if (_isLocating.value) return // already looking
        viewModelScope.launch {
            _isLocating.value = true
            try {
                val deviceLocation = locationProvider.currentLocation()
                if (deviceLocation == null) {
                    _message.value = "Couldn't find your location. Is location turned on?"
                } else {
                    selectLocation(deviceLocation) // same as picking a city from the search
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: SecurityException) {
                _message.value = "Location permission is needed for this."
            } catch (e: Exception) {
                _message.value = "Couldn't find your location."
            } finally {
                _isLocating.value = false
            }
        }
    }

    fun onLocationPermissionDenied() {
        _message.value = "Location permission denied. You can still search for a city."
    }

    fun messageShown() {
        _message.value = null
    }

    /** Empties the search, e.g. when the search screen is opened again. */
    fun clearSearch() {
        searchJob?.cancel()
        _search.value = SearchState()
    }

    // --- Settings ---
    // Only saved here. The settings Flow in init notices the change and reloads the weather.

    fun setUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch { preferences.saveUnitSystem(unitSystem) }
    }

    fun setWindSpeedUnit(windSpeedUnit: WindSpeedUnit) {
        viewModelScope.launch { preferences.saveWindSpeedUnit(windSpeedUnit) }
    }

    companion object {
        /**
         * Tells viewModel() how to build this ViewModel. Needed because UserPreferences
         * needs a Context, which the ViewModel gets from the Application here.
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                WeatherViewModel(
                    repository = WeatherRepository(),
                    preferences = UserPreferences(application),
                    locationProvider = DeviceLocationProvider(application)
                )
            }
        }
    }
}
