package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranCacheDao {
    @Query("SELECT * FROM cached_surahs ORDER BY number ASC")
    fun observeSurahs(): Flow<List<CachedSurahEntity>>

    @Query("SELECT * FROM cached_surahs ORDER BY number ASC")
    suspend fun getSurahsOnce(): List<CachedSurahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<CachedSurahEntity>)

    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumberInSurah ASC")
    suspend fun getAyahsForSurah(surahNumber: Int): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY fullName ASC")
    fun observeAll(): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentEntity): Long

    @Update
    suspend fun update(student: StudentEntity)

    @Delete
    suspend fun delete(student: StudentEntity)

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int
}

@Dao
interface RecitationRecordDao {
    @Query("SELECT * FROM recitation_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RecitationRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RecitationRecordEntity): Long

    @Update
    suspend fun update(record: RecitationRecordEntity)

    @Delete
    suspend fun delete(record: RecitationRecordEntity)

    @Query("SELECT * FROM recitation_records WHERE recordingPath != ''")
    suspend fun getAllWithRecordings(): List<RecitationRecordEntity>

    @Query("UPDATE recitation_records SET recordingPath = '', durationSeconds = 0 WHERE id = :id")
    suspend fun clearRecordingPath(id: Int)
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exam: ExamEntity): Long

    @Update
    suspend fun update(exam: ExamEntity)

    @Delete
    suspend fun delete(exam: ExamEntity)
}

@Dao
interface TuntasProgressDao {
    @Query("SELECT * FROM tuntas_progress ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<TuntasProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TuntasProgressEntity): Long

    @Update
    suspend fun update(item: TuntasProgressEntity)

    @Delete
    suspend fun delete(item: TuntasProgressEntity)
}

@Dao
interface ScheduleEventDao {
    @Query("SELECT * FROM schedule_events ORDER BY id DESC")
    fun observeAll(): Flow<List<ScheduleEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ScheduleEventEntity): Long

    @Update
    suspend fun update(item: ScheduleEventEntity)

    @Delete
    suspend fun delete(item: ScheduleEventEntity)
}
