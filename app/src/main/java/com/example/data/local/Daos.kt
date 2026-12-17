package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DiseaseReportDao {
    @Query("SELECT * FROM cached_disease_reports WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeReports(userId: String): Flow<List<CachedDiseaseReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedDiseaseReportEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedDiseaseReportEntity)

    @Query("DELETE FROM cached_disease_reports WHERE userId = :userId AND reportId = :reportId")
    suspend fun delete(userId: String, reportId: String)
}

@Dao
interface CachedSchemeDao {
    @Query("SELECT * FROM cached_schemes WHERE userId = :userId ORDER BY savedAtMillis DESC")
    fun observeSavedSchemes(userId: String): Flow<List<CachedSchemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedSchemeEntity)

    @Query("DELETE FROM cached_schemes WHERE userId = :userId AND schemeId = :schemeId")
    suspend fun delete(userId: String, schemeId: String)
}

@Dao
interface CachedGuideDao {
    @Query("SELECT * FROM cached_guides WHERE userId = :userId ORDER BY viewedAtMillis DESC")
    fun observeCachedGuides(userId: String): Flow<List<CachedGuideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedGuideEntity)
}

@Dao
interface PendingAnalysisDao {
    @Query("SELECT * FROM pending_crop_analyses WHERE userId = :userId ORDER BY createdAtMillis ASC")
    fun observePending(userId: String): Flow<List<PendingAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PendingAnalysisEntity): Long

    @Query("DELETE FROM pending_crop_analyses WHERE id = :id")
    suspend fun deleteById(id: Long)
}
