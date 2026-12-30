package com.example.data.repository

import com.example.data.local.ExamDao
import com.example.data.local.ExamEntity
import com.example.data.local.RecitationRecordDao
import com.example.data.local.RecitationRecordEntity
import com.example.data.local.ScheduleEventDao
import com.example.data.local.ScheduleEventEntity
import com.example.data.local.StudentDao
import com.example.data.local.StudentEntity
import com.example.data.local.TuntasProgressDao
import com.example.data.local.TuntasProgressEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class AppDataRepository(
    private val studentDao: StudentDao,
    private val recordDao: RecitationRecordDao,
    private val examDao: ExamDao,
    private val tuntasDao: TuntasProgressDao,
    private val scheduleDao: ScheduleEventDao
) {
    val students: Flow<List<StudentEntity>> = studentDao.observeAll()
    val records: Flow<List<RecitationRecordEntity>> = recordDao.observeAll()
    val exams: Flow<List<ExamEntity>> = examDao.observeAll()
    val tuntasProgress: Flow<List<TuntasProgressEntity>> = tuntasDao.observeAll()
    val schedules: Flow<List<ScheduleEventEntity>> = scheduleDao.observeAll()

    suspend fun saveStudent(student: StudentEntity): Long = studentDao.insert(student)
    suspend fun updateStudent(student: StudentEntity) = studentDao.update(student)
    suspend fun deleteStudent(student: StudentEntity) = studentDao.delete(student)

    suspend fun saveRecord(record: RecitationRecordEntity): Long = recordDao.insert(record)
    suspend fun updateRecord(record: RecitationRecordEntity) = recordDao.update(record)

    suspend fun deleteRecord(record: RecitationRecordEntity) = withContext(Dispatchers.IO) {
        if (record.recordingPath.isNotBlank()) {
            runCatching { File(record.recordingPath).delete() }
        }
        recordDao.delete(record)
    }

    suspend fun deleteAllRecordings(): Int = withContext(Dispatchers.IO) {
        val withAudio = recordDao.getAllWithRecordings()
        var deletedCount = 0
        for (item in withAudio) {
            val file = File(item.recordingPath)
            if (file.exists() && file.delete()) {
                deletedCount++
            }
            recordDao.clearRecordingPath(item.id)
        }
        deletedCount
    }

    suspend fun saveExam(exam: ExamEntity): Long = examDao.insert(exam)
    suspend fun updateExam(exam: ExamEntity) = examDao.update(exam)
    suspend fun deleteExam(exam: ExamEntity) = examDao.delete(exam)

    suspend fun saveTuntas(item: TuntasProgressEntity): Long = tuntasDao.insert(item)
    suspend fun updateTuntas(item: TuntasProgressEntity) = tuntasDao.update(item)
    suspend fun deleteTuntas(item: TuntasProgressEntity) = tuntasDao.delete(item)

    suspend fun saveSchedule(item: ScheduleEventEntity): Long = scheduleDao.insert(item)
    suspend fun deleteSchedule(item: ScheduleEventEntity) = scheduleDao.delete(item)
}
