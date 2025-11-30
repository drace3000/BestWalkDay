package dr.dcr.bestwalkday.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dr.dcr.bestwalkday.data.City
import dr.dcr.bestwalkday.data.Coordinates
import dr.dcr.bestwalkday.data.ForecastItem
import dr.dcr.bestwalkday.data.MainWeather
import dr.dcr.bestwalkday.data.Weather
import dr.dcr.bestwalkday.data.WeatherResponse
import dr.dcr.bestwalkday.data.Wind
import dr.dcr.bestwalkday.ui.LocationAutocomplete
import dr.dcr.bestwalkday.ui.theme.BestWalkDayTheme
import dr.dcr.bestwalkday.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Composable
fun AnimatedWeatherIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    size: androidx.compose.ui.unit.Dp,
    animationType: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather_icon_animation")
    
    when (animationType) {
        "rotate" -> {
            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 3000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "rotation"
            )
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(size)
                    .rotate(rotation)
            )
        }
        "pulse" -> {
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.9f,
                targetValue = 1.1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse"
            )
            Box(contentAlignment = Alignment.Center) {
                // Cloud representation using multiple icons
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier
                        .size(size)
                        .scale(scale)
                )
            }
        }
        else -> {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(size)
            )
        }
    }
}

@Composable
fun CloudWithLightningIcon(
    tint: Color,
    size: androidx.compose.ui.unit.Dp
) {
    Box(contentAlignment = Alignment.Center) {
        // Using Warning icon as cloud/storm representation - animated
        val infiniteTransition = rememberInfiniteTransition(label = "storm_animation")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "storm_flash"
        )
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "storm_pulse"
        )
        
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Bad weather - Storm",
            tint = tint.copy(alpha = alpha),
            modifier = Modifier
                .size(size)
                .scale(scale)
        )
    }
}

