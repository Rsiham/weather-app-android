package com.novaweather.app

import android.os.Bundle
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
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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
