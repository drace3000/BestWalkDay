# Best Walk Day - Weather Forecast App

An Android app that displays a 7-day weather forecast to help you find the best day for walking.

## Features

- 🌤️ 7-day weather forecast
- 📍 Automatic location detection (with fallback)
- 🌡️ Temperature, humidity, and wind speed information
- 📱 Modern Material Design 3 UI

## Setup Instructions

### 1. Get an OpenWeatherMap API Key

1. Visit [OpenWeatherMap](https://openweathermap.org/api)
2. Sign up for a free account
3. Navigate to API keys section
4. Copy your API key

### 2. Add Your API Key

Open `app/src/main/java/dr/dcr/bestwalkday/data/WeatherRepository.kt` and replace `YOUR_API_KEY_HERE` with your actual API key:

```kotlin
private val apiKey = "YOUR_ACTUAL_API_KEY_HERE"
```

### 3. Build and Run

The app will automatically:
- Request location permissions
- Fetch weather data for your current location
- Display a 7-day forecast with daily weather conditions

## Permissions

The app requires the following permissions:
- `INTERNET` - To fetch weather data
- `ACCESS_FINE_LOCATION` - To get your current location
- `ACCESS_COARSE_LOCATION` - Alternative location permission

## Technologies Used

- **Jetpack Compose** - Modern Android UI toolkit
- **Retrofit** - HTTP client for API calls
- **OkHttp** - HTTP client library
- **Gson** - JSON parsing
- **ViewModel** - Architecture component for data management
- **Google Play Services Location** - Location services

## API

This app uses the [OpenWeatherMap API](https://openweathermap.org/api) for weather data. The free tier includes:
- 5-day/3-hour forecast
- Current weather data
- 1,000 API calls per day

