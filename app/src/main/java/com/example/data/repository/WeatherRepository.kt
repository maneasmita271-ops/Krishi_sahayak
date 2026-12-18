package com.example.data.repository

import android.util.Log
import com.example.data.model.AgriAlert
import com.example.data.model.AlertSeverity
import com.example.data.model.DailyForecast
import com.example.data.model.IndiaLocations
import com.example.data.model.WeatherSummary
import com.example.data.remote.GeocodingApiService
import com.example.data.remote.OpenMeteoResponse
import com.example.data.remote.WeatherApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

class WeatherRepository {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val weatherApi: WeatherApiService = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(WeatherApiService::class.java)

    private val geocodingApi: GeocodingApiService = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(GeocodingApiService::class.java)

    suspend fun fetchWeatherForDistrict(
        state: String,
        district: String,
        overrideLat: Double? = null,
        overrideLon: Double? = null
    ): Result<WeatherSummary> {
        return try {
            val (lat, lon) = if (overrideLat != null && overrideLon != null) {
                overrideLat to overrideLon
            } else {
                resolveDistrictCoordinates(state, district)
            }

            val response = weatherApi.getForecast(latitude = lat, longitude = lon)
            Result.success(mapResponseToSummary(state, district, "$district, $state", response))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch live weather from Open-Meteo", e)
            Result.failure(e)
        }
    }

