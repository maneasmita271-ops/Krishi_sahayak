package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class FarmerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val state: String = "Maharashtra",
    val district: String = "Pune",
    val taluka: String = "",
    val village: String = "",
    val preferredLanguage: String = "en",
    val primaryCrops: List<String> = emptyList(),
    val landSize: String = "",
    val farmerCategory: String = "",
    val darkMode: Boolean = false,
    val alertsEnabled: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf<String, Any?>(
            "userId" to userId,
            "fullName" to fullName.trim().take(100),
            "mobileNumber" to mobileNumber.trim().take(20),
            "email" to email.trim().take(120),
            "state" to state.trim().take(60),
            "district" to district.trim().take(60),
            "taluka" to taluka.trim().take(60),
            "village" to village.trim().take(60),
            "preferredLanguage" to preferredLanguage,
            "primaryCrops" to primaryCrops.take(15).map { it.take(40) },
            "landSize" to landSize.trim().take(40),
            "farmerCategory" to farmerCategory.trim().take(40),
            "darkMode" to darkMode,
            "alertsEnabled" to alertsEnabled,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> {
        return mapOf(
            "fullName" to fullName.trim().take(100),
            "mobileNumber" to mobileNumber.trim().take(20),
            "email" to email.trim().take(120),
            "state" to state.trim().take(60),
            "district" to district.trim().take(60),
            "taluka" to taluka.trim().take(60),
            "village" to village.trim().take(60),
            "preferredLanguage" to preferredLanguage,
            "primaryCrops" to primaryCrops.take(15).map { it.take(40) },
            "landSize" to landSize.trim().take(40),
            "farmerCategory" to farmerCategory.trim().take(40),
            "darkMode" to darkMode,
            "alertsEnabled" to alertsEnabled,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

enum class DiseaseSeverity(val wireValue: String) {
    LOW("LOW"),
    MEDIUM("MEDIUM"),
    HIGH("HIGH"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromWire(raw: String?): DiseaseSeverity =
            entries.firstOrNull { it.wireValue == raw?.uppercase() } ?: UNKNOWN
    }
}

@Keep
@IgnoreExtraProperties
data class DiseaseReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cropName: String = "",
    val diseaseName: String = "",
    val description: String = "",
    val symptoms: List<String> = emptyList(),
    val causes: List<String> = emptyList(),
    val severity: String = "UNKNOWN",
    val confidencePercent: Int = 0,
    val organicTreatments: List<String> = emptyList(),
    val preventiveMeasures: List<String> = emptyList(),
    val nextSteps: List<String> = emptyList(),
    val uncertain: Boolean = false,
    val languageCode: String = "en",
    val localImagePath: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf<String, Any?>(
            "userId" to userId,
            "cropName" to cropName.trim().take(60),
            "diseaseName" to diseaseName.trim().take(150),
            "description" to description.trim().take(2000),
            "symptoms" to symptoms.take(15).map { it.take(300) },
            "causes" to causes.take(15).map { it.take(300) },
            "severity" to DiseaseSeverity.fromWire(severity).wireValue,
            "confidencePercent" to confidencePercent.coerceIn(0, 100),
            "organicTreatments" to organicTreatments.take(15).map { it.take(400) },
            "preventiveMeasures" to preventiveMeasures.take(15).map { it.take(400) },
            "nextSteps" to nextSteps.take(15).map { it.take(400) },
            "uncertain" to uncertain,
            "languageCode" to languageCode,
            "localImagePath" to localImagePath?.take(500),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class SavedScheme(
    @DocumentId val id: String = "",
    val userId: String = "",
    val schemeId: String = "",
    val schemeName: String = "",
    val category: String = "",
    val state: String = "",
    val department: String = "",
    val savedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "schemeId" to schemeId.take(80),
        "schemeName" to schemeName.take(200),
        "category" to category.take(80),
        "state" to state.take(60),
        "department" to department.take(150),
        "savedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SavedGuide(
    @DocumentId val id: String = "",
    val userId: String = "",
    val guideId: String = "",
    val guideType: String = "SEASONAL",
    val title: String = "",
    val savedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "guideId" to guideId.take(80),
        "guideType" to if (guideType == "CROP") "CROP" else "SEASONAL",
        "title" to title.take(150),
        "savedAt" to FieldValue.serverTimestamp()
    )
}
