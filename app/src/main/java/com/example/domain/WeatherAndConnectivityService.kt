package com.example.domain

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class LiveWeatherReport(
    val locationLabel: String,
    val temperatureC: Double,
    val precipitationMm: Double,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val riskLevel: WeatherRiskLevel,
    val safetyAdvice: String,
    val fetchedAtMillis: Long = System.currentTimeMillis(),
    val source: String = "Open-Meteo Public Weather API"
)

enum class WeatherRiskLevel(val label: String) {
    LOW("Low Risk"),
    MODERATE("Caution"),
    HIGH("High Delivery Risk")
}

object ConnectivityMonitor {
    fun isCurrentlyOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun observeIsOnline(context: Context): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(false)
            close()
            return@callbackFlow
        }
        trySend(isCurrentlyOnline(context))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(isCurrentlyOnline(context))
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }
        }

        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching { cm.registerNetworkCallback(req, callback) }
        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }
}

/**
 * Real weather API client backed by Open-Meteo (free public API, no API key required).
 * Never fabricates live weather data when offline or when API fails.
 */
object WeatherApiClient {

    suspend fun fetchCurrentWeather(
        latitude: Double,
        longitude: Double,
        locationLabel: String
    ): Result<LiveWeatherReport> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,precipitation,weather_code,wind_speed_10m" +
                "&timezone=auto"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Weather service returned HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val current = json.getJSONObject("current")
            val temp = current.optDouble("temperature_2m", 0.0)
            val precip = current.optDouble("precipitation", 0.0)
            val wind = current.optDouble("wind_speed_10m", 0.0)
            val wCode = current.optInt("weather_code", 0)

            val (cond, risk, advice) = classifyWeather(wCode, temp, precip, wind)
            LiveWeatherReport(
                locationLabel = locationLabel,
                temperatureC = temp,
                precipitationMm = precip,
                windSpeedKmh = wind,
                weatherCode = wCode,
                conditionLabel = cond,
                riskLevel = risk,
                safetyAdvice = advice
            )
        }
    }

    private fun classifyWeather(
        code: Int,
        tempC: Double,
        precipMm: Double,
        windKmh: Double
    ): Triple<String, WeatherRiskLevel, String> = when {
        code in listOf(95, 96, 99) -> Triple(
            "Thunderstorm Warning",
            WeatherRiskLevel.HIGH,
            "Avoid riding during lightning. Pause orders and shelter inside a sturdy building away from trees and poles."
        )
        code in listOf(65, 82) || precipMm >= 7.5 -> Triple(
            "Heavy Rain Alert",
            WeatherRiskLevel.HIGH,
            "High slip & waterlogging risk. Slow down, increase braking distance, and protect phone/battery from water."
        )
        code in listOf(45, 48) -> Triple(
            "Fog / Low Visibility",
            WeatherRiskLevel.MODERATE,
            "Keep headlights/reflectors active, reduce speed, and watch closely for stalled vehicles."
        )
        code in listOf(51, 53, 55, 61, 63, 80, 81) || precipMm > 0.2 -> Triple(
            "Rain / Wet Roads",
            WeatherRiskLevel.MODERATE,
            "Roads may be slippery. Wear rain gear and avoid flooded underpasses or sharp cornering."
        )
        windKmh >= 40.0 -> Triple(
            "Strong Wind Warning",
            WeatherRiskLevel.MODERATE,
            "Watch for crosswinds on flyovers and falling branches."
        )
        tempC >= 39.0 -> Triple(
            "Extreme Heat Advisory",
            WeatherRiskLevel.HIGH,
            "Drink water regularly, take shaded breaks between shifts, and monitor for dizziness or exhaustion."
        )
        code in listOf(0, 1) -> Triple(
            "Clear / Mainly Clear",
            WeatherRiskLevel.LOW,
            "Good road visibility. Keep helmet visor clean and stay hydrated."
        )
        else -> Triple(
            "Cloudy / Overcast",
            WeatherRiskLevel.LOW,
            "Moderate riding conditions. Carry light rain gear if skies darken."
        )
    }
}