    private suspend fun resolveDistrictCoordinates(state: String, district: String): Pair<Double, Double> {
        IndiaLocations.districtCoordinates[district]?.let { return it }
        return try {
            val geo = geocodingApi.searchLocation(name = "$district, India")
            val match = geo.results?.firstOrNull { it.country_code == "IN" } ?: geo.results?.firstOrNull()
            if (match != null) {
                match.latitude to match.longitude
            } else {
                IndiaLocations.coordinatesFor(state, district)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            IndiaLocations.coordinatesFor(state, district)
        }
    }

    private fun mapResponseToSummary(
        state: String,
        district: String,
        label: String,
        response: OpenMeteoResponse
    ): WeatherSummary {
        val current = response.current
        val daily = response.daily

        val days = mutableListOf<DailyForecast>()
        val times = daily?.time.orEmpty()
        for (i in times.indices) {
            val dateStr = times[i]
            val code = daily?.weatherCode?.getOrNull(i) ?: 0
            days.add(
                DailyForecast(
                    dateIso = dateStr,
                    dayLabel = formatDayLabel(dateStr, i),
                    minTempC = daily?.temperature2mMin?.getOrNull(i) ?: 0.0,
                    maxTempC = daily?.temperature2mMax?.getOrNull(i) ?: 0.0,
                    rainMm = daily?.precipitationSum?.getOrNull(i) ?: 0.0,
                    rainProbabilityPercent = daily?.precipitationProbabilityMax?.getOrNull(i) ?: 0,
                    maxWindKmh = daily?.windSpeed10mMax?.getOrNull(i) ?: 0.0,
                    conditionLabel = wmoCodeLabel(code),
                    conditionCode = code
                )
            )
        }

        val today = days.firstOrNull()
        val curTemp = current?.temperature2m ?: today?.maxTempC ?: 0.0
        val minTemp = today?.minTempC ?: curTemp
        val maxTemp = today?.maxTempC ?: curTemp
        val humidity = current?.relativeHumidity2m ?: 0
        val wind = current?.windSpeed10m ?: today?.maxWindKmh ?: 0.0
        val rainProb = today?.rainProbabilityPercent ?: 0
        val precip = current?.precipitation ?: today?.rainMm ?: 0.0
        val code = current?.weatherCode ?: 0

        val sprayingFavorable = wind <= 15.0 && rainProb < 45 && precip < 1.0 && curTemp <= 36.0
        val sprayingAdvice = when {
            wind > 15.0 -> "Not ideal for spraying: wind speed is ${wind.toInt()} km/h (high drift risk)."
            rainProb >= 45 || precip >= 1.0 -> "Delay foliar spraying: rain expected ($rainProb% chance)."
            curTemp > 36.0 -> "Spray only in early morning or late evening due to high heat (${curTemp.toInt()}°C)."
            else -> "Favorable window for calm early-morning or evening spraying."
        }

        val alerts = buildAgriAlerts(curTemp, maxTemp, wind, humidity, days)
        val advice = buildFarmingAdvice(curTemp, maxTemp, wind, humidity, days)

        return WeatherSummary(
            locationLabel = label,
            state = state,
            district = district,
            latitude = response.latitude,
            longitude = response.longitude,
            currentTempC = curTemp,
            minTempC = minTemp,
            maxTempC = maxTemp,
            humidityPercent = humidity,
            windSpeedKmh = wind,
            rainProbabilityPercent = rainProb,
            precipitationMm = precip,
            conditionLabel = wmoCodeLabel(code),
            conditionCode = code,
            sprayingFavorable = sprayingFavorable,
            sprayingAdvice = sprayingAdvice,
            dailyForecast = days,
            alerts = alerts,
            farmingAdvice = advice,
            fetchedAtMillis = System.currentTimeMillis()
        )
    }

    private fun buildAgriAlerts(
        curTemp: Double,
        maxTemp: Double,
        wind: Double,
        humidity: Int,
        days: List<DailyForecast>
    ): List<AgriAlert> {
        val alerts = mutableListOf<AgriAlert>()
        val peakRain3Days = days.take(3).maxOfOrNull { it.rainMm } ?: 0.0
        val sumRain3Days = days.take(3).sumOf { it.rainMm }
        val peakTemp7Days = days.maxOfOrNull { it.maxTempC } ?: maxTemp
        val peakWind3Days = days.take(3).maxOfOrNull { it.maxWindKmh } ?: wind
        val dryHotDays = days.count { it.rainMm < 1.0 && it.maxTempC >= 33.0 }

        if (sumRain3Days >= 70.0 || peakRain3Days >= 45.0) {
            alerts.add(
                AgriAlert(
                    id = "flood_heavy_rain",
                    title = "Heavy Rainfall & Waterlogging Risk",
                    description = "Forecast indicates up to ${peakRain3Days.toInt()} mm daily rainfall (${sumRain3Days.toInt()} mm over 3 days).",
                    severity = AlertSeverity.CRITICAL,
                    recommendation = "Clear field drainage channels immediately, pause irrigation, and keep harvested crops under waterproof covers."
                )
            )
        } else if (days.take(2).any { it.rainProbabilityPercent >= 65 || it.rainMm >= 12.0 }) {
            alerts.add(
                AgriAlert(
                    id = "rain_warning",
                    title = "Upcoming Rain Forecast",
                    description = "Significant rain expected within 48 hours.",
                    severity = AlertSeverity.WARNING,
                    recommendation = "Postpone fertilizer top-dressing and spraying; finish harvesting mature grain/onion if ready."
                )
            )
        }

        if (peakTemp7Days >= 40.0 || curTemp >= 39.0) {
            alerts.add(
                AgriAlert(
                    id = "heatwave",
                    title = "Heatwave / Extreme Summer Alert",
                    description = "Daytime temperatures reaching ${peakTemp7Days.toInt()}°C.",
                    severity = AlertSeverity.CRITICAL,
                    recommendation = "Irrigate only in early morning or evening, apply organic mulch, and protect nurseries with shade nets."
                )
            )
        }

        if (peakWind3Days >= 25.0 || wind >= 20.0) {
            alerts.add(
                AgriAlert(
                    id = "strong_wind",
                    title = "Strong Winds & Unfavorable Spraying",
                    description = "Winds around ${maxOf(wind, peakWind3Days).toInt()} km/h increase spray drift and lodging risk.",
                    severity = AlertSeverity.WARNING,
                    recommendation = "Avoid pesticide spraying during windy hours and support tall vegetable/banana plants."
                )
            )
        }

        if (dryHotDays >= 6 && sumRain3Days < 2.0) {
            alerts.add(
                AgriAlert(
                    id = "dry_spell",
                    title = "Dry Spell / Moisture Stress Watch",
                    description = "Minimal rainfall with warm temperatures expected over the coming week.",
                    severity = AlertSeverity.INFO,
                    recommendation = "Prioritize drip/alternate-furrow irrigation at flowering/pod stages and weed fields to save moisture."
                )
            )
        }

        if (humidity >= 82 && alerts.none { it.id == "heatwave" }) {
            alerts.add(
                AgriAlert(
                    id = "fungal_humidity",
                    title = "High Humidity Fungal Watch",
                    description = "Relative humidity is $humidity%, favoring leaf spots, blight, and mildew.",
                    severity = AlertSeverity.INFO,
                    recommendation = "Inspect lower leaves closely and improve canopy airflow by clearing dense weeds."
                )
            )
        }

        return alerts
    }

    private fun buildFarmingAdvice(
        curTemp: Double,
        maxTemp: Double,
        wind: Double,
        humidity: Int,
        days: List<DailyForecast>
    ): List<String> {
        val tips = mutableListOf<String>()
        val rainSoon = days.take(2).any { it.rainMm >= 5.0 || it.rainProbabilityPercent >= 60 }
        if (rainSoon) {
            tips.add("Delay urea top-dressing and foliar sprays until the upcoming rain spell passes.")
        } else {
            tips.add("Dry window ahead — good time for inter-cultivation weeding and soil moisture conservation.")
        }
        if (wind > 15.0) {
            tips.add("Keep sprayers off during midday gusts (${wind.toInt()} km/h) to avoid chemical drift.")
        } else {
            tips.add("Calm winds allow accurate morning or evening spraying if crop inspection warrants it.")
        }
        if (maxTemp >= 36.0) {
            tips.add("Schedule irrigation before 8:00 AM or after 5:00 PM to minimize evaporation.")
        } else if (curTemp <= 14.0) {
            tips.add("Cool nights (${days.firstOrNull()?.minTempC?.toInt() ?: curTemp.toInt()}°C) — monitor potato, tomato, and mustard for blight or frost stress.")
        }
        if (humidity >= 75) {
            tips.add("High humidity ($humidity%) — watch for Early/Late Blight, Rust, and Powdery Mildew symptoms.")
        }
        return tips
    }

    private fun formatDayLabel(dateIso: String, index: Int): String {
        if (index == 0) return "Today"
        if (index == 1) return "Tomorrow"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val formatter = SimpleDateFormat("EEE, dd MMM", Locale.US)
            val date = parser.parse(dateIso)
            if (date != null) formatter.format(date) else dateIso
        } catch (_: Exception) {
            dateIso
        }
    }

    private fun wmoCodeLabel(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog / Mist"
        51, 53, 55 -> "Light Drizzle"
        61, 63, 65 -> "Rain"
        80, 81, 82 -> "Rain Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair Weather"
    }

    private companion object {
        const val TAG = "WeatherRepository"
    }
}
