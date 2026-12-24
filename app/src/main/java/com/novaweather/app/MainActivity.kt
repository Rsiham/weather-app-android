package com.novaweather.app

import android.os.Bundle
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import com.novaweather.app.domain.model.AppLanguage
import com.novaweather.app.domain.model.AppTheme
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novaweather.app.ui.navigation.NovaWeatherNavigation
import com.novaweather.app.ui.theme.NovaWeatherTheme
import com.novaweather.app.ui.viewmodel.WeatherViewModel

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val viewModel: WeatherViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.preferencesLoaded, state.preferences.language) {
                if (state.preferencesLoaded) {
                    val tag = when (state.preferences.language) {
                        AppLanguage.ENGLISH -> "en"
                        AppLanguage.FRENCH -> "fr"
                    }

                    val locales = LocaleListCompat.forLanguageTags(tag)

                    if (AppCompatDelegate.getApplicationLocales() != locales) {
                        AppCompatDelegate.setApplicationLocales(locales)
                    }
                }
            }

            val darkTheme =
                state.preferences.theme == AppTheme.DARK

            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme)
                    SystemBarStyle.dark(Color.TRANSPARENT)
                else
                    SystemBarStyle.light(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    )

                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            NovaWeatherTheme(darkTheme = darkTheme) {
                NovaWeatherNavigation(viewModel)
            }
        }
    }
}
