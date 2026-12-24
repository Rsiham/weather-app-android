# NovaWeather

Your sky. Your day.

NovaWeather is a native Android weather application
built with Kotlin and Jetpack Compose.

## Features

- Real-time weather information
- International city search
- Seven-day weather forecast
- Temperature and feels-like temperature
- Humidity and wind speed
- Day and night weather conditions
- Loading and error handling
- Manual weather refresh

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM Architecture
- Retrofit
- Gson
- Kotlin Coroutines
- StateFlow
- Open-Meteo API
- Gradle Kotlin DSL

## Architecture

The application separates UI, state management,
network communication and data models.

UI (Jetpack Compose)
    -> ViewModel (StateFlow)
    -> Repository
    -> Retrofit
    -> Open-Meteo API

## Getting Started

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle dependencies.
4. Run the application on an Android device.

Minimum Android version: API 26.

No API key is required.

## Project Status

Version 1: Core weather features implemented.
Tested on a physical Google Pixel 9.

## Roadmap

- Custom branding and splash screen
- Bottom navigation
- Dynamic weather backgrounds
- Hourly forecast charts
- Favorite cities with Room
- Automatic location detection
- Celsius and Fahrenheit settings
- French and English localization
- Light and dark themes

## Weather Data

Weather and geocoding data provided by
[Open-Meteo](https://open-meteo.com/).

## Author

Siham Rafai - Full-Stack & Mobile Developer

GitHub: https://github.com/Rsiham
