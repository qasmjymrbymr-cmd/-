package com.example

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.WeatherViewModel
import com.example.ui.screens.LocationsExplorerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WeatherDashboardScreen
import com.example.ui.theme.AjwaaWeatherTheme

private const val ROUTE_WEATHER_DASHBOARD = "weather_dashboard"
private const val ROUTE_LOCATIONS_EXPLORER = "locations_explorer"
private const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            AjwaaWeatherTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AjwaaApp()
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun AjwaaApp(
    viewModel: WeatherViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
    val detectionBanner by viewModel.detectionBanner.collectAsStateWithLifecycle()
    val explorerState by viewModel.explorerState.collectAsStateWithLifecycle()
    val promptPermissionOnStart by viewModel.shouldPromptPermissionOnStart.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onLocationPermissionResult(granted)
    }

    LaunchedEffect(promptPermissionOnStart) {
        if (promptPermissionOnStart) {
            viewModel.consumeInitialPermissionPrompt()
            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val openLocationSettings: () -> Unit = {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    NavHost(
        navController = navController,
        startDestination = ROUTE_WEATHER_DASHBOARD,
    ) {
        composable(ROUTE_WEATHER_DASHBOARD) {
            WeatherDashboardScreen(
                weatherState = weatherState,
                settings = settings,
                savedLocations = savedLocations,
                detectionBanner = detectionBanner,
                onOpenExplorer = {
                    navController.navigate(ROUTE_LOCATIONS_EXPLORER)
                },
                onOpenSettings = {
                    navController.navigate(ROUTE_SETTINGS)
                },
                onAutoDetectLocation = {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                onRefreshWeather = {
                    viewModel.refreshCurrentWeather()
                },
                onToggleSave = { place, snapshot ->
                    viewModel.toggleSaveLocation(place, snapshot)
                },
                onSelectSavedPlace = { place ->
                    viewModel.selectPlace(place)
                },
                onOpenLocationSettings = openLocationSettings,
                onDismissBanner = {
                    viewModel.dismissDetectionError()
                },
            )
        }

        composable(ROUTE_LOCATIONS_EXPLORER) {
            LocationsExplorerScreen(
                explorerState = explorerState,
                savedLocations = savedLocations,
                settings = settings,
                detectionBanner = detectionBanner,
                onBack = {
                    navController.popBackStack()
                },
                onAutoDetectLocation = {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    navController.popBackStack()
                },
                onSearchQueryChange = viewModel::updateSearchQuery,
                onCountryFilterChange = viewModel::updateCountryFilter,
                onGovernorateFilterChange = viewModel::updateGovernorateFilter,
                onSelectCountry = viewModel::selectCountry,
                onSelectGovernorate = viewModel::selectGovernorate,
                onSelectPlace = { place ->
                    viewModel.selectPlace(place)
                    navController.popBackStack()
                },
                onDeleteSavedLocation = viewModel::deleteSavedLocation,
                onExplorerBack = viewModel::navigateExplorerBack,
                onResetToCountries = viewModel::resetExplorerToCountries,
                onOpenLocationSettings = openLocationSettings,
            )
        }

        composable(ROUTE_SETTINGS) {
            SettingsScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onTemperatureUnitChange = viewModel::setTemperatureUnit,
                onWindUnitChange = viewModel::setWindUnit,
                onPressureUnitChange = viewModel::setPressureUnit,
                onAutoDetectToggle = viewModel::setAutoDetectOnLaunch,
                onClearCache = viewModel::clearWeatherCache,
            )
        }
    }
}