@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Title bar with animated weather icons - Centered
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Bad weather icon (Cloud with lightning) - Animated
            CloudWithLightningIcon(
                tint = MaterialTheme.colorScheme.error,
                size = 32.dp
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = "Yulia's Best Walk Day",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Good weather icon (Sun/Star) - Animated rotating
            AnimatedWeatherIcon(
                icon = Icons.Default.Star,
                contentDescription = "Good weather - Sun",
                tint = MaterialTheme.colorScheme.primary,
                size = 32.dp,
                animationType = "rotate"
            )
        }
        
        // Metric/Imperial and Dark Mode Toggles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Metric/Imperial Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.useMetric) "°C" else "°F",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Switch(
                    checked = !uiState.useMetric,
                    onCheckedChange = { viewModel.toggleUnits() }
                )
            }
            
            // Dark Mode Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.isDarkMode) "🌙" else "☀️",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Switch(
                    checked = uiState.isDarkMode,
                    onCheckedChange = { viewModel.toggleDarkMode() }
                )
            }
        }
        
        // Location Autocomplete
        LocationAutocomplete(
            viewModel = viewModel,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
        
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            uiState.error != null -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.error ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Button(onClick = { viewModel.retry() }) {
                        Text("Retry")
                    }
                }
            }
            
            uiState.weatherData != null -> {
                WeatherContent(
                    weatherData = uiState.weatherData!!,
                    locationName = uiState.selectedLocationName,
                    useMetric = uiState.useMetric,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun WeatherContent(
    weatherData: dr.dcr.bestwalkday.data.WeatherResponse,
    locationName: String? = null,
    useMetric: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Group forecasts by day
    val dailyForecasts = groupForecastsByDay(weatherData.forecastList)
    
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // City name header
        item {
            Text(
                text = locationName ?: "${weatherData.city.name}, ${weatherData.city.country}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        
        // Weather day cards
        items(dailyForecasts) { dayForecast ->
            WeatherDayCard(
                dayForecast = dayForecast,
                useMetric = useMetric
            )
        }
    }
}

@Composable
fun WeatherDayCard(
    dayForecast: DayForecast,
    useMetric: Boolean = true
) {
    val gradientBrush = getWalkScoreGradient(dayForecast.walkScore)
    val averageColor = getWalkScoreAverageColor(dayForecast.walkScore)
    val textColor = getTextColorForBackground(averageColor)
    val secondaryTextColor = getSecondaryTextColorForBackground(averageColor)
    
    // Check if theme is light by comparing background color brightness
    val isLightTheme = MaterialTheme.colorScheme.background.red > 0.5f
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isLightTheme) 2.dp else 4.dp
        ),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientBrush)
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Date header
            Text(
                text = dayForecast.date,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Weather details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Temperature
                    Text(
                        text = "${formatTemperature(dayForecast.maxTemp, useMetric)} / ${formatTemperature(dayForecast.minTemp, useMetric)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    
                    // Weather description
                    Text(
                        text = dayForecast.description.replaceFirstChar { 
                            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryTextColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    // Humidity
                    Text(
                        text = "Humidity: ${dayForecast.humidity}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryTextColor
                    )
                    
                    // Wind speed
                    Text(
                        text = "Wind: ${formatWindSpeed(dayForecast.windSpeed, useMetric)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryTextColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    Text(
                        text = "Rain chance: ${dayForecast.rainChance}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryTextColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Walking score",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${dayForecast.walkScore}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                
                LinearProgressIndicator(
                    progress = { dayForecast.walkScore / 100f },
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f),
                    color = textColor.copy(alpha = 0.9f),
                    trackColor = textColor.copy(alpha = 0.2f)
                )
            }
            
            // Humorous weather message
            if (dayForecast.weatherMessage.isNotEmpty()) {
                Text(
                    text = dayForecast.weatherMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryTextColor,
                    modifier = Modifier.padding(top = 8.dp),
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
        }
    }
}

data class DayForecast(
    val date: String,
    val maxTemp: Double,
    val minTemp: Double,
    val description: String,
    val humidity: Int,
    val windSpeed: Double,
    val rainChance: Int,
    val walkScore: Int,
    val weatherMessage: String = ""
)

fun groupForecastsByDay(forecastList: List<ForecastItem>): List<DayForecast> {
    val grouped = forecastList.groupBy { forecast ->
        val date = Date(forecast.dateTime * 1000)
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
    }
    
    return grouped.toSortedMap().map { (dateStr, forecasts) ->
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)!!
        val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        val formattedDate = dateFormat.format(date)
        
        val maxTemp = forecasts.maxOfOrNull { it.main.tempMax } ?: 0.0
        val minTemp = forecasts.minOfOrNull { it.main.tempMin } ?: 0.0
        val avgTemp = forecasts.map { it.main.temperature }.average()
        val avgHumidity = forecasts.map { it.main.humidity }.average().toInt()
        val avgWindSpeed = forecasts.map { it.wind.speed }.average()
        val avgRainChance = forecasts.map { it.precipitationProbability ?: 0.0 }
            .average()
            .coerceIn(0.0, 1.0)
        val rainChancePercent = (avgRainChance * 100).roundToInt()
        val walkScore = calculateWalkScore(avgTemp, avgRainChance, avgWindSpeed)
        
        // Get the most common weather description for the day
        val mostCommonWeather = forecasts
            .groupBy { it.weather.firstOrNull()?.description ?: "Unknown" }
            .maxByOrNull { it.value.size }
            ?.key ?: "Unknown"
        
        // Generate humorous weather message
        val weatherMessage = generateHumorousMessage(
            walkScore = walkScore,
            temp = avgTemp,
            rainChance = avgRainChance,
            windSpeed = avgWindSpeed,
            description = mostCommonWeather
        )
        
        DayForecast(
            date = formattedDate,
            maxTemp = maxTemp,
            minTemp = minTemp,
            description = mostCommonWeather,
            humidity = avgHumidity,
            windSpeed = avgWindSpeed,
            rainChance = rainChancePercent,
            walkScore = walkScore,
            weatherMessage = weatherMessage
        )
    }.take(7) // Limit to 7 days
}

private fun calculateWalkScore(
    avgTemp: Double,
    rainChance: Double,
    avgWindSpeed: Double
): Int {
    val temperatureScore = calculateTemperatureScore(avgTemp)
    val rainScore = (1 - rainChance.coerceIn(0.0, 1.0)) * 100
    val windScore = calculateWindScore(avgWindSpeed)
    
    val weightedScore = (temperatureScore * 0.45) +
        (rainScore * 0.35) +
        (windScore * 0.20)
    
    return weightedScore.roundToInt().coerceIn(0, 100)
}

private fun calculateTemperatureScore(tempCelsius: Double): Double {
    val optimalTemperature = 21.0
    val comfortableSpread = 12.0 // Comfortable range ~9°C to 33°C
    val distanceFromOptimal = (tempCelsius - optimalTemperature).absoluteValue
    val clampedDistance = distanceFromOptimal.coerceAtMost(comfortableSpread)
    
    return ((comfortableSpread - clampedDistance) / comfortableSpread) * 100
}

private fun calculateWindScore(windSpeed: Double): Double {
    val idealWind = 3.0 // Calm breeze keeps riders cool
    val maxComfortWind = 12.0 // Beyond this becomes tough for casual riders
    
    return when {
        windSpeed <= idealWind -> 100.0
        windSpeed >= maxComfortWind -> 0.0
        else -> ((maxComfortWind - windSpeed) / (maxComfortWind - idealWind)) * 100
    }
}

private fun getWalkScoreGradient(score: Int): Brush {
    return when {
        score >= 80 -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF4CAF50), // Vibrant Green
                Color(0xFF66BB6A), // Lighter Green
                Color(0xFF81C784)  // Even Lighter Green
            )
        )
        score >= 60 -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF66BB6A), // Light Green
                Color(0xFF81C784), // Lighter Green
                Color(0xFFA5D6A7)  // Very Light Green
            )
        )
        score >= 40 -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFC107), // Vibrant Yellow
                Color(0xFFFFD54F), // Lighter Yellow
                Color(0xFFFFE082)  // Very Light Yellow
            )
        )
        score >= 20 -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF9800), // Vibrant Orange
                Color(0xFFFFB74D), // Lighter Orange
                Color(0xFFFFCC80)  // Very Light Orange
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFEF5350), // Vibrant Red
                Color(0xFFE57373), // Lighter Red
                Color(0xFFEF9A9A)  // Very Light Red
            )
        )
    }
}

