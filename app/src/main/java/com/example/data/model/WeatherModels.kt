package com.example.data.model

data class WeatherSummary(
    val locationLabel: String,
    val state: String = "",
    val district: String = "",
    val latitude: Double,
    val longitude: Double,
    val currentTempC: Double,
    val minTempC: Double,
    val maxTempC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val rainProbabilityPercent: Int,
    val precipitationMm: Double,
    val conditionLabel: String,
    val conditionCode: Int,
    val sprayingFavorable: Boolean,
    val sprayingAdvice: String,
    val dailyForecast: List<DailyForecast>,
    val alerts: List<AgriAlert>,
    val farmingAdvice: List<String>,
    val fetchedAtMillis: Long
)

data class DailyForecast(
    val dateIso: String,
    val dayLabel: String,
    val minTempC: Double,
    val maxTempC: Double,
    val rainMm: Double,
    val rainProbabilityPercent: Int,
    val maxWindKmh: Double,
    val conditionLabel: String,
    val conditionCode: Int = 0
)

enum class AlertSeverity {
    INFO, WARNING, CRITICAL
}

data class AgriAlert(
    val id: String,
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val recommendation: String
)
