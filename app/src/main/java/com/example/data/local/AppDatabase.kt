package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedSurahEntity::class,
        CachedAyahEntity::class,
        StudentEntity::class,
        RecitationRecordEntity::class,
        ExamEntity::class,
        TuntasProgressEntity::class,
        ScheduleEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quranCacheDao(): QuranCacheDao
    abstract fun studentDao(): StudentDao
    abstract fun recitationRecordDao(): RecitationRecordDao
    abstract fun examDao(): ExamDao
    abstract fun tuntasProgressDao(): TuntasProgressDao
    abstract fun scheduleEventDao(): ScheduleEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lh_quran_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
