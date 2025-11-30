package dr.dcr.bestwalkday.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dr.dcr.bestwalkday.data.GeocodingResponse
import dr.dcr.bestwalkday.data.NetworkModule
import dr.dcr.bestwalkday.data.WeatherRepository
import dr.dcr.bestwalkday.data.WeatherResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val isLoading: Boolean = false,
    val weatherData: WeatherResponse? = null,
    val error: String? = null,
    val location: Pair<Double, Double>? = null,
    val selectedLocationName: String? = null,
    val useMetric: Boolean = true,
    val isDarkMode: Boolean = true
)

data class LocationSearchState(
    val query: String = "",
    val suggestions: List<GeocodingResponse> = emptyList(),
    val isSearching: Boolean = false,
    val showSuggestions: Boolean = false
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WeatherRepository(
        NetworkModule.weatherApi,
        NetworkModule.geocodingApi,
        application
    )
    
    private val sharedPreferences: SharedPreferences = application.getSharedPreferences(
        "app_preferences",
        Context.MODE_PRIVATE
    )
    
    private val _uiState = MutableStateFlow(
        WeatherUiState(
            isDarkMode = sharedPreferences.getBoolean("dark_mode", true)
        )
    )
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()
    
    private val _locationSearchState = MutableStateFlow(LocationSearchState())
    val locationSearchState: StateFlow<LocationSearchState> = _locationSearchState.asStateFlow()
    
    private var searchJob: Job? = null
    
    init {
        loadWeatherWithCurrentLocation()
    }
    
    fun loadWeatherWithCurrentLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Try to get current location
                val location = repository.getCurrentLocation()
                
                if (location != null) {
                    loadWeatherForLocation(location.first, location.second, null)
                } else {
                    // Fallback to default location (New York) if location access fails
                    val defaultLat = 40.7128
                    val defaultLon = -74.0060
                    loadWeatherForLocation(defaultLat, defaultLon, "New York, US")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error: ${e.message}"
                )
            }
        }
    }
    
    fun loadWeatherForLocation(latitude: Double, longitude: Double, locationName: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val result = repository.getWeatherForecast(latitude, longitude)
                result.onSuccess { weatherResponse ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        weatherData = weatherResponse,
                        location = Pair(latitude, longitude),
                        selectedLocationName = locationName ?: "${weatherResponse.city.name}, ${weatherResponse.city.country}"
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load weather: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error: ${e.message}"
                )
            }
        }
    }
    
    fun onLocationQueryChange(query: String) {
        _locationSearchState.value = _locationSearchState.value.copy(
            query = query,
            showSuggestions = query.isNotBlank()
        )
        
        // Cancel previous search
        searchJob?.cancel()
        
        if (query.isBlank()) {
            _locationSearchState.value = _locationSearchState.value.copy(
                suggestions = emptyList(),
                isSearching = false
            )
            return
        }
        
        // Debounce search
        searchJob = viewModelScope.launch {
            delay(300) // Wait 300ms after user stops typing
            _locationSearchState.value = _locationSearchState.value.copy(isSearching = true)
            
            val result = repository.searchLocations(query)
            result.onSuccess { locations ->
                _locationSearchState.value = _locationSearchState.value.copy(
                    suggestions = locations,
                    isSearching = false,
                    showSuggestions = locations.isNotEmpty()
                )
            }.onFailure {
                _locationSearchState.value = _locationSearchState.value.copy(
                    suggestions = emptyList(),
                    isSearching = false,
                    showSuggestions = false
                )
            }
        }
    }
    
    fun selectLocation(location: GeocodingResponse) {
        val locationName = buildString {
            append(location.name)
            location.state?.let { append(", $it") }
            append(", ${location.country}")
        }
        
        _locationSearchState.value = _locationSearchState.value.copy(
            query = locationName,
            showSuggestions = false,
            suggestions = emptyList()
        )
        
        loadWeatherForLocation(location.lat, location.lon, locationName)
    }
    
    fun dismissSuggestions() {
        _locationSearchState.value = _locationSearchState.value.copy(showSuggestions = false)
    }
    
    fun retry() {
        val currentLocation = _uiState.value.location
        if (currentLocation != null) {
            loadWeatherForLocation(
                currentLocation.first,
                currentLocation.second,
                _uiState.value.selectedLocationName
            )
        } else {
            loadWeatherWithCurrentLocation()
        }
    }
    
    fun toggleUnits() {
        _uiState.value = _uiState.value.copy(useMetric = !_uiState.value.useMetric)
    }
    
    fun toggleDarkMode() {
        val newDarkMode = !_uiState.value.isDarkMode
        _uiState.value = _uiState.value.copy(isDarkMode = newDarkMode)
        sharedPreferences.edit {
            putBoolean("dark_mode", newDarkMode)
        }
    }
}

