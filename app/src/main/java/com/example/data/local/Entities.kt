package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_disease_reports")
data class CachedDiseaseReportEntity(
    @PrimaryKey val reportId: String,
    val userId: String,
    val cropName: String,
    val diseaseName: String,
    val description: String,
    val symptomsJoined: String,
    val causesJoined: String,
    val severity: String,
    val confidencePercent: Int,
    val organicTreatmentsJoined: String,
    val preventiveMeasuresJoined: String,
    val nextStepsJoined: String,
    val uncertain: Boolean,
    val languageCode: String,
    val localImagePath: String?,
    val timestampMillis: Long
)

@Entity(tableName = "cached_schemes")
data class CachedSchemeEntity(
    @PrimaryKey val schemeId: String,
    val userId: String,
    val name: String,
    val department: String,
    val category: String,
    val state: String,
    val benefits: String,
    val officialPortal: String,
    val savedAtMillis: Long
)

@Entity(tableName = "cached_guides")
data class CachedGuideEntity(
    @PrimaryKey val guideId: String,
    val userId: String,
    val guideType: String,
    val title: String,
    val summary: String,
    val viewedAtMillis: Long
)

@Entity(tableName = "pending_crop_analyses")
data class PendingAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val cropName: String,
    val localImagePath: String,
    val languageCode: String,
    val createdAtMillis: Long
)
