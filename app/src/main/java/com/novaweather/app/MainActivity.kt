package com.novaweather.app

import android.os.Bundle
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novaweather.app.ui.screens.WeatherScreen
import com.novaweather.app.ui.theme.NovaWeatherTheme
import com.novaweather.app.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            NovaWeatherTheme {
                val viewModel: WeatherViewModel = viewModel()
                val state by viewModel.uiState
                    .collectAsStateWithLifecycle()

                WeatherScreen(
                    state = state,
                    onSearch = viewModel::onSearchQueryChange,
                    onSelectCity = viewModel::selectCity,
                    onRefresh = viewModel::refresh
                )
            }
        }
    }
}
