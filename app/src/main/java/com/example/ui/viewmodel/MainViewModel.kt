package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.localization.AppLanguage
import com.example.core.localization.stringsFor
import com.example.core.network.NetworkMonitor
import com.example.data.local.CachedGuideEntity
import com.example.data.local.CachedSchemeEntity
import com.example.data.local.PreferencesManager
import com.example.data.model.CropInfo
import com.example.data.model.DiseaseReport
import com.example.data.model.FarmerProfile
import com.example.data.model.GovernmentScheme
import com.example.data.model.SavedGuide
import com.example.data.model.SavedScheme
import com.example.data.model.SeasonalGuide
import com.example.data.model.WeatherSummary
import com.example.data.repository.CropsLibraryData
import com.example.data.repository.KrushiFirestoreRepository
import com.example.data.repository.SchemesCatalogData
import com.example.data.repository.SeasonalGuidesData
import com.example.data.repository.WeatherRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

class MainViewModel(
    private val currentUserId: String,
    private val firestoreRepo: KrushiFirestoreRepository,
    private val weatherRepo: WeatherRepository,
    private val prefs: PreferencesManager,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    @Volatile
    var activeLanguage: AppLanguage = AppLanguage.ENGLISH

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), networkMonitor.isCurrentlyOnline())

    val profileState: StateFlow<DataUiState<FarmerProfile?>> =
        firestoreRepo.observeFarmerProfile(currentUserId)
            .map<FarmerProfile?, DataUiState<FarmerProfile?>> { profile ->
                if (profile != null) {
                    val lang = AppLanguage.fromCode(profile.preferredLanguage)
                    prefs.setLanguage(lang, markChosen = true)
                }
                DataUiState.Success(profile)
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing profile", root)
                emit(DataUiState.Error(root.localizedMessage ?: stringsFor(activeLanguage).profileLoadError))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val savedSchemesState: StateFlow<List<SavedScheme>> =
        firestoreRepo.observeSavedSchemes(currentUserId)
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing saved schemes", fsErr ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val offlineCachedSchemes: StateFlow<List<CachedSchemeEntity>> =
        firestoreRepo.observeOfflineSavedSchemes(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val savedGuidesState: StateFlow<List<SavedGuide>> =
        firestoreRepo.observeSavedGuides(currentUserId)
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing saved guides", fsErr ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cachedGuides: StateFlow<List<CachedGuideEntity>> =
        firestoreRepo.observeCachedGuides(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val diseaseReportsState: StateFlow<List<DiseaseReport>> =
        firestoreRepo.observeDiseaseReports(currentUserId)
            .onEach { reports ->
                firestoreRepo.cacheReportsLocally(currentUserId, reports)
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing reports", fsErr ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val offlineReports: StateFlow<List<DiseaseReport>> =
        firestoreRepo.observeOfflineCachedReports(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _schemes = MutableStateFlow(SchemesCatalogData.officialSchemes)
    val schemes: StateFlow<List<GovernmentScheme>> = _schemes.asStateFlow()

    val seasonalGuides: List<SeasonalGuide> = SeasonalGuidesData.allGuides
    val cropsLibrary: List<CropInfo> = CropsLibraryData.allCrops

    private val _weatherState = MutableStateFlow<DataUiState<WeatherSummary>>(DataUiState.Loading)
    val weatherState: StateFlow<DataUiState<WeatherSummary>> = _weatherState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private var lastLoadedLocationKey: String? = null

    init {
        refreshCatalog()
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _schemes.value = firestoreRepo.fetchRemoteSchemesCatalog()
        }
    }

    fun loadWeatherIfNeeded(state: String, district: String) {
        val key = "$state|$district"
        if (lastLoadedLocationKey == key && _weatherState.value is DataUiState.Success) return
        fetchWeather(state, district)
    }

    fun fetchWeather(
        state: String,
        district: String,
        overrideLat: Double? = null,
        overrideLon: Double? = null
    ) {
        viewModelScope.launch {
            _weatherState.value = DataUiState.Loading
            val res = weatherRepo.fetchWeatherForDistrict(state, district, overrideLat, overrideLon)
            res.onSuccess { summary ->
                lastLoadedLocationKey = "$state|$district"
                _weatherState.value = DataUiState.Success(summary)
            }.onFailure { err ->
                _weatherState.value = DataUiState.Error(
                    err.localizedMessage ?: stringsFor(activeLanguage).weatherErrorFallback
                )
            }
        }
    }

    fun saveFarmerProfile(profile: FarmerProfile, isNew: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSavingProfile.value = true
            val result = firestoreRepo.saveFarmerProfile(profile.copy(userId = currentUserId), isNew)
            _isSavingProfile.value = false
            result.onSuccess {
                prefs.setLanguage(AppLanguage.fromCode(profile.preferredLanguage), markChosen = true)
                fetchWeather(profile.state, profile.district)
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: stringsFor(activeLanguage).profileSaveError
            }
        }
    }

    fun toggleSchemeBookmark(scheme: GovernmentScheme, currentlySaved: Boolean) {
        viewModelScope.launch {
            val res = firestoreRepo.toggleSaveScheme(scheme, currentlySaved)
            res.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: stringsFor(activeLanguage).schemeSaveError
            }
        }
    }

    fun toggleGuideBookmark(guideId: String, guideType: String, title: String, currentlySaved: Boolean) {
        viewModelScope.launch {
            val res = firestoreRepo.toggleSaveGuide(guideId, guideType, title, currentlySaved)
            res.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: stringsFor(activeLanguage).guideSaveError
            }
        }
    }

    fun markGuideViewed(guideId: String, guideType: String, title: String, summary: String) {
        viewModelScope.launch {
            firestoreRepo.cacheViewedGuide(currentUserId, guideId, guideType, title, summary)
        }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(language, markChosen = true)
            val current = (profileState.value as? DataUiState.Success)?.data
            if (current != null) {
                firestoreRepo.saveFarmerProfile(current.copy(preferredLanguage = language.code), isNew = false)
            }
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setDarkMode(enabled)
            val current = (profileState.value as? DataUiState.Success)?.data
            if (current != null) {
                firestoreRepo.saveFarmerProfile(current.copy(darkMode = enabled), isNew = false)
            }
        }
    }

    fun updateAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAlertsEnabled(enabled)
            val current = (profileState.value as? DataUiState.Success)?.data
            if (current != null) {
                firestoreRepo.saveFarmerProfile(current.copy(alertsEnabled = enabled), isNew = false)
            }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
