package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.CachedGuideEntity
import com.example.data.local.CachedSchemeEntity
import com.example.data.local.CachedDiseaseReportEntity
import com.example.data.local.KrushiDatabase
import com.example.data.local.PendingAnalysisEntity
import com.example.data.model.DiseaseReport
import com.example.data.model.DiseaseSeverity
import com.example.data.model.FarmerProfile
import com.example.data.model.GovernmentScheme
import com.example.data.model.SavedGuide
import com.example.data.model.SavedScheme
import com.example.data.model.SchemeCategory
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class KrushiFirestoreRepository(
    private val db: FirebaseFirestore,
    private val localDb: KrushiDatabase,
    private val auth: FirebaseAuth
) {
    constructor(context: Context, auth: FirebaseAuth) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        localDb = KrushiDatabase.getInstance(context),
        auth = auth
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeFarmerProfile(userId: String): Flow<FarmerProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(FarmerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, "users/$userId")
                }
                throw error
            }

    suspend fun saveFarmerProfile(profile: FarmerProfile, isNew: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "users/$uid"
        return try {
            check(uid == profile.userId) { "Refusing cross-user profile write." }
            require(profile.fullName.isNotBlank()) { "Farmer name is required" }
            require(profile.state.isNotBlank() && profile.district.isNotBlank()) { "State and district are required" }

            val docRef = db.collection("users").document(uid)
            if (isNew) {
                docRef.set(profile.toCreateMap()).await()
            } else {
                val existing = docRef.get().await()
                if (existing.exists()) {
                    docRef.update(profile.toUpdateMap()).await()
                } else {
                    docRef.set(profile.toCreateMap()).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeDiseaseReports(userId: String): Flow<List<DiseaseReport>> =
        db.collection("users").document(userId).collection("disease_reports")
            .snapshots()
            .map { snapshot ->
                val list = snapshot.toObjects(
                    DiseaseReport::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                list
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "users/$userId/disease_reports")
                }
                throw error
            }

    fun observeOfflineCachedReports(userId: String): Flow<List<DiseaseReport>> =
        localDb.diseaseReportDao().observeReports(userId).map { entities ->
            entities.map { entity ->
                DiseaseReport(
                    id = entity.reportId,
                    userId = entity.userId,
                    cropName = entity.cropName,
                    diseaseName = entity.diseaseName,
                    description = entity.description,
                    symptoms = entity.symptomsJoined.split("\n").filter { it.isNotBlank() },
                    causes = entity.causesJoined.split("\n").filter { it.isNotBlank() },
                    severity = entity.severity,
                    confidencePercent = entity.confidencePercent,
                    organicTreatments = entity.organicTreatmentsJoined.split("\n").filter { it.isNotBlank() },
                    preventiveMeasures = entity.preventiveMeasuresJoined.split("\n").filter { it.isNotBlank() },
                    nextSteps = entity.nextStepsJoined.split("\n").filter { it.isNotBlank() },
                    uncertain = entity.uncertain,
                    languageCode = entity.languageCode,
                    localImagePath = entity.localImagePath,
                    createdAt = Timestamp(Date(entity.timestampMillis)),
                    updatedAt = Timestamp(Date(entity.timestampMillis))
                )
            }
        }

    suspend fun cacheReportsLocally(userId: String, reports: List<DiseaseReport>) {
        if (reports.isEmpty()) return
        val entities = reports.map { report ->
            CachedDiseaseReportEntity(
                reportId = report.id.ifBlank { "rep_${System.currentTimeMillis()}" },
                userId = userId,
                cropName = report.cropName,
                diseaseName = report.diseaseName,
                description = report.description,
                symptomsJoined = report.symptoms.joinToString("\n"),
                causesJoined = report.causes.joinToString("\n"),
                severity = DiseaseSeverity.fromWire(report.severity).wireValue,
                confidencePercent = report.confidencePercent,
                organicTreatmentsJoined = report.organicTreatments.joinToString("\n"),
                preventiveMeasuresJoined = report.preventiveMeasures.joinToString("\n"),
                nextStepsJoined = report.nextSteps.joinToString("\n"),
                uncertain = report.uncertain,
                languageCode = report.languageCode,
                localImagePath = report.localImagePath,
                timestampMillis = (report.createdAt ?: Timestamp.now()).toDate().time
            )
        }
        localDb.diseaseReportDao().upsertAll(entities)
    }

    suspend fun saveDiseaseReport(report: DiseaseReport): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val collectionRef = db.collection("users").document(uid).collection("disease_reports")
        val docRef = collectionRef.document()
        val payload = report.copy(userId = uid).toCreateMap()

        // Cache locally immediately so offline users keep access
        localDb.diseaseReportDao().upsert(
            CachedDiseaseReportEntity(
                reportId = docRef.id,
                userId = uid,
                cropName = report.cropName,
                diseaseName = report.diseaseName,
                description = report.description,
                symptomsJoined = report.symptoms.joinToString("\n"),
                causesJoined = report.causes.joinToString("\n"),
                severity = DiseaseSeverity.fromWire(report.severity).wireValue,
                confidencePercent = report.confidencePercent,
                organicTreatmentsJoined = report.organicTreatments.joinToString("\n"),
                preventiveMeasuresJoined = report.preventiveMeasures.joinToString("\n"),
                nextStepsJoined = report.nextSteps.joinToString("\n"),
                uncertain = report.uncertain,
                languageCode = report.languageCode,
                localImagePath = report.localImagePath,
                timestampMillis = System.currentTimeMillis()
            )
        )

        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDiseaseReport(reportId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val docPath = "users/$uid/disease_reports/$reportId"
        return try {
            require(reportId.isNotBlank()) { "Report ID is required" }
            localDb.diseaseReportDao().delete(uid, reportId)
            db.collection("users").document(uid)
                .collection("disease_reports").document(reportId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeSavedSchemes(userId: String): Flow<List<SavedScheme>> =
        db.collection("users").document(userId).collection("saved_schemes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SavedScheme::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "users/$userId/saved_schemes")
                }
                throw error
            }

    fun observeOfflineSavedSchemes(userId: String): Flow<List<CachedSchemeEntity>> =
        localDb.cachedSchemeDao().observeSavedSchemes(userId)

    suspend fun toggleSaveScheme(scheme: GovernmentScheme, currentlySaved: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val docRef = db.collection("users").document(uid)
            .collection("saved_schemes").document(scheme.id)
        return try {
            if (currentlySaved) {
                localDb.cachedSchemeDao().delete(uid, scheme.id)
                docRef.delete().await()
            } else {
                localDb.cachedSchemeDao().upsert(
                    CachedSchemeEntity(
                        schemeId = scheme.id,
                        userId = uid,
                        name = scheme.name,
                        department = scheme.department,
                        category = scheme.category.label,
                        state = scheme.state,
                        benefits = scheme.benefits,
                        officialPortal = scheme.officialPortal,
                        savedAtMillis = System.currentTimeMillis()
                    )
                )
                val saved = SavedScheme(
                    userId = uid,
                    schemeId = scheme.id,
                    schemeName = scheme.name,
                    category = scheme.category.label,
                    state = scheme.state,
                    department = scheme.department
                )
                docRef.set(saved.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlySaved) OperationType.DELETE else OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeSavedGuides(userId: String): Flow<List<SavedGuide>> =
        db.collection("users").document(userId).collection("saved_guides")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SavedGuide::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "users/$userId/saved_guides")
                }
                throw error
            }

    suspend fun cacheViewedGuide(userId: String, guideId: String, guideType: String, title: String, summary: String) {
        localDb.cachedGuideDao().upsert(
            CachedGuideEntity(
                guideId = guideId,
                userId = userId,
                guideType = guideType,
                title = title,
                summary = summary,
                viewedAtMillis = System.currentTimeMillis()
            )
        )
    }

    fun observeCachedGuides(userId: String): Flow<List<CachedGuideEntity>> =
        localDb.cachedGuideDao().observeCachedGuides(userId)

    suspend fun toggleSaveGuide(guideId: String, guideType: String, title: String, currentlySaved: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not authenticated"))
        val docRef = db.collection("users").document(uid)
            .collection("saved_guides").document(guideId)
        return try {
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                val model = SavedGuide(
                    userId = uid,
                    guideId = guideId,
                    guideType = guideType,
                    title = title
                )
                docRef.set(model.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlySaved) OperationType.DELETE else OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observePendingAnalyses(userId: String): Flow<List<PendingAnalysisEntity>> =
        localDb.pendingAnalysisDao().observePending(userId)

    suspend fun queuePendingAnalysis(userId: String, cropName: String, localImagePath: String, languageCode: String) {
        localDb.pendingAnalysisDao().insert(
            PendingAnalysisEntity(
                userId = userId,
                cropName = cropName,
                localImagePath = localImagePath,
                languageCode = languageCode,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun removePendingAnalysis(id: Long) {
        localDb.pendingAnalysisDao().deleteById(id)
    }

    // Fetch optional admin-updated schemes from Firestore and merge with verified baseline catalog
    suspend fun fetchRemoteSchemesCatalog(): List<GovernmentScheme> {
        return try {
            requireUserId()
            val snap = db.collection("government_schemes").get().await()
            val remote = snap.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                val name = data["name"] as? String ?: return@mapNotNull null
                val dept = data["department"] as? String ?: ""
                val catStr = data["category"] as? String ?: "Central Government"
                val category = SchemeCategory.entries.firstOrNull {
                    it.label.equals(catStr, ignoreCase = true) || it.name.equals(catStr, ignoreCase = true)
                } ?: SchemeCategory.CENTRAL
                GovernmentScheme(
                    id = doc.id,
                    name = name,
                    department = dept,
                    category = category,
                    state = data["state"] as? String ?: "All India",
                    cropTags = (data["cropTags"] as? List<*>)?.mapNotNull { it as? String } ?: listOf("All Crops"),
                    description = data["description"] as? String ?: "",
                    eligibilityCriteria = (data["eligibilityCriteria"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    requiredDocuments = (data["requiredDocuments"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    benefits = data["benefits"] as? String ?: "",
                    applicationProcess = (data["applicationProcess"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    deadline = data["deadline"] as? String ?: "Check official portal",
                    officialPortal = data["officialPortal"] as? String ?: "https://www.myscheme.gov.in/",
                    helpline = data["helpline"] as? String ?: "1800-180-1551",
                    lastUpdated = data["lastUpdated"] as? String ?: "2026-01",
                    source = data["source"] as? String ?: "Official Govt Portal",
                    nameMr = data["name_mr"] as? String,
                    departmentMr = data["department_mr"] as? String,
                    descriptionMr = data["description_mr"] as? String,
                    benefitsMr = data["benefits_mr"] as? String,
                    eligibilityCriteriaMr = (data["eligibilityCriteria_mr"] as? List<*>)?.mapNotNull { it as? String },
                    requiredDocumentsMr = (data["requiredDocuments_mr"] as? List<*>)?.mapNotNull { it as? String },
                    applicationProcessMr = (data["applicationProcess_mr"] as? List<*>)?.mapNotNull { it as? String },
                    deadlineMr = data["deadline_mr"] as? String,
                    helplineMr = data["helpline_mr"] as? String,
                    sourceMr = data["source_mr"] as? String
                )
            }
            val merged = LinkedHashMap<String, GovernmentScheme>()
            SchemesCatalogData.officialSchemes.forEach { merged[it.id] = it }
            remote.forEach { merged[it.id] = it }
            merged.values.toList()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Using bundled verified schemes catalog: ${e.message}")
            SchemesCatalogData.officialSchemes
        }
    }

    private companion object {
        const val TAG = "KrushiFirestoreRepo"
    }
}
