package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CropDoctorAiRepository
import com.example.core.localization.AppLanguage
import com.example.core.localization.stringsFor
import com.example.core.network.NetworkMonitor
import com.example.data.local.PendingAnalysisEntity
import com.example.data.model.DiseaseReport
import com.example.data.repository.KrushiFirestoreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CropAnalysisUiState {
    data object Idle : CropAnalysisUiState
    data object Analyzing : CropAnalysisUiState
    data class Success(val report: DiseaseReport, val bitmap: Bitmap?, val saved: Boolean) : CropAnalysisUiState
    data class QueuedOffline(val cropName: String, val bitmap: Bitmap?) : CropAnalysisUiState
    data class Error(val message: String) : CropAnalysisUiState
}

class CropDoctorViewModel(
    private val currentUserId: String,
    private val aiRepo: CropDoctorAiRepository,
    private val firestoreRepo: KrushiFirestoreRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    @Volatile
    var activeLanguage: AppLanguage = AppLanguage.ENGLISH

    private val _selectedCrop = MutableStateFlow("Tomato")
    val selectedCrop: StateFlow<String> = _selectedCrop.asStateFlow()

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    private val _selectedImagePath = MutableStateFlow<String?>(null)

    private val _analysisState = MutableStateFlow<CropAnalysisUiState>(CropAnalysisUiState.Idle)
    val analysisState: StateFlow<CropAnalysisUiState> = _analysisState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val pendingOfflineQueue: StateFlow<List<PendingAnalysisEntity>> =
        firestoreRepo.observePendingAnalyses(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun selectCrop(crop: String) {
        _selectedCrop.value = crop
    }

    fun onPhotoPickedFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val loaded = CropDoctorAiRepository.loadAndOptimizeBitmap(context, uri)
            if (loaded != null) {
                _selectedBitmap.value = loaded.first
                _selectedImagePath.value = loaded.second
                if (_analysisState.value !is CropAnalysisUiState.Analyzing) {
                    _analysisState.value = CropAnalysisUiState.Idle
                }
            } else {
                _analysisState.value = CropAnalysisUiState.Error(stringsFor(activeLanguage).imageReadError)
            }
        }
    }

    fun onPhotoCapturedBitmap(context: Context, bitmap: Bitmap) {
        viewModelScope.launch {
            val saved = CropDoctorAiRepository.saveCompressedBitmap(context, bitmap)
            _selectedBitmap.value = saved.first
            _selectedImagePath.value = saved.second
            if (_analysisState.value !is CropAnalysisUiState.Analyzing) {
                _analysisState.value = CropAnalysisUiState.Idle
            }
        }
    }

    fun analyzeSelectedCrop(language: AppLanguage) {
        val bitmap = _selectedBitmap.value ?: run {
            _analysisState.value = CropAnalysisUiState.Error(stringsFor(language).selectPhotoFirstError)
            return
        }
        val crop = _selectedCrop.value
        val imagePath = _selectedImagePath.value

        if (!networkMonitor.isCurrentlyOnline()) {
            viewModelScope.launch {
                if (imagePath != null) {
                    firestoreRepo.queuePendingAnalysis(
                        userId = currentUserId,
                        cropName = crop,
                        localImagePath = imagePath,
                        languageCode = language.code
                    )
                }
                _analysisState.value = CropAnalysisUiState.QueuedOffline(crop, bitmap)
            }
            return
        }

        runAnalysis(bitmap, crop, imagePath, language, pendingIdToRemove = null)
    }

    fun resumePendingAnalysis(pending: PendingAnalysisEntity) {
        viewModelScope.launch {
            val bitmap = CropDoctorAiRepository.loadFromFilePath(pending.localImagePath)
            if (bitmap == null) {
                firestoreRepo.removePendingAnalysis(pending.id)
                _statusBanner.value = stringsFor(activeLanguage).queuedImageMissingError
                return@launch
            }
            _selectedCrop.value = pending.cropName
            _selectedBitmap.value = bitmap
            _selectedImagePath.value = pending.localImagePath
            runAnalysis(
                bitmap = bitmap,
                crop = pending.cropName,
                imagePath = pending.localImagePath,
                language = AppLanguage.fromCode(pending.languageCode),
                pendingIdToRemove = pending.id
            )
        }
    }

    private fun runAnalysis(
        bitmap: Bitmap,
        crop: String,
        imagePath: String?,
        language: AppLanguage,
        pendingIdToRemove: Long?
    ) {
        viewModelScope.launch {
            _analysisState.value = CropAnalysisUiState.Analyzing
            try {
                val result = aiRepo.analyzeCropImage(
                    bitmap = bitmap,
                    cropName = crop,
                    language = language,
                    userId = currentUserId,
                    localImagePath = imagePath
                )
                result.onSuccess { report ->
                    if (pendingIdToRemove != null) {
                        firestoreRepo.removePendingAnalysis(pendingIdToRemove)
                    }
                    _analysisState.value = CropAnalysisUiState.Success(
                        report = report,
                        bitmap = bitmap,
                        saved = false
                    )
                }.onFailure { err ->
                    _analysisState.value = CropAnalysisUiState.Error(
                        err.localizedMessage ?: stringsFor(language).analysisFailedError
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error during analysis", e)
                _analysisState.value = CropAnalysisUiState.Error(
                    e.localizedMessage ?: stringsFor(language).analysisFailedError
                )
            }
        }
    }

    fun saveCurrentReport() {
        val current = _analysisState.value as? CropAnalysisUiState.Success ?: return
        if (current.saved) return
        viewModelScope.launch {
            val res = firestoreRepo.saveDiseaseReport(current.report)
            res.onSuccess {
                _analysisState.value = current.copy(saved = true)
                _statusBanner.value = stringsFor(activeLanguage).reportSavedToast
            }.onFailure { err ->
                val strings = stringsFor(activeLanguage)
                _statusBanner.value = "${strings.reportSavedOfflinePending}: ${err.localizedMessage ?: strings.offlineStatusLabel}"
                _analysisState.value = current.copy(saved = true)
            }
        }
    }

    fun deleteSavedReport(reportId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteDiseaseReport(reportId)
        }
    }

    fun resetForNewScan() {
        _selectedBitmap.value = null
        _selectedImagePath.value = null
        _analysisState.value = CropAnalysisUiState.Idle
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private companion object {
        const val TAG = "CropDoctorVM"
    }
}
