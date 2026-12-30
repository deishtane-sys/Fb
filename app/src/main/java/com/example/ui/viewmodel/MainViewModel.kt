package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.data.local.ExamEntity
import com.example.data.local.RecitationRecordEntity
import com.example.data.local.ScheduleEventEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TuntasProgressEntity
import com.example.data.model.AppRoute
import com.example.data.model.AyahContent
import com.example.data.model.ExamType
import com.example.data.model.RecitationAnalysisResult
import com.example.data.model.RecitationMode
import com.example.data.model.RecitationStatus
import com.example.data.model.SchoolSettings
import com.example.data.model.SurahSummary
import com.example.data.model.ThemePreference
import com.example.data.model.UserRole
import com.example.util.ReportExporter
import com.example.util.ScoringCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuranUiState(
    val surahs: List<SurahSummary> = emptyList(),
    val isLoadingSurahs: Boolean = false,
    val surahError: String? = null,
    val selectedJuzFilter: Int? = null, // null = Semua, 1..30
    val selectedSurahNumber: Int = 1, // Default: Al-Fatihah
    val ayahs: List<AyahContent> = emptyList(),
    val isLoadingAyahs: Boolean = false,
    val ayahError: String? = null,
    val startAyah: Int = 1,
    val endAyah: Int = 7,
    val currentAyahIndex: Int = 0, // Active index in range (0-based relative to startAyah..endAyah)
    val showTranslation: Boolean = true,
    val showTajweedColors: Boolean = true,
    val revealTahfizText: Boolean = false,
    val tahfizHintWordsCount: Int = 0,
    val ayahStatuses: Map<Int, RecitationStatus> = emptyMap()
) {
    val selectedSurah: SurahSummary?
        get() = surahs.firstOrNull { it.number == selectedSurahNumber }

    val rangeAyahs: List<AyahContent>
        get() = ayahs.filter { it.ayahNumberInSurah in startAyah..endAyah }

    val activeAyah: AyahContent?
        get() {
            val list = rangeAyahs
            return if (list.isEmpty()) null else list[currentAyahIndex.coerceIn(0, list.lastIndex)]
        }
}

data class ActiveExamConfig(
    val studentId: Int? = null,
    val studentName: String = "",
    val className: String = "",
    val examType: ExamType = ExamType.TAHFIZ,
    val targetScore: Int = 80
)

class MainViewModel(private val container: AppContainer) : ViewModel() {

    private val _currentRoute = MutableStateFlow(AppRoute.HOME)
    val currentRoute: StateFlow<AppRoute> = _currentRoute.asStateFlow()

    private val _activeRecitationMode = MutableStateFlow(RecitationMode.DETEKSI)
    val activeRecitationMode: StateFlow<RecitationMode> = _activeRecitationMode.asStateFlow()

    private val _quranState = MutableStateFlow(QuranUiState())
    val quranState: StateFlow<QuranUiState> = _quranState.asStateFlow()

    private val _analysisResult = MutableStateFlow<RecitationAnalysisResult?>(null)
    val analysisResult: StateFlow<RecitationAnalysisResult?> = _analysisResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _lastSavedRecordId = MutableStateFlow<Long?>(null)
    val lastSavedRecordId: StateFlow<Long?> = _lastSavedRecordId.asStateFlow()

    private val _selectedStudentId = MutableStateFlow<Int?>(null)
    val selectedStudentId: StateFlow<Int?> = _selectedStudentId.asStateFlow()

    private val _examConfig = MutableStateFlow(ActiveExamConfig())
    val examConfig: StateFlow<ActiveExamConfig> = _examConfig.asStateFlow()

    private val _teacherInitialTab = MutableStateFlow(0)
    val teacherInitialTab: StateFlow<Int> = _teacherInitialTab.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    val isAiConnected: Boolean get() = container.aiRepository.isConnected
    val aiStatusLabel: String get() = container.aiRepository.statusLabel
    val aiSetupInstructions: String get() = container.aiRepository.setupInstructions

