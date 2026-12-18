package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocationLocalization
import com.example.data.model.CropInfo
import com.example.data.model.SeasonalGuide
import com.example.ui.components.InfoBulletSection
import com.example.ui.components.KrushiSectionHeader
import com.example.ui.components.KrushiTopBar

@Composable
fun FarmingGuideScreen(
    selectedLanguage: AppLanguage,
    farmerState: String,
    farmerDistrict: String,
    initialTab: Int,
    seasonalGuides: List<SeasonalGuide>,
    crops: List<CropInfo>,
    savedGuideIds: Set<String>,
    onOpenSeasonalGuide: (SeasonalGuide) -> Unit,
    onOpenCropDetail: (CropInfo) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) } // 0 = Seasonal, 1 = Crops
    var cropSearch by remember { mutableStateOf("") }
    var selectedCategory by remember(selectedLanguage) { mutableStateOf("All") }

    val cropCategories = remember(crops) {
        listOf("All") + crops.map { it.category }.distinct()
    }

    val filteredCrops = remember(crops, cropSearch, selectedCategory) {
        crops.filter { crop ->
            val matchQuery = cropSearch.isBlank() ||
                crop.name.contains(cropSearch, ignoreCase = true) ||
                crop.localNameHint.contains(cropSearch, ignoreCase = true)
            val matchCat = selectedCategory == "All" || crop.category == selectedCategory
            matchQuery && matchCat
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = strings.farmingGuideTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${LocationLocalization.districtLabel(farmerDistrict, selectedLanguage)}, ${LocationLocalization.stateLabel(farmerState, selectedLanguage)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("guide_tab_seasonal")
                    ) {
                        Text(strings.seasonalTab)
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("guide_tab_crops")
                    ) {
                        Text(strings.cropLibraryTab)
                    }
                }
            }

            if (selectedTab == 0) {
                val seasons = seasonalGuides.filter { it.type == "SEASON" }
                val weatherGuides = seasonalGuides.filter { it.type == "WEATHER" }

                item {
                    KrushiSectionHeader(title = strings.threeSeasonsHeading)
                }
                items(seasons, key = { it.id }) { guide ->
                    SeasonalGuideCard(
                        guide = guide,
                        isSaved = guide.id in savedGuideIds,
                        onClick = { onOpenSeasonalGuide(guide) }
                    )
                }

                item {
                    KrushiSectionHeader(title = strings.weatherGuidesTitle)
                }
                items(weatherGuides, key = { it.id }) { guide ->
                    SeasonalGuideCard(
                        guide = guide,
                        isSaved = guide.id in savedGuideIds,
                        onClick = { onOpenSeasonalGuide(guide) }
                    )
                }
            } else {
                item {
                    OutlinedTextField(
                        value = cropSearch,
                        onValueChange = { cropSearch = it },
                        placeholder = { Text(strings.searchCropsHint) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crops_search_input")
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(cropCategories) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(LocationLocalization.cropCategoryLabel(category, selectedLanguage)) }
                            )
                        }
                    }
                }
                if (filteredCrops.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.noCropsFound,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                items(filteredCrops, key = { it.id }) { crop ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crop_card_${crop.id}")
                            .clickable { onOpenCropDetail(crop) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = crop.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = crop.localNameHint,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${LocationLocalization.cropCategoryLabel(crop.category, selectedLanguage)} • ${crop.season} • ${crop.expectedDuration}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonalGuideCard(
    guide: SeasonalGuide,
    isSaved: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seasonal_card_${guide.id}")
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (guide.type == "SEASON") MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = guide.periodLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (isSaved) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = guide.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = guide.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SeasonalGuideDetailScreen(
    guide: SeasonalGuide,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onViewed: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    LaunchedEffect(guide.id) { onViewed() }

    Column(modifier = Modifier.fillMaxSize()) {
        KrushiTopBar(title = guide.periodLabel, onBack = onBack)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = guide.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = guide.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = onToggleSave) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = strings.saveSchemeLabel,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = "${strings.regionsPrefix} ${guide.relevantRegions}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                item {
                    InfoBulletSection(
                        title = strings.recommendedCropsTitle,
                        items = guide.recommendedCrops,
                        icon = Icons.Filled.Eco
                    )
                }

                item {
                    GuideInfoBlock(strings.sowingPeriodTitle, guide.sowingPeriod, Icons.Filled.CalendarMonth)
                }
                item {
                    GuideInfoBlock(strings.soilRequirementsTitle, guide.soilRequirements, Icons.Filled.WbSunny)
                }
                item {
                    GuideInfoBlock(strings.waterRequirementsTitle, guide.waterRequirements, Icons.Filled.WaterDrop)
                }
                item {
                    InfoBulletSection(
                        title = strings.commonDiseasesTitle,
                        items = guide.commonDiseases,
                        icon = Icons.Filled.BugReport
                    )
                }
                item {
                    InfoBulletSection(
                        title = strings.preventiveMeasuresTitle,
                        items = guide.preventiveMeasures,
                        icon = Icons.Filled.Shield
                    )
                }
                item {
                    InfoBulletSection(
                        title = strings.farmingTipsTitle,
                        items = guide.farmingTips,
                        icon = Icons.Filled.Eco
                    )
                }
            }
        }
    }
}

@Composable
fun CropDetailScreen(
    crop: CropInfo,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onViewed: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    LaunchedEffect(crop.id) { onViewed() }

    Column(modifier = Modifier.fillMaxSize()) {
        KrushiTopBar(title = crop.name, onBack = onBack)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = crop.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${crop.localNameHint} • ${crop.season}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(onClick = onToggleSave) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = strings.saveSchemeLabel,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(crop.introduction, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                item { GuideInfoBlock(strings.suitableClimateTitle, crop.suitableClimate, Icons.Filled.WbSunny) }
                item { GuideInfoBlock(strings.soilRequirementsTitle, crop.soilRequirements, Icons.Filled.Eco) }
                item { GuideInfoBlock(strings.sowingPeriodTitle, crop.sowingPeriod, Icons.Filled.CalendarMonth) }
                item { GuideInfoBlock(strings.seedSelectionTitle, crop.seedSelection, Icons.Filled.Eco) }
                item { GuideInfoBlock(strings.fertilizerTitle, crop.fertilizerManagement, Icons.Filled.Eco) }
                item { GuideInfoBlock(strings.irrigationTitle, crop.irrigation, Icons.Filled.WaterDrop) }
                item {
                    InfoBulletSection(
                        title = strings.commonDiseasesTitle,
                        items = crop.commonDiseases,
                        icon = Icons.Filled.BugReport
                    )
                }
                item { GuideInfoBlock(strings.pestManagementTitle, crop.pestManagement, Icons.Filled.Shield) }
                item { GuideInfoBlock(strings.harvestingTitle, crop.harvestingMethods, Icons.Filled.Eco) }
                item { GuideInfoBlock(strings.durationTitle, crop.expectedDuration, Icons.Filled.CalendarMonth) }
            }
        }
    }
}

@Composable
private fun GuideInfoBlock(
    title: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(2.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
