package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val latinName: String,
    val translationId: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@Entity(
    tableName = "cached_ayahs",
    primaryKeys = ["surahNumber", "ayahNumberInSurah"]
)
data class CachedAyahEntity(
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val uthmaniText: String,
    val tajweedRawText: String,
    val translationId: String,
    val audioUrl: String,
    val juz: Int
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val nis: String = "",
    val className: String,
    val targetJuz: Int = 5,
    val completedJuz: Double = 0.0,
    val parentName: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recitation_records")
data class RecitationRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int? = null,
    val studentName: String,
    val className: String,
    val modeName: String, // DETEKSI, TAHSIN, TAHFIZ, UJIAN
    val surahNumber: Int,
    val surahName: String,
    val juz: Int,
    val startAyah: Int,
    val endAyah: Int,
    val recordingPath: String = "",
    val durationSeconds: Int = 0,
    val statusName: String, // CORRECT, ERROR, NEEDS_VERIFICATION, UNREAD
    val aiConnected: Boolean = false,
    val aiSummary: String = "",
    val scoreAccuracy: Int? = null,
    val scoreTajwid: Int? = null,
    val scoreMakhraj: Int? = null,
    val scoreMad: Int? = null,
    val scoreFluency: Int? = null,
    val totalScore: Double? = null,
    val categoryLabel: String = "Belum Dinilai",
    val teacherVerified: Boolean = false,
    val teacherNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int? = null,
    val studentName: String,
    val className: String,
    val juz: Int,
    val surahNumber: Int,
    val surahName: String,
    val startAyah: Int,
    val endAyah: Int,
    val examType: String, // TAHSIN, TAHFIZ, TASMI, MUNAQASYAH
    val targetScore: Int = 80,
    val finalScore: Double? = null,
    val status: String = "Terjadwal", // Terjadwal, Menunggu Verifikasi, Lulus, Mengulang
    val teacherNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tuntas_progress")
data class TuntasProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int? = null,
    val studentName: String,
    val className: String,
    val semester: String, // e.g., "Semester Ganjil 2026/2027"
    val targetJuzSemester: Double,
    val achievedJuz: Double,
    val setoranCount: Int = 0,
    val murajaahCount: Int = 0,
    val graduationStatus: String = "Dalam Proses", // Belum Mulai, Dalam Proses, Siap Munaqasyah, Tuntas / Lulus
    val lastActivityType: String = "Setoran", // Setoran, Murajaah
    val lastSurahNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "schedule_events")
data class ScheduleEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val eventType: String, // Munaqasyah, Tasmi', Setoran Akbar
    val studentOrClass: String,
    val dateLabel: String,
    val timeLabel: String,
    val examinerName: String = "",
    val status: String = "Terjadwal"
)
