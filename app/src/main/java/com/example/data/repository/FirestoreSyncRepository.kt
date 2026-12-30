package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.ExamEntity
import com.example.data.local.RecitationRecordEntity
import com.example.data.local.ScheduleEventEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TuntasProgressEntity
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Syncs user-authored records to the provisioned named Firestore database.
 * Strictly scoped under /users/{uid}/... matching firestore.rules 1:1.
 * Never uses parameterless Firebase.firestore / getInstance().
 */
class FirestoreSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")
    }

    suspend fun syncUserProfile(
        displayName: String,
        appName: String,
        schoolName: String,
        slogan: String
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "displayName" to displayName.take(100),
                        "appName" to appName.trim().ifBlank { "LH QURAN AI" }.take(80),
                        "schoolName" to schoolName.trim().ifBlank { "SMP IT LUKMANUL HAKIM" }.take(150),
                        "slogan" to slogan.trim().take(160),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.take(100),
                        "appName" to appName.trim().ifBlank { "LH QURAN AI" }.take(80),
                        "schoolName" to schoolName.trim().ifBlank { "SMP IT LUKMANUL HAKIM" }.take(150),
                        "slogan" to slogan.trim().take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStudent(student: StudentEntity): Result<Unit> {
        var path = "users/unauthenticated/students"
        return try {
            val uid = requireUserId()
            val docId = "stu_${student.id.coerceAtLeast(1)}"
            val ref = db.collection("users").document(uid).collection("students").document(docId)
            path = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "fullName" to student.fullName.take(120),
                        "nis" to student.nis.take(40),
                        "className" to student.className.take(40),
                        "targetJuz" to student.targetJuz.coerceIn(1, 30),
                        "completedJuz" to student.completedJuz.coerceIn(0.0, 30.0),
                        "parentName" to student.parentName.take(120),
                        "notes" to student.notes.take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to student.fullName.take(120),
                        "nis" to student.nis.take(40),
                        "className" to student.className.take(40),
                        "targetJuz" to student.targetJuz.coerceIn(1, 30),
                        "completedJuz" to student.completedJuz.coerceIn(0.0, 30.0),
                        "parentName" to student.parentName.take(120),
                        "notes" to student.notes.take(500),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(studentId: Int): Result<Unit> {
        var path = "users/unauthenticated/students/stu_$studentId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("students").document("stu_$studentId")
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertRecord(record: RecitationRecordEntity): Result<Unit> {
        var path = "users/unauthenticated/records"
        return try {
            val uid = requireUserId()
            val docId = "rec_${record.id.coerceAtLeast(1)}"
            val ref = db.collection("users").document(uid).collection("records").document(docId)
            path = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "localRecordingPath" to record.recordingPath.take(500),
                    "statusName" to record.statusName,
                    "aiSummary" to record.aiSummary.take(1000),
                    "scoreAccuracy" to record.scoreAccuracy,
                    "scoreTajwid" to record.scoreTajwid,
                    "scoreMakhraj" to record.scoreMakhraj,
                    "scoreMad" to record.scoreMad,
                    "scoreFluency" to record.scoreFluency,
                    "totalScore" to record.totalScore,
                    "categoryLabel" to record.categoryLabel.take(40),
                    "teacherVerified" to record.teacherVerified,
                    "teacherNotes" to record.teacherNotes.take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "studentDocId" to record.studentId?.let { "stu_$it" },
                    "studentName" to record.studentName.take(120),
                    "className" to record.className.take(40),
                    "modeName" to record.modeName,
                    "surahNumber" to record.surahNumber.coerceIn(1, 114),
                    "surahName" to record.surahName.take(80),
                    "juz" to record.juz.coerceIn(1, 30),
                    "startAyah" to record.startAyah.coerceIn(1, 286),
                    "endAyah" to record.endAyah.coerceIn(record.startAyah.coerceIn(1, 286), 286),
                    "localRecordingPath" to record.recordingPath.take(500),
                    "durationSeconds" to record.durationSeconds.coerceIn(0, 7200),
                    "statusName" to record.statusName,
                    "aiConnected" to record.aiConnected,
                    "aiSummary" to record.aiSummary.take(1000),
                    "scoreAccuracy" to record.scoreAccuracy,
                    "scoreTajwid" to record.scoreTajwid,
                    "scoreMakhraj" to record.scoreMakhraj,
                    "scoreMad" to record.scoreMad,
                    "scoreFluency" to record.scoreFluency,
                    "totalScore" to record.totalScore,
                    "categoryLabel" to record.categoryLabel.take(40),
                    "teacherVerified" to record.teacherVerified,
                    "teacherNotes" to record.teacherNotes.take(1000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(recordId: Int): Result<Unit> {
        var path = "users/unauthenticated/records/rec_$recordId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("records").document("rec_$recordId")
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertExam(exam: ExamEntity): Result<Unit> {
        var path = "users/unauthenticated/exams"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("exams").document("exam_${exam.id.coerceAtLeast(1)}")
            path = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "finalScore" to exam.finalScore,
                    "status" to exam.status.take(40),
                    "teacherNotes" to exam.teacherNotes.take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "studentDocId" to exam.studentId?.let { "stu_$it" },
                    "studentName" to exam.studentName.take(120),
                    "className" to exam.className.take(40),
                    "juz" to exam.juz.coerceIn(1, 30),
                    "surahNumber" to exam.surahNumber.coerceIn(1, 114),
                    "surahName" to exam.surahName.take(80),
                    "startAyah" to exam.startAyah.coerceIn(1, 286),
                    "endAyah" to exam.endAyah.coerceIn(exam.startAyah.coerceIn(1, 286), 286),
                    "examType" to exam.examType,
                    "targetScore" to exam.targetScore.coerceIn(0, 100),
                    "finalScore" to exam.finalScore,
                    "status" to exam.status.take(40),
                    "teacherNotes" to exam.teacherNotes.take(1000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTuntas(item: TuntasProgressEntity): Result<Unit> {
        var path = "users/unauthenticated/tuntas_progress"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("tuntas_progress").document("tp_${item.id.coerceAtLeast(1)}")
            path = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "semester" to item.semester.take(80),
                        "targetJuzSemester" to item.targetJuzSemester.coerceIn(0.1, 30.0),
                        "achievedJuz" to item.achievedJuz.coerceIn(0.0, 30.0),
                        "setoranCount" to item.setoranCount.coerceIn(0, 10000),
                        "murajaahCount" to item.murajaahCount.coerceIn(0, 10000),
                        "graduationStatus" to item.graduationStatus.take(40),
                        "lastActivityType" to item.lastActivityType.take(40),
                        "lastSurahNote" to item.lastSurahNote.take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "studentName" to item.studentName.take(120),
                        "className" to item.className.take(40),
                        "semester" to item.semester.take(80),
                        "targetJuzSemester" to item.targetJuzSemester.coerceIn(0.1, 30.0),
                        "achievedJuz" to item.achievedJuz.coerceIn(0.0, 30.0),
                        "setoranCount" to item.setoranCount.coerceIn(0, 10000),
                        "murajaahCount" to item.murajaahCount.coerceIn(0, 10000),
                        "graduationStatus" to item.graduationStatus.take(40),
                        "lastActivityType" to item.lastActivityType.take(40),
                        "lastSurahNote" to item.lastSurahNote.take(500),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertSchedule(item: ScheduleEventEntity): Result<Unit> {
        var path = "users/unauthenticated/schedules"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("schedules").document("sch_${item.id.coerceAtLeast(1)}")
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to item.title.take(120),
                    "eventType" to item.eventType.take(40),
                    "studentOrClass" to item.studentOrClass.take(120),
                    "dateLabel" to item.dateLabel.take(60),
                    "timeLabel" to item.timeLabel.take(40),
                    "examinerName" to item.examinerName.take(120),
                    "status" to item.status.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExam(examId: Int): Result<Unit> {
        var path = "users/unauthenticated/exams/exam_$examId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("exams").document("exam_$examId")
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTuntas(itemId: Int): Result<Unit> {
        var path = "users/unauthenticated/tuntas_progress/tp_$itemId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("tuntas_progress").document("tp_$itemId")
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSchedule(eventId: Int): Result<Unit> {
        var path = "users/unauthenticated/schedules/sch_$eventId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("schedules").document("sch_$eventId")
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