// Helper function to get average color for contrast calculation
private fun getWalkScoreAverageColor(score: Int): Color {
    return when {
        score >= 80 -> Color(0xFF66BB6A) // Average of green gradient
        score >= 60 -> Color(0xFF81C784) // Average of light green gradient
        score >= 40 -> Color(0xFFFFD54F) // Average of yellow gradient
        score >= 20 -> Color(0xFFFFB74D) // Average of orange gradient
        else -> Color(0xFFE57373) // Average of red gradient
    }
}

// Calculate luminance to determine if background is light or dark
private fun Color.isLight(): Boolean {
    val luminance = 0.299 * red + 0.587 * green + 0.114 * blue
    return luminance > 0.5
}

// Get appropriate text color based on background
private fun getTextColorForBackground(backgroundColor: Color): Color {
    return if (backgroundColor.isLight()) {
        Color(0xFF212121) // Dark text for light backgrounds
    } else {
        Color(0xFFFFFFFF) // White text for dark backgrounds
    }
}

// Get secondary text color (for less important text)
private fun getSecondaryTextColorForBackground(backgroundColor: Color): Color {
    return if (backgroundColor.isLight()) {
        Color(0xFF616161) // Darker gray for light backgrounds
    } else {
        Color(0xFFE0E0E0) // Light gray for dark backgrounds
    }
}

// Conversion functions
fun celsiusToFahrenheit(celsius: Double): Double {
    return (celsius * 9 / 5) + 32
}

fun metersPerSecondToMph(mps: Double): Double {
    return mps * 2.23694
}

fun formatTemperature(temp: Double, useMetric: Boolean): String {
    return if (useMetric) {
        "${temp.toInt()}°C"
    } else {
        "${celsiusToFahrenheit(temp).toInt()}°F"
    }
}

fun formatWindSpeed(speed: Double, useMetric: Boolean): String {
    return if (useMetric) {
        "${String.format("%.1f", speed)} m/s"
    } else {
        "${String.format("%.1f", metersPerSecondToMph(speed))} mph"
    }
}

