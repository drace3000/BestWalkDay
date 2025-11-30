package dr.dcr.bestwalkday.data

import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

class WeatherRepository(
    private val weatherApi: WeatherApi,
    private val geocodingApi: GeocodingApi,
    private val context: Context
) {
    // OpenWeatherMap API key
    private val apiKey = "7db216712de227fefbd008f3f5c93d0a"
    
    suspend fun getCurrentLocation(): Pair<Double, Double>? {
        return try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val cancellationTokenSource = CancellationTokenSource()
            
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await()
            
            location?.let { Pair(it.latitude, it.longitude) }
        } catch (e: Exception) {
            // Fallback to a default location (e.g., New York) if location access fails
            null
        }
    }
    
    suspend fun searchLocations(query: String): Result<List<GeocodingResponse>> {
        return try {
            if (query.isBlank()) {
                Result.success(emptyList())
            } else {
                val response = geocodingApi.searchLocations(query, limit = 5, apiKey)
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getWeatherForecast(latitude: Double, longitude: Double): Result<WeatherResponse> {
        return try {
            val response = weatherApi.getWeatherForecast(latitude, longitude, apiKey)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