    val settings: StateFlow<SchoolSettings> = container.preferencesManager.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SchoolSettings())

    val recordingState: StateFlow<RecordingState> = container.recorderController.state
    val playbackState: StateFlow<PlaybackState> = container.playerController.state

    val students: StateFlow<List<StudentEntity>> = container.dataRepository.students
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val records: StateFlow<List<RecitationRecordEntity>> = container.dataRepository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exams: StateFlow<List<ExamEntity>> = container.dataRepository.exams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tuntasProgress: StateFlow<List<TuntasProgressEntity>> = container.dataRepository.tuntasProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedules: StateFlow<List<ScheduleEventEntity>> = container.dataRepository.schedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadSurahs()
        loadSurah(1)
    }

    fun navigateTo(route: AppRoute) {
        when (route) {
            AppRoute.DETEKSI_AI -> {
                _activeRecitationMode.value = RecitationMode.DETEKSI
                _quranState.update { it.copy(revealTahfizText = true, tahfizHintWordsCount = 0) }
            }
            AppRoute.TAHSIN -> {
                _activeRecitationMode.value = RecitationMode.TAHSIN
                _quranState.update { it.copy(revealTahfizText = true, tahfizHintWordsCount = 0) }
            }
            AppRoute.TAHFIZ -> {
                _activeRecitationMode.value = RecitationMode.TAHFIZ
                _quranState.update { it.copy(revealTahfizText = false, tahfizHintWordsCount = 0) }
            }
            AppRoute.UJIAN -> {
                _activeRecitationMode.value = RecitationMode.UJIAN
                _quranState.update { it.copy(revealTahfizText = false, tahfizHintWordsCount = 0) }
            }
            AppRoute.DASHBOARD_GURU -> _teacherInitialTab.value = 0
            AppRoute.DATA_SISWA -> _teacherInitialTab.value = 1
            AppRoute.REKAP_NILAI -> _teacherInitialTab.value = 2
            else -> Unit
        }
        _currentRoute.value = route
    }

    fun goBackHome() {
        container.playerController.stop()
        if (recordingState.value.isRecording) {
            container.recorderController.stopRecording()
        }
        _currentRoute.value = AppRoute.HOME
    }

    fun loadSurahs(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _quranState.update { it.copy(isLoadingSurahs = true, surahError = null) }
            val result = container.quranRepository.loadSurahList(forceRefresh)
            result.onSuccess { list ->
                _quranState.update { it.copy(surahs = list, isLoadingSurahs = false, surahError = null) }
            }.onFailure { err ->
                _quranState.update {
                    it.copy(
                        isLoadingSurahs = false,
                        surahError = "Gagal memuat daftar surah terverifikasi. Periksa koneksi internet Anda."
                    )
                }
                emitMessage(err.localizedMessage ?: "Gagal memuat daftar surah")
            }
        }
    }

    fun loadSurah(surahNumber: Int, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            container.playerController.stop()
            _analysisResult.value = null
            _lastSavedRecordId.value = null
            _quranState.update {
                it.copy(
                    selectedSurahNumber = surahNumber,
                    isLoadingAyahs = true,
                    ayahError = null,
                    currentAyahIndex = 0,
                    tahfizHintWordsCount = 0,
                    ayahStatuses = emptyMap()
                )
            }
            val result = container.quranRepository.loadSurahAyahs(surahNumber, forceRefresh)
            result.onSuccess { ayahs ->
                val maxAyah = ayahs.size.coerceAtLeast(1)
                _quranState.update {
                    it.copy(
                        ayahs = ayahs,
                        isLoadingAyahs = false,
                        ayahError = null,
                        startAyah = 1,
                        endAyah = maxAyah,
                        currentAyahIndex = 0
                    )
                }
            }.onFailure {
                _quranState.update {
                    it.copy(
                        isLoadingAyahs = false,
                        ayahError = "Gagal memuat teks Al-Qur'an terverifikasi. Ketuk Muat Ulang saat terhubung ke internet."
                    )
                }
            }
        }
    }

    fun setJuzFilter(juz: Int?) {
        _quranState.update { it.copy(selectedJuzFilter = juz) }
    }

    fun setAyahRange(start: Int, end: Int) {
        _quranState.update { state ->
            val max = state.ayahs.size.coerceAtLeast(1)
            val s = start.coerceIn(1, max)
            val e = end.coerceIn(s, max)
            state.copy(startAyah = s, endAyah = e, currentAyahIndex = 0, tahfizHintWordsCount = 0)
        }
    }

    fun setCurrentAyahIndex(index: Int) {
        _quranState.update { state ->
            val maxIdx = (state.rangeAyahs.size - 1).coerceAtLeast(0)
            state.copy(currentAyahIndex = index.coerceIn(0, maxIdx), tahfizHintWordsCount = 0)
        }
    }

    fun nextAyah() {
        val state = _quranState.value
        val maxIdx = (state.rangeAyahs.size - 1).coerceAtLeast(0)
        if (state.currentAyahIndex < maxIdx) {
            _quranState.update { it.copy(currentAyahIndex = it.currentAyahIndex + 1, tahfizHintWordsCount = 0) }
        }
    }

    fun previousAyah() {
        val state = _quranState.value
        if (state.currentAyahIndex > 0) {
            _quranState.update { it.copy(currentAyahIndex = it.currentAyahIndex - 1, tahfizHintWordsCount = 0) }
        }
    }

    fun toggleTranslation() {
        _quranState.update { it.copy(showTranslation = !it.showTranslation) }
    }

    fun toggleTajweedColors() {
        _quranState.update { it.copy(showTajweedColors = !it.showTajweedColors) }
    }

    fun toggleRevealTahfizText() {
        _quranState.update { it.copy(revealTahfizText = !it.revealTahfizText) }
    }

    fun showTahfizHint() {
        _quranState.update { state ->
            state.copy(tahfizHintWordsCount = (state.tahfizHintWordsCount + 2).coerceAtMost(8))
        }
    }

    fun selectStudent(studentId: Int?) {
        _selectedStudentId.value = studentId
    }

    fun updateExamConfig(config: ActiveExamConfig) {
        _examConfig.value = config
    }

    fun startRecording() {
        container.playerController.stop()
        _analysisResult.value = null
        val res = container.recorderController.startRecording()
        res.onFailure { err ->
            emitMessage(err.localizedMessage ?: "Gagal membuka mikrofon.")
        }
    }

    fun stopRecording() {
        val stopped = container.recorderController.stopRecording()
        if (stopped.outputPath.isNotBlank()) {
            emitMessage("Rekaman tersimpan (${stopped.elapsedSeconds} detik). Siap dianalisis atau diverifikasi guru.")
        }
    }

    fun resetRecording() {
        container.playerController.stop()
        container.recorderController.resetRecording(deleteFile = true)
        _analysisResult.value = null
        _lastSavedRecordId.value = null
    }

    fun playAudio(source: String, key: String, onCompleted: (() -> Unit)? = null) {
        container.playerController.play(source, key, onCompleted)
    }

    fun stopAudio() {
        container.playerController.stop()
    }

    fun clearPlaybackError() {
        container.playerController.clearError()
    }

    fun analyzeCurrentRecording() {
        val rec = recordingState.value
        val qState = _quranState.value
        val mode = _activeRecitationMode.value
        val surahName = qState.selectedSurah?.latinName ?: "Surah ${qState.selectedSurahNumber}"
        val activeAyah = qState.activeAyah
        val startA = if (mode == RecitationMode.TAHSIN && activeAyah != null) activeAyah.ayahNumberInSurah else qState.startAyah
        val endA = if (mode == RecitationMode.TAHSIN && activeAyah != null) activeAyah.ayahNumberInSurah else qState.endAyah
        val juz = activeAyah?.juz ?: qState.selectedJuzFilter ?: 1

        if (rec.outputPath.isBlank()) {
            emitMessage("Rekam bacaan terlebih dahulu sebelum menganalisis.")
            return
        }

        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val result = container.aiRepository.analyzeRecitation(
                    mode = mode,
                    surahName = surahName,
                    startAyah = startA,
                    endAyah = endA,
                    recordingPath = rec.outputPath,
                    durationSeconds = rec.elapsedSeconds
                )
                _analysisResult.value = result

                // Mark ayah indicator as yellow (Perlu Verifikasi Guru) or AI status
                _quranState.update { state ->
                    val updated = state.ayahStatuses.toMutableMap()
                    for (num in startA..endA) {
                        updated[num] = result.status
                    }
                    state.copy(ayahStatuses = updated)
                }

                // Determine student identity
                val studentObj = students.value.firstOrNull { it.id == _selectedStudentId.value }
                val examCfg = _examConfig.value
                val finalName = when {
                    mode == RecitationMode.UJIAN && examCfg.studentName.isNotBlank() -> examCfg.studentName
                    studentObj != null -> studentObj.fullName
                    else -> "Siswa Mandiri"
                }
                val finalClass = when {
                    mode == RecitationMode.UJIAN && examCfg.className.isNotBlank() -> examCfg.className
                    studentObj != null -> studentObj.className
                    else -> "—"
                }

                val breakdown = ScoringCalculator.breakdown(
                    accuracy = result.scoreAccuracy,
                    tajwid = result.scoreTajwid,
                    makhraj = result.scoreMakhraj,
                    mad = result.scoreMad,
                    fluency = result.scoreFluency
                )

                val savedId = container.dataRepository.saveRecord(
                    RecitationRecordEntity(
                        studentId = studentObj?.id ?: examCfg.studentId,
                        studentName = finalName,
                        className = finalClass,
                        modeName = mode.name,
                        surahNumber = qState.selectedSurahNumber,
                        surahName = surahName,
                        juz = juz,
                        startAyah = startA,
                        endAyah = endA,
                        recordingPath = rec.outputPath,
                        durationSeconds = rec.elapsedSeconds,
                        statusName = result.status.name,
                        aiConnected = result.isAiConnected,
                        aiSummary = result.headline,
                        scoreAccuracy = breakdown.accuracy,
                        scoreTajwid = breakdown.tajwid,
                        scoreMakhraj = breakdown.makhraj,
                        scoreMad = breakdown.mad,
                        scoreFluency = breakdown.fluency,
                        totalScore = breakdown.totalScore,
                        categoryLabel = breakdown.category.label,
                        teacherVerified = false,
                        teacherNotes = ""
                    )
                )
                _lastSavedRecordId.value = savedId
                container.firestoreSync.upsertRecord(
                    RecitationRecordEntity(
                        id = savedId.toInt(),
                        studentId = studentObj?.id ?: examCfg.studentId,
                        studentName = finalName,
                        className = finalClass,
                        modeName = mode.name,
                        surahNumber = qState.selectedSurahNumber,
                        surahName = surahName,
                        juz = juz,
                        startAyah = startA,
                        endAyah = endA,
                        recordingPath = rec.outputPath,
                        durationSeconds = rec.elapsedSeconds,
                        statusName = result.status.name,
                        aiConnected = result.isAiConnected,
                        aiSummary = result.headline,
                        scoreAccuracy = breakdown.accuracy,
                        scoreTajwid = breakdown.tajwid,
                        scoreMakhraj = breakdown.makhraj,
                        scoreMad = breakdown.mad,
                        scoreFluency = breakdown.fluency,
                        totalScore = breakdown.totalScore,
                        categoryLabel = breakdown.category.label,
                        teacherVerified = false,
                        teacherNotes = ""
                    )
                )

                if (mode == RecitationMode.UJIAN) {
                    val examEntity = ExamEntity(
                        studentId = studentObj?.id ?: examCfg.studentId,
                        studentName = finalName,
                        className = finalClass,
                        juz = juz,
                        surahNumber = qState.selectedSurahNumber,
                        surahName = surahName,
                        startAyah = startA,
                        endAyah = endA,
                        examType = examCfg.examType.name,
                        targetScore = examCfg.targetScore,
                        finalScore = breakdown.totalScore,
                        status = "Menunggu Verifikasi",
                        teacherNotes = if (result.isAiConnected) "Dianalisis AI, menunggu pengesahan guru." else "Menunggu pengesahan guru."
                    )
                    val examId = container.dataRepository.saveExam(examEntity)
                    container.firestoreSync.upsertExam(examEntity.copy(id = examId.toInt()))
                }

                emitMessage(
                    if (result.isAiConnected) "Analisis Gemini AI selesai dan tersinkron ke Firestore."
                    else "Rekaman tersimpan ke riwayat dengan status Perlu Verifikasi Guru."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitMessage("Analisis AI gagal: ${e.localizedMessage ?: "Periksa koneksi internet & App Check."}")
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun saveTeacherGradeForRecord(
        recordId: Int,
        accuracy: Int?,
        tajwid: Int?,
        makhraj: Int?,
        mad: Int?,
        fluency: Int?,
        status: RecitationStatus,
        notes: String
    ) {
        viewModelScope.launch {
            val target = records.value.firstOrNull { it.id == recordId } ?: return@launch
            val breakdown = ScoringCalculator.breakdown(accuracy, tajwid, makhraj, mad, fluency)
            val updatedRecord = target.copy(
                scoreAccuracy = breakdown.accuracy,
                scoreTajwid = breakdown.tajwid,
                scoreMakhraj = breakdown.makhraj,
                scoreMad = breakdown.mad,
                scoreFluency = breakdown.fluency,
                totalScore = breakdown.totalScore,
                categoryLabel = breakdown.category.label,
                statusName = status.name,
                teacherVerified = true,
                teacherNotes = notes.trim()
            )
            container.dataRepository.updateRecord(updatedRecord)
            container.firestoreSync.upsertRecord(updatedRecord)
            // Also reflect ayah status indicators if same surah currently open
            if (target.surahNumber == _quranState.value.selectedSurahNumber) {
                _quranState.update { state ->
                    val updated = state.ayahStatuses.toMutableMap()
                    for (num in target.startAyah..target.endAyah) {
                        updated[num] = status
                    }
                    state.copy(ayahStatuses = updated)
                }
            }
            emitMessage("Penilaian guru disimpan (${ScoringCalculator.formatScore(breakdown.totalScore)} - ${breakdown.category.label}).")
        }
    }

    fun deleteRecord(record: RecitationRecordEntity) {
        viewModelScope.launch {
            container.playerController.stop()
            container.dataRepository.deleteRecord(record)
            container.firestoreSync.deleteRecord(record.id)
            emitMessage("Rekaman dan riwayat berhasil dihapus.")
        }
    }

    fun deleteAllRecordings() {
        viewModelScope.launch {
            container.playerController.stop()
            val count = container.dataRepository.deleteAllRecordings()
            emitMessage("$count file rekaman suara berhasil dihapus untuk privasi.")
        }
    }

    // Student CRUD
    fun addStudent(name: String, nis: String, className: String, targetJuz: Int, parentName: String, notes: String) {
        viewModelScope.launch {
            val entity = StudentEntity(
                fullName = name.trim(),
                nis = nis.trim(),
                className = className.trim(),
                targetJuz = targetJuz.coerceIn(1, 30),
                parentName = parentName.trim(),
                notes = notes.trim()
            )
            val id = container.dataRepository.saveStudent(entity)
            container.firestoreSync.upsertStudent(entity.copy(id = id.toInt()))
            emitMessage("Siswa $name ditambahkan.")
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch {
            container.dataRepository.updateStudent(student)
            container.firestoreSync.upsertStudent(student)
            emitMessage("Data siswa diperbarui.")
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            container.dataRepository.deleteStudent(student)
            container.firestoreSync.deleteStudent(student.id)
            emitMessage("Data siswa dihapus.")
        }
    }

    // Exam CRUD
    fun createExam(exam: ExamEntity) {
        viewModelScope.launch {
            val id = container.dataRepository.saveExam(exam)
            container.firestoreSync.upsertExam(exam.copy(id = id.toInt()))
            emitMessage("Jadwal/tugas ujian ditambahkan.")
        }
    }

    fun updateExam(exam: ExamEntity) {
        viewModelScope.launch {
            container.dataRepository.updateExam(exam)
            container.firestoreSync.upsertExam(exam)
            emitMessage("Status ujian diperbarui.")
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch {
            container.dataRepository.deleteExam(exam)
            container.firestoreSync.deleteExam(exam.id)
            emitMessage("Data ujian dihapus.")
        }
    }

    // Tuntas 5 Juz CRUD
    fun saveTuntasProgress(item: TuntasProgressEntity) {
        viewModelScope.launch {
            if (item.id == 0) {
                val id = container.dataRepository.saveTuntas(item)
                container.firestoreSync.upsertTuntas(item.copy(id = id.toInt()))
                emitMessage("Data Program Tuntas 5 Juz ditambahkan.")
            } else {
                val updated = item.copy(updatedAt = System.currentTimeMillis())
                container.dataRepository.updateTuntas(updated)
                container.firestoreSync.upsertTuntas(updated)
                emitMessage("Progres Tuntas 5 Juz diperbarui.")
            }
        }
    }

    fun deleteTuntasProgress(item: TuntasProgressEntity) {
        viewModelScope.launch {
            container.dataRepository.deleteTuntas(item)
            container.firestoreSync.deleteTuntas(item.id)
            emitMessage("Data Tuntas 5 Juz dihapus.")
        }
    }

    fun addSchedule(event: ScheduleEventEntity) {
        viewModelScope.launch {
            val id = container.dataRepository.saveSchedule(event)
            container.firestoreSync.upsertSchedule(event.copy(id = id.toInt()))
            emitMessage("Jadwal ${event.eventType} disimpan.")
        }
    }

    fun deleteSchedule(event: ScheduleEventEntity) {
        viewModelScope.launch {
            container.dataRepository.deleteSchedule(event)
            container.firestoreSync.deleteSchedule(event.id)
            emitMessage("Jadwal dihapus.")
        }
    }

    // Preferences
    fun updateSchoolIdentity(appName: String, schoolName: String, slogan: String) {
        viewModelScope.launch {
            container.preferencesManager.updateSchoolIdentity(appName, schoolName, slogan)
            container.firestoreSync.syncUserProfile(
                displayName = settings.value.activeRole.label,
                appName = appName,
                schoolName = schoolName,
                slogan = slogan
            )
            emitMessage("Identitas lembaga diperbarui & disinkronkan.")
        }
    }

    fun updateLogoUri(uriString: String) {
        viewModelScope.launch {
            container.preferencesManager.updateLogoUri(uriString)
            emitMessage("Logo sekolah diperbarui.")
        }
    }

    fun updateTheme(themePreference: ThemePreference) {
        viewModelScope.launch {
            container.preferencesManager.updateTheme(themePreference)
        }
    }

    fun updateRole(role: UserRole) {
        viewModelScope.launch {
            container.preferencesManager.updateRole(role)
            emitMessage("Peran aktif beralih ke ${role.label}.")
        }
    }

    fun acceptVoiceConsent() {
        viewModelScope.launch {
            container.preferencesManager.setVoiceConsentAccepted(true)
        }
    }

    // Exports
    fun exportPdf(context: Context) {
        viewModelScope.launch {
            val result = ReportExporter.exportRecapPdf(
                context = context,
                settings = settings.value,
                students = students.value,
                records = records.value,
                tuntasList = tuntasProgress.value
            )
            result.onSuccess { file ->
                ReportExporter.shareFile(context, file, "application/pdf", "Bagikan Laporan PDF")
            }.onFailure { err ->
                emitMessage("Gagal membuat PDF: ${err.localizedMessage}")
            }
        }
    }

    fun exportCsv(context: Context) {
        viewModelScope.launch {
            val result = ReportExporter.exportRecapCsv(
                context = context,
                records = records.value,
                tuntasList = tuntasProgress.value
            )
            result.onSuccess { file ->
                ReportExporter.shareFile(context, file, "text/csv", "Ekspor Excel (CSV)")
            }.onFailure { err ->
                emitMessage("Gagal mengekspor CSV: ${err.localizedMessage}")
            }
        }
    }

    fun shareParentReport(context: Context, item: TuntasProgressEntity) {
        val text = ReportExporter.exportParentProgressText(settings.value, item)
        ReportExporter.shareText(context, text, "Bagikan Laporan Orang Tua")
    }

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        container.playerController.release()
        container.recorderController.release()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(container) as T
        }
    }
}