private fun generateHumorousMessage(
    walkScore: Int,
    temp: Double,
    rainChance: Double,
    windSpeed: Double,
    description: String
): String {
    // Different message categories based on conditions
    val messages = mutableListOf<String>()
    
    // Temperature-based messages
    when {
        temp < 0 -> messages.addAll(listOf(
            "🥶 Your face will freeze mid-smile!",
            "❄️ Perfect weather for penguins, not humans!",
            "🧊 Bring hot cocoa... in a thermos... wrapped in a blanket!",
            "🥶 Cold enough to make you reconsider your life choices!"
        ))
        temp < 10 -> messages.addAll(listOf(
            "🧥 Layer up like an onion!",
            "☕ Walking or running to the nearest coffee shop?",
            "🥶 Nippy enough to make your nose runny!",
            "🧣 Scarf weather alert!"
        ))
        temp > 35 -> messages.addAll(listOf(
            "🔥 Hot enough to fry an egg on the sidewalk!",
            "😰 Bring SPF 1000 and pray!",
            "🌡️ Even the sun needs a break from this heat!",
            "🥵 Walking or melting? Hard to tell!"
        ))
        temp > 28 -> messages.addAll(listOf(
            "☀️ Sunscreen required, sanity optional!",
            "😎 Great for working on that tan!",
            "🌞 The sun is flexing today!",
            "💦 Hydrate or diedrate!"
        ))
        temp in 18.0..28.0 -> messages.addAll(listOf(
            "👌 Goldilocks would approve!",
            "✨ Nature's sweet spot!",
            "😊 Perfect 'main character energy' weather!",
            "🌟 The weather gods smiled today!",
            "🎯 This is what weather should always be like!",
            "💯 Chef's kiss weather right here!",
            "🦋 Even butterflies are celebrating today!",
            "🌸 Mother Nature showing off!"
        ))
        temp in 10.0..18.0 -> messages.addAll(listOf(
            "🍂 Crisp and refreshing!",
            "😌 Light jacket weather = best weather!",
            "🌤️ Perfectly pleasant for a stroll!",
            "👍 Comfortable walking conditions ahead!",
            "🍃 Fresh air and good vibes!"
        ))
    }
    
    // Rain-based messages
    when {
        rainChance > 0.7 -> messages.addAll(listOf(
            "☔ Ducks called, they want you to join them!",
            "🌧️ Bring a boat, not an umbrella!",
            "💧 Wet socks guaranteed!",
            "🦆 Perfect day to practice your backstroke!"
        ))
        rainChance > 0.4 -> messages.addAll(listOf(
            "🌂 Umbrella: optional. Regret: certain!",
            "💦 50/50 chance of looking like a drowned rat!",
            "☔ Mother Nature feeling indecisive!",
            "🌦️ Weather playing Russian roulette!"
        ))
        rainChance < 0.2 -> messages.addAll(listOf(
            "☀️ Dry as a bone out there!",
            "🌤️ Zero rain, maximum fun!",
            "✨ Leave the umbrella at home!",
            "🎉 Rain-free zone activated!",
            "☀️ The sky is on your side today!"
        ))
    }
    
    // Wind-based messages
    when {
        windSpeed > 15 -> messages.addAll(listOf(
            "💨 Hold onto your toupee!",
            "🌬️ Free hair styling courtesy of Mother Nature!",
            "🍃 Walking backwards might be faster!",
            "💨 Your umbrella won't survive this!"
        ))
        windSpeed > 10 -> messages.addAll(listOf(
            "🌬️ Windswept and 'interesting' hair guaranteed!",
            "🍂 Time to test your aerodynamics!",
            "💨 Breezier than a fan convention!",
            "🌪️ Walking workout: difficulty level increased!"
        ))
        windSpeed < 3 -> messages.addAll(listOf(
            "🍃 Calm as a meditation retreat!",
            "🦋 Not even the leaves are moving!",
            "😌 Peaceful and still - perfection!",
            "🕊️ Serene vibes only!",
            "🧘 Zen-level calmness in the air!"
        ))
    }
    
    // Score-based messages
    if (walkScore >= 80) {
        messages.addAll(listOf(
            "🎉 No excuses today - get out there!",
            "🌈 Even your laziest friend can't complain!",
            "⭐ Weather so nice it should be illegal!",
            "🦋 Butterflies are jealous of this weather!",
            "🎊 Call in sick and enjoy this masterpiece!",
            "💎 Diamond-tier walking conditions!",
            "🏆 10/10 would walk again!",
            "✨ Your fitness tracker is begging you to go out!",
            "🌟 The universe is literally telling you to walk!",
            "🎯 Today's forecast: 100% chance of awesome!",
            "🔥 This weather is CHEF'S KISS!",
            "🎪 It's a walking party out there!",
            "🌺 Paradise found - and it's outside your door!",
            "🎭 Oscar-worthy weather performance!"
        ))
    } else if (walkScore >= 60) {
        messages.addAll(listOf(
            "👍 Pretty darn good out there!",
            "😊 Solid walking weather ahead!",
            "🌤️ Not perfect, but who's complaining?",
            "✌️ Good enough for government work!",
            "🙂 You could do worse!",
            "👌 Decent day for a stroll!"
        ))
    } else if (walkScore < 30) {
        messages.addAll(listOf(
            "🛋️ Netflix called, it's a sign!",
            "😴 Your couch misses you!",
            "📺 Great day for indoor hobbies!",
            "🏠 Home is where the comfort is!",
            "☕ Indoor coffee shop day!",
            "📚 Perfect reading weather (indoors)!"
        ))
    }
    
    // Weather description specific
    if (description.contains("snow", ignoreCase = true)) {
        messages.addAll(listOf(
            "⛄ Snowman building mandatory!",
            "❄️ Winter wonderland or frozen nightmare?",
            "🎿 Sledding > walking!"
        ))
    }
    if (description.contains("thunder", ignoreCase = true) || description.contains("storm", ignoreCase = true)) {
        messages.addAll(listOf(
            "⚡ Zeus is angry again!",
            "🌩️ Thor's having a bad day!",
            "⛈️ Nature's own drum solo!"
        ))
    }
    if (description.contains("fog", ignoreCase = true)) {
        messages.addAll(listOf(
            "🌫️ Silent Hill vibes!",
            "👻 Spooky atmosphere included!",
            "🕵️ Mystery walk edition!"
        ))
    }
    
    // Fallback messages if nothing specific triggered
    if (messages.isEmpty()) {
        messages.addAll(listOf(
            "🚶 Well, it's weather alright!",
            "🌍 Earth's atmosphere doing its thing!",
            "🤷 Weather: It exists!",
            "📅 Another day, another forecast!",
            "🌐 Classic weather moment!",
            "💭 The weather is... weathering!"
        ))
    }
    
    // Return a random message
    return messages.random()
}

