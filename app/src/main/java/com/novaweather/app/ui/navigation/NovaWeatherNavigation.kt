package com.novaweather.app.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.novaweather.app.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.novaweather.app.ui.screens.WeatherScreen
import com.novaweather.app.ui.screens.ForecastScreen
import com.novaweather.app.ui.screens.CitiesScreen
import com.novaweather.app.ui.screens.SettingsScreen
import com.novaweather.app.ui.viewmodel.WeatherViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun NovaWeatherNavigation(viewModel: WeatherViewModel) {

    val navController = rememberNavController()
    val context = LocalContext.current

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                viewModel.useCurrentLocation()
            } else {
                viewModel.onLocationPermissionDenied()
            }
        }

    val requestLocation: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            viewModel.useCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    val backStackEntry by
        navController.currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color(0xFF21133D),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF21133D)
            ) {
                Screen.entries.forEach { screen ->

                    NavigationBarItem(
                        selected = currentRoute == screen.route,

                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(
                                    navController.graph
                                        .findStartDestination().id
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },

                        icon = {
                            Text(
                                screen.symbol,
                                fontSize = 24.sp
                            )
                        },

                        label = {
                            Text(
                                stringResource(
                                    when (screen) {
                                        Screen.HOME -> R.string.nav_home
                                        Screen.FORECAST -> R.string.nav_forecast
                                        Screen.CITIES -> R.string.nav_cities
                                        Screen.SETTINGS -> R.string.nav_settings
                                    }
                                )
                            )
                        },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = Color(0xFF6842A9),
                            unselectedIconColor = Color(0xFFE9D5FF),
                            unselectedTextColor = Color(0xFFE9D5FF)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.HOME.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {

            composable(Screen.HOME.route) {
                WeatherScreen(
                    state = state,
                    onRefresh = viewModel::refresh,
                    onUseLocation = requestLocation
                )
            }

            composable(Screen.FORECAST.route) {
                ForecastScreen(
                    state = state,
                    onRefresh = viewModel::refresh
                )
            }

            composable(Screen.CITIES.route) {
                CitiesScreen(
                    state = state,
                    onSearch = viewModel::onSearchQueryChange,
                    onSetFavorite = viewModel::setFavorite,
                    onSelectCity = { city ->
                        viewModel.selectCity(city)

                        navController.navigate(Screen.HOME.route) {
                            popUpTo(Screen.HOME.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.SETTINGS.route) {
                SettingsScreen(
                    state = state,
                    onTemperatureUnitChange =
                        viewModel::setTemperatureUnit,
                    onLanguageChange = viewModel::setLanguage
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 28.sp
        )
    }
}
