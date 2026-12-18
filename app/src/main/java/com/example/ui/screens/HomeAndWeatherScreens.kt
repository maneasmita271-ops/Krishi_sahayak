package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocationLocalization
import com.example.data.model.AgriAlert
import com.example.data.model.AlertSeverity
import com.example.data.model.DiseaseReport
import com.example.data.model.FarmerProfile
import com.example.data.model.GovernmentScheme
import com.example.data.model.IndiaLocations
import com.example.data.model.SavedScheme
import com.example.data.model.WeatherSummary
import com.example.ui.components.KrushiDropdownField
import com.example.ui.components.KrushiSectionHeader
import com.example.ui.components.KrushiTopBar
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SeverityBadge
import com.example.ui.viewmodel.DataUiState
import com.google.android.gms.location.LocationServices

@Composable
fun HomeDashboardScreen(
    profile: FarmerProfile,
    language: AppLanguage,
    weatherState: DataUiState<WeatherSummary>,
    schemes: List<GovernmentScheme>,
    savedSchemes: List<SavedScheme>,
    recentReports: List<DiseaseReport>,
    onOpenWeather: () -> Unit,
    onOpenCropDoctor: () -> Unit,
    onOpenSchemes: () -> Unit,
    onOpenSeasonalGuide: () -> Unit,
    onOpenCropLibrary: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onOpenReportDetail: (DiseaseReport) -> Unit,
    onRefreshWeather: () -> Unit
) {
    val strings = LocalAppStrings.current
    val locationDisplay = listOfNotNull(
        profile.village.takeIf { it.isNotBlank() },
        profile.district.takeIf { it.isNotBlank() }?.let { LocationLocalization.districtLabel(it, language) },
        profile.state.takeIf { it.isNotBlank() }?.let { LocationLocalization.stateLabel(it, language) }
    ).joinToString(", ")

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Welcome Banner
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${language.greetingPrefix}, ${profile.fullName.ifBlank { strings.appTitle }}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = locationDisplay,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                                )
                            }
                            if (profile.primaryCrops.isNotEmpty()) {
                                Text(
                                    text = profile.primaryCrops.take(4).joinToString(" • ") {
                                        LocationLocalization.cropLabel(it, language)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }

            // 2. Live Weather Summary Card
            item {
                WeatherSummaryHomeCard(
                    weatherState = weatherState,
                    onOpenWeather = onOpenWeather,
                    onRetry = onRefreshWeather
                )
            }

            // 3. Active Weather Alerts (if any)
            val alerts = (weatherState as? DataUiState.Success)?.data?.alerts.orEmpty()
            if (alerts.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KrushiSectionHeader(
                            title = strings.activeAlertsTitle,
                            actionLabel = strings.viewFullWeather,
                            onActionClick = onOpenWeather
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(alerts) { alert ->
                                AlertCompactCard(alert = alert, onClick = onOpenWeather)
                            }
                        }
                    }
                }
            }

            // 4. Quick Action Shortcuts (2x2 grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KrushiSectionHeader(title = strings.quickActionsTitle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionTile(
                            title = strings.navCropDoctor,
                            subtitle = strings.cropDoctorCardDesc,
                            icon = Icons.Filled.Biotech,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.primary,
                            testTag = "home_crop_doctor_card",
                            onClick = onOpenCropDoctor,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = strings.schemesTitle,
                            subtitle = strings.schemesCardDesc,
                            icon = Icons.Filled.AccountBalance,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                            testTag = "home_schemes_card",
                            onClick = onOpenSchemes,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionTile(
                            title = strings.seasonalTab,
                            subtitle = strings.seasonalGuideCardDesc,
                            icon = Icons.Filled.CalendarMonth,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.primary,
                            testTag = "home_seasonal_card",
                            onClick = onOpenSeasonalGuide,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = strings.cropLibraryTab,
                            subtitle = strings.cropLibraryCardDesc,
                            icon = Icons.Filled.Eco,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            testTag = "home_crops_card",
                            onClick = onOpenCropLibrary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. Saved Schemes Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KrushiSectionHeader(
                        title = strings.savedSchemesTitle,
                        actionLabel = strings.navSchemes,
                        onActionClick = onOpenSchemes
                    )
                    if (savedSchemes.isEmpty()) {
                        EmptyHintCard(text = strings.noSavedSchemesYet)
                    } else {
                        savedSchemes.take(3).forEach { saved ->
                            val matched = schemes.firstOrNull { it.id == saved.schemeId }
                            val displayName = matched?.name ?: saved.schemeName
                            val displayState = LocationLocalization.stateLabel(matched?.state ?: saved.state, language)
                            val displayCategory = matched?.let { LocationLocalization.schemeCategoryLabel(it.category, strings) } ?: saved.category
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSchemeDetail(saved.schemeId) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$displayState • $displayCategory",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalance,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Recent Disease Reports
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KrushiSectionHeader(
                        title = strings.recentReportsTitle,
                        actionLabel = strings.navCropDoctor,
                        onActionClick = onOpenCropDoctor
                    )
                    if (recentReports.isEmpty()) {
                        EmptyHintCard(text = strings.noReportsYet)
                    } else {
                        recentReports.take(3).forEach { report ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenReportDetail(report) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${LocationLocalization.cropLabel(report.cropName, language)}: ${report.diseaseName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = report.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    SeverityBadge(report.severity)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherSummaryHomeCard(
    weatherState: DataUiState<WeatherSummary>,
    onOpenWeather: () -> Unit,
    onRetry: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_weather_card")
            .clickable(onClick = onOpenWeather)
    ) {
        when (weatherState) {
            is DataUiState.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    Text(strings.loadingLabel, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is DataUiState.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.weatherSummaryTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            weatherState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    TextButton(onClick = onRetry) {
                        Text(strings.retryButton)
                    }
                }
            }
            is DataUiState.Success -> {
                val w = weatherState.data
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.weatherSummaryTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${w.currentTempC.toInt()}°C • ${w.conditionLabel}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = strings.viewFullWeather,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WeatherStatChip(Icons.Filled.WaterDrop, "${w.humidityPercent}%", strings.humidityLabel)
                        WeatherStatChip(Icons.Filled.Air, "${w.windSpeedKmh.toInt()} ${strings.windUnitKmh}", strings.windSpeedLabel)
                        WeatherStatChip(Icons.Filled.Umbrella, "${w.rainProbabilityPercent}%", strings.rainForecastLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AlertCompactCard(alert: AgriAlert, onClick: () -> Unit) {
    val bg = when (alert.severity) {
        AlertSeverity.CRITICAL -> MaterialTheme.colorScheme.errorContainer
        AlertSeverity.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
        AlertSeverity.INFO -> MaterialTheme.colorScheme.secondaryContainer
    }
    val fg = when (alert.severity) {
        AlertSeverity.CRITICAL -> MaterialTheme.colorScheme.error
        AlertSeverity.WARNING -> MaterialTheme.colorScheme.onTertiaryContainer
        AlertSeverity.INFO -> MaterialTheme.colorScheme.primary
    }
    Surface(
        color = bg,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .width(260.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = alert.recommendation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyHintCard(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun WeatherAlertsScreen(
    language: AppLanguage,
    state: String,
    district: String,
    weatherState: DataUiState<WeatherSummary>,
    onBack: () -> Unit,
    onRefreshLocationWeather: (String, String, Double?, Double?) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var showLocationDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val client = LocationServices.getFusedLocationProviderClient(context)
            try {
                client.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        onRefreshLocationWeather(state, district, loc.latitude, loc.longitude)
                    } else {
                        onRefreshLocationWeather(state, district, null, null)
                    }
                }.addOnFailureListener {
                    onRefreshLocationWeather(state, district, null, null)
                }
            } catch (_: SecurityException) {
                onRefreshLocationWeather(state, district, null, null)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        KrushiTopBar(title = strings.weatherDashboardTitle, onBack = onBack)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    val client = LocationServices.getFusedLocationProviderClient(context)
                                    client.lastLocation.addOnSuccessListener { loc ->
                                        if (loc != null) {
                                            onRefreshLocationWeather(state, district, loc.latitude, loc.longitude)
                                        } else {
                                            onRefreshLocationWeather(state, district, null, null)
                                        }
                                    }
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gps_weather_button")
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.detectGpsLocation, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { showLocationDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("change_district_weather_button")
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.changeDistrict, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                when (weatherState) {
                    is DataUiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is DataUiState.Error -> {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(weatherState.message, color = MaterialTheme.colorScheme.error)
                                    Button(onClick = { onRefreshLocationWeather(state, district, null, null) }) {
                                        Text(strings.retryButton)
                                    }
                                }
                            }
                        }
                    }
                    is DataUiState.Success -> {
                        val w = weatherState.data
                        item {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = w.locationLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Text(
                                                text = "${w.currentTempC.toInt()}°C • ${w.conditionLabel}",
                                                style = MaterialTheme.typography.displaySmall,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                        IconButton(onClick = { onRefreshLocationWeather(state, district, null, null) }) {
                                            Icon(
                                                Icons.Filled.Refresh,
                                                contentDescription = strings.refreshWeather,
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        WeatherMetricCol(strings.minMaxLabel, "${w.minTempC.toInt()}° / ${w.maxTempC.toInt()}°")
                                        WeatherMetricCol(strings.humidityLabel, "${w.humidityPercent}%")
                                        WeatherMetricCol(strings.windSpeedLabel, "${w.windSpeedKmh.toInt()} ${strings.windUnitKmh}")
                                        WeatherMetricCol(strings.rainForecastLabel, "${w.rainProbabilityPercent}%")
                                    }

                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.16f),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (w.sprayingFavorable) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary
                                            )
                                            Column {
                                                Text(
                                                    text = strings.sprayingConditionLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                                Text(
                                                    text = w.sprayingAdvice,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (w.alerts.isNotEmpty()) {
                            item {
                                Text(strings.activeAlertsTitle, style = MaterialTheme.typography.titleLarge)
                            }
                            items(w.alerts) { alert ->
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(
                                        containerColor = when (alert.severity) {
                                            AlertSeverity.CRITICAL -> MaterialTheme.colorScheme.errorContainer
                                            AlertSeverity.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
                                            AlertSeverity.INFO -> MaterialTheme.colorScheme.secondaryContainer
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(alert.title, style = MaterialTheme.typography.titleMedium)
                                        Text(alert.description, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            alert.recommendation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(strings.farmingAdviceTitle, style = MaterialTheme.typography.titleLarge)
                        }
                        items(w.farmingAdvice) { tip ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(tip, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        item {
                            Text(strings.forecast7DayTitle, style = MaterialTheme.typography.titleLarge)
                        }
                        items(w.dailyForecast) { day ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(day.dayLabel, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${day.conditionLabel} • ${strings.weatherRainWord} ${day.rainProbabilityPercent}% (${day.rainMm} ${strings.rainUnitMm})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Thermostat,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            "${day.minTempC.toInt()}° / ${day.maxTempC.toInt()}°C",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        var pickedState by remember { mutableStateOf(state) }
        val districts = IndiaLocations.stateDistricts[pickedState] ?: listOf("Central District")
        var pickedDistrict by remember(pickedState) {
            mutableStateOf(if (district in districts) district else districts.first())
        }
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = { Text(strings.changeDistrict) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    KrushiDropdownField(
                        label = strings.stateLabel,
                        selectedValue = pickedState,
                        options = IndiaLocations.allStates,
                        onSelected = {
                            pickedState = it
                            pickedDistrict = (IndiaLocations.stateDistricts[it] ?: listOf("Central District")).first()
                        },
                        testTag = "weather_state_dropdown",
                        labelMapper = { LocationLocalization.stateLabel(it, language) }
                    )
                    KrushiDropdownField(
                        label = strings.districtLabel,
                        selectedValue = pickedDistrict,
                        options = districts,
                        onSelected = { pickedDistrict = it },
                        testTag = "weather_district_dropdown",
                        labelMapper = { LocationLocalization.districtLabel(it, language) }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showLocationDialog = false
                    onRefreshLocationWeather(pickedState, pickedDistrict, null, null)
                }) {
                    Text(strings.continueButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDialog = false }) {
                    Text(strings.closeLabel)
                }
            }
        )
    }
}

@Composable
private fun WeatherMetricCol(label: String, value: String) {
    Column {
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
        )
    }
}
