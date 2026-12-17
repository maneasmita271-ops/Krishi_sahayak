package com.example.core.localization

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val greetingPrefix: String
) {
    ENGLISH("en", "English", "English", "Namaste"),
    MARATHI("mr", "मराठी", "Marathi", "नमस्कार"),
    HINDI("hi", "हिन्दी", "Hindi", "नमस्ते"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati", "નમસ્તે"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi", "ਸਤ ਸ੍ਰੀ ਅਕਾਲ"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "ನಮಸ್ಕಾರ"),
    TELUGU("te", "తెలుగు", "Telugu", "నమస్కారం"),
    TAMIL("ta", "தமிழ்", "Tamil", "வணக்கம்");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class AppStrings(
    val appTitle: String,
    val appTagline: String,
    // Language selection & auth
    val chooseLanguageTitle: String,
    val chooseLanguageSubtitle: String,
    val continueButton: String,
    val changeLanguage: String,
    val signInTitle: String,
    val signInSubtitle: String,
    val signInWithGoogle: String,
    val needHelpTitle: String,
    val needHelpBody: String,
    // Onboarding & profile registration
    val registrationTitle: String,
    val registrationSubtitle: String,
    val fullNameLabel: String,
    val mobileNumberLabel: String,
    val stateLabel: String,
    val districtLabel: String,
    val talukaLabel: String,
    val villageLabel: String,
    val primaryCropsLabel: String,
    val landSizeLabel: String,
    val farmerCategoryLabel: String,
    val saveProfileButton: String,
    val optionalHint: String,
    // Bottom Navigation
    val navHome: String,
    val navCropDoctor: String,
    val navSchemes: String,
    val navGuide: String,
    val navProfile: String,
    // Home Dashboard
    val weatherSummaryTitle: String,
    val viewFullWeather: String,
    val quickActionsTitle: String,
    val cropDoctorCardDesc: String,
    val schemesCardDesc: String,
    val seasonalGuideCardDesc: String,
    val cropLibraryCardDesc: String,
    val activeAlertsTitle: String,
    val savedSchemesTitle: String,
    val recentReportsTitle: String,
    val noSavedSchemesYet: String,
    val noReportsYet: String,
    val offlineBannerText: String,
    val onlineStatusLabel: String,
    val offlineStatusLabel: String,
    // Weather & Alerts
    val weatherDashboardTitle: String,
    val currentTempLabel: String,
    val minMaxLabel: String,
    val humidityLabel: String,
    val windSpeedLabel: String,
    val rainForecastLabel: String,
    val sprayingConditionLabel: String,
    val forecast7DayTitle: String,
    val farmingAdviceTitle: String,
    val detectGpsLocation: String,
    val changeDistrict: String,
    val refreshWeather: String,
    // Crop Doctor
    val cropDoctorTitle: String,
    val cropDoctorSubtitle: String,
    val selectCropPrompt: String,
    val capturePhoto: String,
    val uploadFromGallery: String,
    val analyzeCropButton: String,
    val analyzingMessage: String,
    val analysisResultTitle: String,
    val severityLabel: String,
    val confidenceLabel: String,
    val symptomsTitle: String,
    val causesTitle: String,
    val organicTreatmentTitle: String,
    val preventiveMeasuresTitle: String,
    val nextStepsTitle: String,
    val expertDisclaimer: String,
    val uncertaintyBanner: String,
    val saveReportButton: String,
    val reportSavedToast: String,
    val analyzeAnotherButton: String,
    val savedHistoryTitle: String,
    val pendingOfflineQueueTitle: String,
    val retryPendingButton: String,
    // Schemes
    val schemesTitle: String,
    val searchSchemesHint: String,
    val allStatesLabel: String,
    val allCategoriesLabel: String,
    val eligibilityTitle: String,
    val documentsTitle: String,
    val benefitsTitle: String,
    val applyProcessTitle: String,
    val deadlineTitle: String,
    val helplineTitle: String,
    val openOfficialPortal: String,
    val saveSchemeLabel: String,
    val savedSchemeLabel: String,
    val sourceAndUpdatedLabel: String,
    // Farming Guide & Crops
    val farmingGuideTitle: String,
    val seasonalTab: String,
    val cropLibraryTab: String,
    val weatherGuidesTitle: String,
    val recommendedCropsTitle: String,
    val sowingPeriodTitle: String,
    val soilRequirementsTitle: String,
    val waterRequirementsTitle: String,
    val commonDiseasesTitle: String,
    val farmingTipsTitle: String,
    val searchCropsHint: String,
    val seedSelectionTitle: String,
    val fertilizerTitle: String,
    val irrigationTitle: String,
    val pestManagementTitle: String,
    val harvestingTitle: String,
    val durationTitle: String,
    // Profile & Settings
    val profileTitle: String,
    val editProfileButton: String,
    val darkModeLabel: String,
    val weatherAlertsToggleLabel: String,
    val helpAndSupportLabel: String,
    val kvkHelplineInfo: String,
    val signOutButton: String,
    val loadingLabel: String,
    val retryButton: String,
    val backLabel: String,
    val closeLabel: String
)

val LocalAppStrings = staticCompositionLocalOf { englishStrings }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> englishStrings
    AppLanguage.MARATHI -> marathiStrings
    AppLanguage.HINDI -> hindiStrings
    AppLanguage.GUJARATI -> gujaratiStrings
    AppLanguage.PUNJABI -> punjabiStrings
    AppLanguage.KANNADA -> kannadaStrings
    AppLanguage.TELUGU -> teluguStrings
    AppLanguage.TAMIL -> tamilStrings
}
