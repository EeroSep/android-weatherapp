package com.example.newweatherapp.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.newweatherapp.data.WeatherData
import com.example.newweatherapp.ui.components.ErrorView
import com.example.newweatherapp.ui.components.LoadingView
import com.example.newweatherapp.viewmodel.WeatherUiState
import com.example.newweatherapp.viewmodel.WeatherViewModel
import com.example.newweatherapp.ui.screens.CurrentWeatherScreen
import com.example.newweatherapp.ui.screens.DetailsScreen
import com.example.newweatherapp.ui.screens.ForecastScreen
import com.example.newweatherapp.ui.screens.SearchScreen
import com.example.newweatherapp.ui.screens.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable data object Home
@Serializable data object Forecast
@Serializable data object Details
// An upcoming day opened from a day row. Its own route, so that the Details tab
// always means today. dayIndex: 1 = tomorrow, 2 = the day after...
@Serializable data class DayDetails(val dayIndex: Int)
@Serializable data object Settings
@Serializable data object Search
@Composable
fun WeatherApp(viewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory)) {
    val navController = rememberNavController()
    // Created here, outside the NavHost, so every screen shares the same ViewModel
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val search by viewModel.search.collectAsStateWithLifecycle()
    val isLocating by viewModel.isLocating.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Show the ViewModel's message once, then tell the ViewModel it was shown
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    // After the user picks a city by location, leave the search screen if it's open
    fun leaveSearch() {
        if (navController.currentDestination?.hasRoute<Search>() == true) {
            navController.popBackStack()
        }
    }

    // Opens Android's own "Allow location?" dialog. The lambda gets the user's answer.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.useDeviceLocation()
            leaveSearch()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    Scaffold(
        bottomBar = { BottomBar(navController) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            // City name once the weather has loaded
            val title = (uiState as? WeatherUiState.Success)?.data?.locationName ?: ""
            TopBar(
                navController = navController,
                title = title,
                isLocating = isLocating,
                onNearMeClick = {
                    val alreadyAllowed = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (alreadyAllowed) {
                        viewModel.useDeviceLocation()
                        leaveSearch()
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                onSearchClick = {
                    viewModel.clearSearch() // start with an empty search every time
                    navController.navigate(Search) { launchSingleTop = true }
                }
            )
        }
    ) { innerPadding ->
        NavHost(navController = navController,
            modifier = Modifier.padding(innerPadding),
            startDestination = Home) {
            composable<Home> {
                WeatherContent(uiState, onRetry = viewModel::loadWeather) { data ->
                    CurrentWeatherScreen(
                        data = data,
                        onForecastClick = { navController.navigateToTab(Forecast) },
                        onDetailsClick = { navController.navigateToTab(Details) },
                        onDayClick = { dayIndex -> navController.navigate(DayDetails(dayIndex)) })
                }
            }
            composable<Forecast> { backStackEntry ->
                WeatherContent(uiState, onRetry = viewModel::loadWeather) { data ->
                    ForecastScreen(
                        data = data,
                        onDayClick = { dayIndex -> navController.navigate(DayDetails(dayIndex)) },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
            composable<Details> {
                WeatherContent(uiState, onRetry = viewModel::loadWeather) { data ->
                    DetailsScreen(
                        data = data,
                        dayIndex = 0,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
            composable<DayDetails> { backStackEntry ->
                // Read the dayIndex argument from the route
                val route = backStackEntry.toRoute<DayDetails>()
                WeatherContent(uiState, onRetry = viewModel::loadWeather) { data ->
                    DetailsScreen(
                        data = data,
                        dayIndex = route.dayIndex,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
            composable<Search> {
                SearchScreen(
                    search = search,
                    onQueryChange = viewModel::onSearchQueryChange,
                    onLocationClick = { location ->
                        viewModel.selectLocation(location)
                        // Back to where the user was, now showing the new city
                        navController.popBackStack()
                    }
                )
            }
            composable<Settings> {
                SettingsScreen(
                    settings = settings,
                    onUnitSystemChange = viewModel::setUnitSystem,
                    onWindSpeedUnitChange = viewModel::setWindSpeedUnit,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

/**
 * Shows loading or error, or the screen when the data is ready.
 * The screens themselves only ever get finished data.
 */
@Composable
private fun WeatherContent(
    uiState: WeatherUiState,
    onRetry: () -> Unit,
    content: @Composable (WeatherData) -> Unit
) {
    when (uiState) {
        WeatherUiState.Loading -> LoadingView()
        is WeatherUiState.Error -> ErrorView(uiState.message, onRetry)
        is WeatherUiState.Success -> content(uiState.data)
    }
}


@Composable fun BottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destination = navBackStackEntry?.destination
    NavigationBar {
        NavigationBarItem(
            selected = destination?.hasRoute<Home>() == true,
            onClick = { navController.navigateToTab(Home) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = destination?.hasRoute<Forecast>() == true,
            onClick = { navController.navigateToTab(Forecast) },
            icon = { Icon(Icons.Default.List, contentDescription = "Forecast") },
            label = { Text("Forecast") }
        )
        NavigationBarItem(
            selected = destination?.hasRoute<Details>() == true,
            onClick = { navController.navigateToTab(Details) },
            icon = { Icon(Icons.Default.Info, contentDescription = "Details") },
            label = { Text("Details") }
        )
        NavigationBarItem(
            selected = destination?.hasRoute<Settings>() == true,
            onClick = { navController.navigateToTab(Settings) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    navController: NavHostController,
    title: String,
    isLocating: Boolean,
    onNearMeClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val isHome = navBackStackEntry?.destination?.hasRoute<Home>() == true
    val isSearch = navBackStackEntry?.destination?.hasRoute<Search>() == true
    TopAppBar(
        navigationIcon = {
            if (!isHome) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        },
        title = { Text(if (isSearch) "Search" else title) },
        actions = {
            // Spinner instead of the icon while the phone's location is being found
            IconButton(onClick = onNearMeClick, enabled = !isLocating) {
                if (isLocating) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.NearMe, contentDescription = "Use my location")
                }
            }
            // No search button on the search screen itself
            if (!isSearch) {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Default.Search, contentDescription = "Search location")
                }
            }
        }
    )
}

// Removes everything above Home, then opens the tab. Back from any tab goes to Home.
// No saveState/restoreState: they brought back a day's details that had been opened
// inside a tab, so tapping Home or Forecast from there did nothing.
private fun NavController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
    }
}