@Preview(showBackground = true)
@Composable
fun WeatherScreenPreview_Success() {
    BestWalkDayTheme {
        val mockWeatherData = createMockWeatherData()
        WeatherContent(
            weatherData = mockWeatherData,
            locationName = "New York, US"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherScreenPreview_Loading() {
    BestWalkDayTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherDayCardPreview() {
    BestWalkDayTheme {
        WeatherDayCard(
            dayForecast = DayForecast(
                date = "Monday, January 15",
                maxTemp = 25.0,
                minTemp = 15.0,
                description = "clear sky",
                humidity = 60,
                windSpeed = 5.0,
                rainChance = 10,
                walkScore = 82,
                weatherMessage = "👌 Goldilocks would approve!"
            )
        )
    }
}

private fun createMockWeatherData(): WeatherResponse {
    val forecasts = (0..6).map { day ->
        ForecastItem(
            dateTime = System.currentTimeMillis() / 1000 + (day * 86400),
            main = MainWeather(
                temperature = 20.0 + day,
                feelsLike = 19.0 + day,
                tempMin = 15.0 + day,
                tempMax = 25.0 + day,
                humidity = 60,
                pressure = 1013
            ),
            weather = listOf(
                Weather(
                    id = 800,
                    main = "Clear",
                    description = "clear sky",
                    icon = "01d"
                )
            ),
            wind = Wind(speed = 5.0, degree = 180),
            precipitationProbability = 0.1,
            dateText = ""
        )
    }
    
    return WeatherResponse(
        forecastList = forecasts,
        city = City(
            id = 5128581,
            name = "New York",
            country = "US",
            coordinates = Coordinates(latitude = 40.7128, longitude = -74.0060)
        )
    )
}

