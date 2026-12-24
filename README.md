# NovaWeather

### Your sky. Your day.

![Android](https://img.shields.io/badge/Android-Native-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF)
![Jetpack Compose](https://img.shields.io/badge/Jetpack-Compose-4285F4)
![API](https://img.shields.io/badge/API-26%2B-green)
![Tests](https://img.shields.io/badge/Tests-59_passed-brightgreen)
[![Android CI](https://github.com/Rsiham/weather-app-android/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Rsiham/weather-app-android/actions/workflows/android-ci.yml)


## Download & Try

[![Download APK](https://img.shields.io/badge/Download-Android_APK-6842A9?style=for-the-badge&logo=android)](https://github.com/Rsiham/weather-app-android/releases/tag/v1.0.0)

Try NovaWeather on your Android device.

- Version: 1.0.0
- APK size: approximately 16 MB
- Minimum Android version: Android 8.0
- No account or API key required

Debug-signed APK for portfolio demonstration.

## Overview

NovaWeather is a native Android weather application
built with Kotlin and Jetpack Compose.

It combines international weather forecasts, location-based
services, persistent user preferences and a responsive,
bilingual interface.

The project demonstrates modern Android development,
MVVM architecture, asynchronous programming, local
persistence, automated testing and continuous integration.

## Features

### Weather

- Current weather conditions
- International city search
- Seven-day weather forecasts
- Hourly temperature charts
- Feels-like temperature, humidity and wind speed
- Precipitation probability
- Dynamic day and night weather backgrounds
- Manual weather refresh
- Loading and error states

### Personalization

- Favorite cities stored locally with Room
- On-demand approximate geolocation
- Celsius and Fahrenheit temperature units
- English and French localization
- Light and dark themes
- Persistent preferences using DataStore
- Custom branding and splash screen
- Bottom navigation

### Engineering

- MVVM architecture
- Repository pattern
- Constructor dependency injection
- Reactive UI state with StateFlow
- Coroutine-based asynchronous operations
- Search debounce and cancellation
- DTO-to-domain model mapping
- Automated unit and integration tests
- GitHub Actions continuous integration

## Screenshots

| Current Weather | Forecast | City Search | Favorites |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/01-home.png" width="200" alt="Current weather"> | <img src="docs/screenshots/02-forecast.png" width="200" alt="Forecast"> | <img src="docs/screenshots/03-search.png" width="200" alt="City search"> | <img src="docs/screenshots/04-favorites.png" width="200" alt="Favorites"> |

| Settings | Light Mode | French Localization | Privacy |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/05-settings.png" width="200" alt="Settings"> | <img src="docs/screenshots/06-light-mode.png" width="200" alt="Light mode"> | <img src="docs/screenshots/07-french.png" width="200" alt="French localization"> | <img src="docs/screenshots/08-privacy.png" width="200" alt="Privacy"> |

Screenshots captured on a physical Google Pixel 9.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Repository Pattern |
| Navigation | Navigation Compose |
| Networking | Retrofit, Gson |
| Concurrency | Kotlin Coroutines |
| State Management | StateFlow |
| Local Database | Room, SQLite |
| Preferences | Jetpack DataStore |
| Location | Google Play Services Location |
| Weather Provider | Open-Meteo |
| Unit Testing | JUnit, Mockito, Coroutines Test |
| Integration Testing | AndroidJUnit4 |
| Build System | Gradle Kotlin DSL |
| CI | GitHub Actions |
| Security Scanning | Gitleaks |

## Architecture

The application separates presentation, business models
and data access to improve maintainability and testability.

```mermaid
flowchart TD
    UI[Jetpack Compose UI]
    VM[WeatherViewModel]
    STATE[WeatherUiState / StateFlow]
    WR[WeatherRepository]
    FR[FavoritesRepository]
    PR[PreferencesRepository]
    LR[LocationRepository]
    API[Retrofit / Gson]
    OM[Open-Meteo API]
    DB[Room / SQLite]
    DS[DataStore]
    GPS[Android Location Services]

    UI --> VM
    VM --> STATE
    STATE --> UI
    VM --> WR
    VM --> FR
    VM --> PR
    VM --> LR
    WR --> API
    API --> OM
    FR --> DB
    PR --> DS
    LR --> GPS
```

## Project Structure

```text
com.novaweather.app/
├── MainActivity.kt
├── data/
│   ├── local/
│   ├── model/
│   ├── remote/
│   └── repository/
├── domain/
│   └── model/
└── ui/
    ├── components/
    ├── navigation/
    ├── screens/
    ├── theme/
    └── viewmodel/
```

## Automated Testing

The project has 59 passing automated tests from
local validation.

| Test Suite | Tests |
|---|---:|
| TemperatureFormatterTest | 8 |
| UserPreferencesTest | 4 |
| WeatherRepositoryTest | 7 |
| WeatherForecastTest | 12 |
| WeatherViewModelTest | 12 |
| FavoriteCityDaoTest | 8 |
| PreferencesRepositoryTest | 7 |
| Android instrumentation smoke test | 1 |
| **Total** | **59** |

### Unit Tests

43 JVM tests validate:

- Temperature conversion
- Domain models and default preferences
- City search and API response mapping
- Daily and hourly forecast processing
- Missing data and network failures
- ViewModel state transitions
- Search debounce and cancellation
- Weather refresh

### Instrumented Tests

16 Android tests were validated on a physical
Google Pixel 9.

They cover:

- Room database operations
- Duplicate prevention
- Favorite city ordering
- DataStore preference updates
- Preference persistence after reopening storage

### Run Tests

```bash
./gradlew testDebugUnitTest
```

With an Android device connected:

```bash
./gradlew connectedDebugAndroidTest
```

## Continuous Integration

GitHub Actions automatically runs on pushes and
pull requests targeting the main branch.

The pipeline performs:

1. Java and Android SDK configuration
2. Gradle dependency setup
3. JVM unit tests
4. Debug APK compilation
5. Android Lint analysis
6. Test and lint report publication
7. Debug APK artifact publication

Instrumented tests are currently executed locally
on a physical Android device.

[View CI workflows](https://github.com/Rsiham/weather-app-android/actions)

## Security and Privacy

- HTTPS weather API requests
- Cleartext HTTP traffic disabled
- Approximate location permission only
- No background location permission
- No account required
- No API key required
- Local storage of favorites and preferences
- Application data excluded from Android backups
- Sensitive files excluded from Git
- Git history scanned with Gitleaks
- Bilingual privacy information inside the application

See [Privacy Policy](PRIVACY.md) for details.

## Getting Started

### Requirements

- Android Studio compatible with AGP 9.4.1
- JDK 25 for the Gradle daemon
- Android SDK 37.0
- Android device or emulator with API 26 or later

### Installation

```bash
git clone https://github.com/Rsiham/weather-app-android.git
cd weather-app-android
./gradlew assembleDebug
```

Open the project in Android Studio and synchronize
the Gradle dependencies.

To install on a connected Android device:

```bash
./gradlew installDebug
```

No API key or external account is required.

## Build Configuration

| Component | Version |
|---|---|
| Minimum Android API | 26 |
| Compile SDK | 37 |
| Target SDK | 37 |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| Room | 2.8.4 |
| Retrofit | 2.11.0 |
| DataStore | 1.1.7 |
| Application Version | 1.0 |

## Future Improvements

- Offline weather caching
- Home screen weather widgets
- Additional weather metrics
- Automated instrumented tests in CI
- Code coverage reporting

## Weather Data

Weather forecasts and geocoding data are provided by
[Open-Meteo](https://open-meteo.com/).

## Author

**Siham Rafai**

Full-Stack & Mobile Developer  
Montreal, Quebec, Canada

[GitHub Profile](https://github.com/Rsiham)

### Other Portfolio Projects

- [NovaCRM](https://github.com/Rsiham/nova-crm) — Full-stack CRM application built with React, TypeScript, Spring Boot and PostgreSQL.
- [Khallik Dima Zen](https://khallik-dima-zen.netlify.app/) — Cross-platform wellness application.

---

Designed and developed by Siham Rafai.
