package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedDiseaseReportEntity::class,
        CachedSchemeEntity::class,
        CachedGuideEntity::class,
        PendingAnalysisEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KrushiDatabase : RoomDatabase() {
    abstract fun diseaseReportDao(): DiseaseReportDao
    abstract fun cachedSchemeDao(): CachedSchemeDao
    abstract fun cachedGuideDao(): CachedGuideDao
    abstract fun pendingAnalysisDao(): PendingAnalysisDao

    companion object {
        @Volatile
        private var INSTANCE: KrushiDatabase? = null

        fun getInstance(context: Context): KrushiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KrushiDatabase::class.java,
                    "krushi_sahayak_cache.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
