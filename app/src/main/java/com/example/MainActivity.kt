package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppRoute
import com.example.data.model.ThemePreference
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutFirebase
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MurottalScreen
import com.example.ui.screens.RecitationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.Tuntas5JuzScreen
import com.example.ui.theme.LhQuranAiTheme
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE setContent or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        val appContainer = (application as QuranAiApplication).container
        setContent {
            LhQuranAiTheme {
                AuthGatedContent(appContainer = appContainer)
            }
        }
    }
}

@Composable
private fun AuthGatedContent(appContainer: AppContainer) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = currentUser!!.uid
        val email = currentUser!!.email.orEmpty()
        key(uid) {
            val viewModel: MainViewModel = viewModel(
                key = uid,
                factory = MainViewModel.Factory(appContainer)
            )
            LhQuranAiApp(
                viewModel = viewModel,
                userEmail = email,
                onSignOut = {
                    signOutFirebase(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
fun LhQuranAiApp(
    viewModel: MainViewModel,
    userEmail: String,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val activeMode by viewModel.activeRecitationMode.collectAsStateWithLifecycle()
    val quranState by viewModel.quranState.collectAsStateWithLifecycle()
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val analysisResult by viewModel.analysisResult.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val lastSavedRecordId by viewModel.lastSavedRecordId.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val selectedStudentId by viewModel.selectedStudentId.collectAsStateWithLifecycle()
    val examConfig by viewModel.examConfig.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val tuntasProgress by viewModel.tuntasProgress.collectAsStateWithLifecycle()
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    val teacherInitialTab by viewModel.teacherInitialTab.collectAsStateWithLifecycle()

    val darkTheme = when (settings.themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var showAiInfoDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(playbackState.errorMessage) {
        playbackState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearPlaybackError()
        }
    }

    val avgScore = remember(records) {
        val scores = records.mapNotNull { it.totalScore }
        if (scores.isEmpty()) null else scores.average()
    }

    LhQuranAiTheme(darkTheme = darkTheme) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentRoute) {
                    AppRoute.HOME -> HomeScreen(
                        settings = settings,
                        isDarkTheme = darkTheme,
                        isAiConnected = viewModel.isAiConnected,
                        totalStudents = students.size,
                        totalRecords = records.size,
                        averageScore = avgScore,
                        onNavigate = viewModel::navigateTo,
                        onToggleTheme = viewModel::updateTheme,
                        onOpenAiInfo = { showAiInfoDialog = true }
                    )

                    AppRoute.DETEKSI_AI,
                    AppRoute.TAHSIN,
                    AppRoute.TAHFIZ,
                    AppRoute.UJIAN -> RecitationScreen(
                        mode = activeMode,
                        quranState = quranState,
                        recordingState = recordingState,
                        playbackState = playbackState,
                        analysisResult = analysisResult,
                        isAnalyzing = isAnalyzing,
                        lastSavedRecordId = lastSavedRecordId,
                        isAiConnected = viewModel.isAiConnected,
                        voiceConsentAccepted = settings.voiceConsentAccepted,
                        students = students,
                        selectedStudentId = selectedStudentId,
                        examConfig = examConfig,
                        onBack = viewModel::goBackHome,
                        onSelectJuz = viewModel::setJuzFilter,
                        onSelectSurah = viewModel::loadSurah,
                        onSetAyahRange = viewModel::setAyahRange,
                        onRetryLoadAyahs = { viewModel.loadSurah(quranState.selectedSurahNumber, forceRefresh = true) },
                        onPrevAyah = viewModel::previousAyah,
                        onNextAyah = viewModel::nextAyah,
                        onToggleTranslation = viewModel::toggleTranslation,
                        onToggleTajweedColors = viewModel::toggleTajweedColors,
                        onToggleRevealTahfiz = viewModel::toggleRevealTahfizText,
                        onShowTahfizHint = viewModel::showTahfizHint,
                        onSelectStudent = viewModel::selectStudent,
                        onUpdateExamConfig = viewModel::updateExamConfig,
                        onAcceptConsent = viewModel::acceptVoiceConsent,
                        onStartRecording = viewModel::startRecording,
                        onStopRecording = viewModel::stopRecording,
                        onResetRecording = viewModel::resetRecording,
                        onPlayAudio = { src, key -> viewModel.playAudio(src, key) },
                        onStopAudio = viewModel::stopAudio,
                        onAnalyzeRecording = viewModel::analyzeCurrentRecording,
                        onSaveTeacherGrade = viewModel::saveTeacherGradeForRecord,
                        onOpenAiInfo = { showAiInfoDialog = true }
                    )

                    AppRoute.MUROTTAL -> MurottalScreen(
                        quranState = quranState,
                        playbackState = playbackState,
                        onBack = viewModel::goBackHome,
                        onSelectJuz = viewModel::setJuzFilter,
                        onSelectSurah = viewModel::loadSurah,
                        onRetryLoad = { viewModel.loadSurah(quranState.selectedSurahNumber, forceRefresh = true) },
                        onPlayAyah = { src, key, onDone -> viewModel.playAudio(src, key, onDone) },
                        onStopAudio = viewModel::stopAudio
                    )

                    AppRoute.RIWAYAT -> HistoryScreen(
                        records = records,
                        playbackState = playbackState,
                        onBack = viewModel::goBackHome,
                        onPlayAudio = { src, key -> viewModel.playAudio(src, key) },
                        onStopAudio = viewModel::stopAudio,
                        onGradeRecord = viewModel::saveTeacherGradeForRecord,
                        onDeleteRecord = viewModel::deleteRecord
                    )

                    AppRoute.DASHBOARD_GURU,
                    AppRoute.DATA_SISWA,
                    AppRoute.REKAP_NILAI -> TeacherDashboardScreen(
                        initialTab = teacherInitialTab,
                        students = students,
                        records = records,
                        exams = exams,
                        onBack = viewModel::goBackHome,
                        onAddStudent = viewModel::addStudent,
                        onUpdateStudent = viewModel::updateStudent,
                        onDeleteStudent = viewModel::deleteStudent,
                        onGradeRecord = viewModel::saveTeacherGradeForRecord,
                        onUpdateExam = viewModel::updateExam,
                        onDeleteExam = viewModel::deleteExam,
                        onExportPdf = { viewModel.exportPdf(context) },
                        onExportCsv = { viewModel.exportCsv(context) }
                    )

                    AppRoute.TUNTAS_5_JUZ -> Tuntas5JuzScreen(
                        progressList = tuntasProgress,
                        schedules = schedules,
                        onBack = viewModel::goBackHome,
                        onSaveProgress = viewModel::saveTuntasProgress,
                        onDeleteProgress = viewModel::deleteTuntasProgress,
                        onAddSchedule = viewModel::addSchedule,
                        onDeleteSchedule = viewModel::deleteSchedule,
                        onShareParentReport = { item -> viewModel.shareParentReport(context, item) }
                    )

                    AppRoute.PENGATURAN -> SettingsScreen(
                        settings = settings,
                        userEmail = userEmail,
                        isAiConnected = viewModel.isAiConnected,
                        aiInstructions = viewModel.aiSetupInstructions,
                        onBack = viewModel::goBackHome,
                        onSaveIdentity = viewModel::updateSchoolIdentity,
                        onUpdateLogoUri = viewModel::updateLogoUri,
                        onUpdateTheme = viewModel::updateTheme,
                        onUpdateRole = viewModel::updateRole,
                        onDeleteAllRecordings = viewModel::deleteAllRecordings,
                        onSignOut = onSignOut
                    )
                }
            }
        }

        if (showAiInfoDialog) {
            AlertDialog(
                onDismissRequest = { showAiInfoDialog = false },
                title = { Text("Status Koneksi AI & Firebase", fontWeight = FontWeight.Bold) },
                text = { Text(viewModel.aiSetupInstructions) },
                confirmButton = {
                    TextButton(onClick = { showAiInfoDialog = false }) {
                        Text("Mengerti")
                    }
                }
            )
        }
    }
}
