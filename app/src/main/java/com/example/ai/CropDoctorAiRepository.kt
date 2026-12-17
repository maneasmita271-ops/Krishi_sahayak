package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.core.localization.AppLanguage
import com.example.data.model.DiseaseReport
import com.example.data.model.DiseaseSeverity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

private const val TAG = "CropDoctorAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class CropDoctorAiRepository {

    private val diseaseSchema = Schema.obj(
        properties = mapOf(
            "diseaseName" to Schema.string("Name of the suspected crop disease, pest damage, nutrient deficiency, Healthy Crop, or Unclear Image"),
            "description" to Schema.string("Clear, simple 2-3 sentence explanation in the requested language for a farmer"),
            "symptoms" to Schema.array(Schema.string(), "List of 2-5 visible symptoms seen in the image"),
            "causes" to Schema.array(Schema.string(), "List of 1-4 likely causes (fungus, bacteria, virus, pest, nutrient stress, weather)"),
            "severity" to Schema.enumeration(listOf("LOW", "MEDIUM", "HIGH", "UNKNOWN"), "Estimated severity"),
            "confidencePercent" to Schema.integer("Confidence from 0 to 100"),
            "organicTreatments" to Schema.array(Schema.string(), "Safe organic, cultural, and non-chemical management recommendations"),
            "preventiveMeasures" to Schema.array(Schema.string(), "Practical preventive measures for the field"),
            "nextSteps" to Schema.array(Schema.string(), "Recommended next steps including consulting local KVK / Agriculture Officer"),
            "uncertain" to Schema.boolean("True if the image is blurry, too dark, not a crop/plant, or diagnosis cannot be made confidently")
        )
    )

    private fun buildSystemInstruction() = content {
        text(
            """
            You are Krushi Sahayak Crop Doctor, an expert Indian agricultural plant pathologist assisting Indian farmers.
            Rules:
            1. Write ALL human-readable fields (diseaseName, description, symptoms, causes, organicTreatments, preventiveMeasures, nextSteps) strictly in the requested target language using simple, clear farmer-friendly wording. Keep enum 'severity' as LOW, MEDIUM, HIGH, or UNKNOWN.
            2. Inspect the uploaded photo carefully. If the photo is blurry, dark, shows no plant/crop leaf, or symptoms are too ambiguous to identify confidently, set uncertain = true, severity = "UNKNOWN", confidencePercent = 0, and explain clearly how to take a clearer close-up photo.
            3. NEVER invent or prescribe specific chemical pesticide brand names or exact chemical dosages. Prioritize safe organic, cultural, sanitation, and mechanical treatments, and advise verifying any chemical spray with the local Krishi Vigyan Kendra (KVK) or Agriculture Officer.
            """.trimIndent()
        )
    }

    private fun createDiagnosisConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = diseaseSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createDiagnosisConfig(ThinkingLevel.LOW),
            systemInstruction = buildSystemInstruction()
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createDiagnosisConfig(ThinkingLevel.MINIMAL),
            systemInstruction = buildSystemInstruction()
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeCropImage(
        bitmap: Bitmap,
        cropName: String,
        language: AppLanguage,
        userId: String,
        localImagePath: String?
    ): Result<DiseaseReport> {
        return try {
            val promptContent = content {
                image(bitmap)
                text(
                    """
                    Selected Crop: $cropName
                    Target Language for Output: ${language.englishName} (${language.nativeName})
                    Analyze visible leaf/plant symptoms in this photo and respond strictly matching the JSON schema.
                    """.trimIndent()
                )
            }

            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI model returned an empty response."))
            }

            val json = JSONObject(jsonString)
            val report = DiseaseReport(
                userId = userId,
                cropName = cropName,
                diseaseName = json.optString("diseaseName", "Uncertain Diagnosis").ifBlank { "Uncertain Diagnosis" },
                description = json.optString("description", "").ifBlank { "Unable to extract details." },
                symptoms = json.optJSONArray("symptoms").toStringList(),
                causes = json.optJSONArray("causes").toStringList(),
                severity = DiseaseSeverity.fromWire(json.optString("severity", "UNKNOWN")).wireValue,
                confidencePercent = json.optInt("confidencePercent", 0).coerceIn(0, 100),
                organicTreatments = json.optJSONArray("organicTreatments").toStringList(),
                preventiveMeasures = json.optJSONArray("preventiveMeasures").toStringList(),
                nextSteps = json.optJSONArray("nextSteps").toStringList(),
                uncertain = json.optBoolean("uncertain", false),
                languageCode = language.code,
                localImagePath = localImagePath
            )
            Result.success(report)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Crop disease analysis timed out after fallback", e)
            Result.failure(Exception("Analysis timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Crop disease analysis failed", e)
            Result.failure(e)
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx ->
            optString(idx)?.takeIf { it.isNotBlank() }
        }
    }

    companion object {
        // Compress and resize crop photos well under 20MB for fast low-network rural upload
        suspend fun loadAndOptimizeBitmap(context: Context, uri: Uri): Pair<Bitmap, String>? =
            withContext(Dispatchers.IO) {
                try {
                    val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
                    val raw = input.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
                    val scaled = scaleBitmap(raw, maxDim = 1024)
                    val savedPath = saveCompressedImage(context, scaled)
                    scaled to savedPath
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to optimize image from Uri", e)
                    null
                }
            }

        suspend fun loadFromFilePath(path: String): Bitmap? = withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                if (!file.exists()) return@withContext null
                BitmapFactory.decodeFile(file.absolutePath)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load cached bitmap", e)
                null
            }
        }

        suspend fun saveCompressedBitmap(context: Context, bitmap: Bitmap): Pair<Bitmap, String> =
            withContext(Dispatchers.IO) {
                val scaled = scaleBitmap(bitmap, maxDim = 1024)
                val path = saveCompressedImage(context, scaled)
                scaled to path
            }

        private fun scaleBitmap(source: Bitmap, maxDim: Int): Bitmap {
            val width = source.width
            val height = source.height
            val longest = max(width, height)
            if (longest <= maxDim) return source
            val ratio = maxDim.toFloat() / longest.toFloat()
            val targetW = (width * ratio).toInt().coerceAtLeast(1)
            val targetH = (height * ratio).toInt().coerceAtLeast(1)
            return Bitmap.createScaledBitmap(source, targetW, targetH, true)
        }

        private fun saveCompressedImage(context: Context, bitmap: Bitmap): String {
            val dir = File(context.filesDir, "crop_scans").apply { mkdirs() }
            val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            return file.absolutePath
        }
    }
}
