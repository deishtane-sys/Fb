package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.data.local.StudentEntity
import com.example.data.model.ExamType
import com.example.data.model.JuzRanges
import com.example.data.model.RecitationAnalysisResult
import com.example.data.model.RecitationMode
import com.example.data.model.RecitationStatus
import com.example.data.model.SurahSummary
import com.example.data.model.TajweedCatalog
import com.example.ui.components.AiDisconnectedBanner
import com.example.ui.components.InteractiveMicButton
import com.example.ui.components.LhTopBar
import com.example.ui.components.RecitationStatusBadge
import com.example.ui.components.ScoreDonutChart
import com.example.ui.components.ScoreRubricBarChart
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.components.TeacherGradingDialog
import com.example.ui.components.VoiceConsentDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StatusCorrectGreen
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusVerifyAmber
import com.example.ui.viewmodel.ActiveExamConfig
import com.example.ui.viewmodel.QuranUiState
import com.example.util.ScoringCalculator
import com.example.util.TajweedParser
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecitationScreen(
    mode: RecitationMode,
    quranState: QuranUiState,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    analysisResult: RecitationAnalysisResult?,
    isAnalyzing: Boolean,
    lastSavedRecordId: Long?,
    isAiConnected: Boolean,
    voiceConsentAccepted: Boolean,
    students: List<StudentEntity>,
    selectedStudentId: Int?,
    examConfig: ActiveExamConfig,
    onBack: () -> Unit,
    onSelectJuz: (Int?) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onSetAyahRange: (Int, Int) -> Unit,
    onRetryLoadAyahs: () -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleTajweedColors: () -> Unit,
    onToggleRevealTahfiz: () -> Unit,
    onShowTahfizHint: () -> Unit,
    onSelectStudent: (Int?) -> Unit,
    onUpdateExamConfig: (ActiveExamConfig) -> Unit,
    onAcceptConsent: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onResetRecording: () -> Unit,
    onPlayAudio: (source: String, key: String) -> Unit,
    onStopAudio: () -> Unit,
    onAnalyzeRecording: () -> Unit,
    onSaveTeacherGrade: (recordId: Int, acc: Int?, taj: Int?, mak: Int?, mad: Int?, flu: Int?, status: RecitationStatus, notes: String) -> Unit,
    onOpenAiInfo: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showConsentDialog by remember { mutableStateOf(false) }
    var showSurahPicker by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }
    var showTajweedLegend by remember { mutableStateOf(false) }
    var showGradingDialog by remember { mutableStateOf(false) }
    var showStudentPicker by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartRecording()
        }
    }

    fun requestStartRecording() {
        if (!voiceConsentAccepted) {
            showConsentDialog = true
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            onStartRecording()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val activeAyah = quranState.activeAyah
    val isHiddenMode = (mode == RecitationMode.TAHFIZ || mode == RecitationMode.UJIAN) && !quranState.revealTahfizText
    val selectedStudent = students.firstOrNull { it.id == selectedStudentId }

    Scaffold(
        topBar = {
            LhTopBar(
                title = mode.label,
                subtitle = quranState.selectedSurah?.let { "${it.latinName} • Ayat ${quranState.startAyah}–${quranState.endAyah}" }
                    ?: "Memuat Mushaf Terverifikasi",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { showTajweedLegend = true },
                        modifier = Modifier.testTag("tajweed_legend_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ColorLens,
                            contentDescription = "Panduan warna tajwid"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mode Subtitle & AI notice
                if (!isAiConnected) {
                    item {
                        AiDisconnectedBanner(onInfoClick = onOpenAiInfo)
                    }
                }

                // Exam Configuration panel for Mode Ujian
                if (mode == RecitationMode.UJIAN) {
                    item {
                        ExamSetupCard(
                            examConfig = examConfig,
                            onUpdate = onUpdateExamConfig,
                            students = students
                        )
                    }
                } else if (students.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showStudentPicker = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = selectedStudent?.let { "${it.fullName} (${it.className})" } ?: "Mode Siswa Mandiri (Ketuk pilih siswa)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Icon(Icons.Default.ExpandMore, contentDescription = "Pilih siswa")
                            }
                        }
                    }
                }

                // Juz 1..30 + Surah 1..114 + Ayah Range Selector
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showSurahPicker = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("select_surah_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = quranState.selectedSurah?.let { "${it.number}. ${it.latinName}" } ?: "Pilih Surah",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                                }

                                OutlinedButton(
                                    onClick = { showRangeDialog = true },
                                    enabled = quranState.ayahs.isNotEmpty(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("select_ayah_range_button")
                                ) {
                                    Text("Ayat ${quranState.startAyah}–${quranState.endAyah}")
                                }
                            }

                            // Display toggles
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = quranState.showTajweedColors,
                                        onClick = onToggleTajweedColors,
                                        label = { Text("Warna Tajwid") },
                                        leadingIcon = { Icon(Icons.Default.ColorLens, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = quranState.showTranslation,
                                        onClick = onToggleTranslation,
                                        label = { Text("Terjemahan") },
                                        leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    )
                                }
                                if (mode == RecitationMode.TAHFIZ || mode == RecitationMode.UJIAN) {
                                    item {
                                        FilterChip(
                                            selected = quranState.revealTahfizText,
                                            onClick = onToggleRevealTahfiz,
                                            label = { Text(if (quranState.revealTahfizText) "Sembunyikan Teks" else "Tampilkan Teks") },
                                            leadingIcon = {
                                                Icon(
                                                    if (quranState.revealTahfizText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quran Verified Text Display Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when {
                                quranState.isLoadingAyahs -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(color = EmeraldPrimary)
                                            Text("Memuat teks Al-Qur'an terverifikasi...", style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                                quranState.ayahError != null -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = quranState.ayahError,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(onClick = onRetryLoadAyahs) {
                                            Icon(Icons.Default.Refresh, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Muat Ulang")
                                        }
                                    }
                                }
                                activeAyah != null -> {
                                    val ayahStatus = quranState.ayahStatuses[activeAyah.ayahNumberInSurah] ?: RecitationStatus.UNREAD
                                    val parsed = remember(
                                        activeAyah.tajweedRawText,
                                        quranState.showTajweedColors,
                                        MaterialTheme.colorScheme.onSurface
                                    ) {
                                        TajweedParser.parse(
                                            rawTajweed = activeAyah.tajweedRawText,
                                            defaultColor = Color.Unspecified,
                                            enableColors = quranState.showTajweedColors
                                        )
                                    }

                                    // Ayah Header + Status Indicator
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "Juz ${activeAyah.juz} • Ayat ${activeAyah.ayahNumberInSurah}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                        RecitationStatusBadge(status = ayahStatus)
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    if (isHiddenMode) {
                                        // Hidden text for Mode Tahfiz / Mode Ujian
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.VisibilityOff,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(36.dp)
                                            )
                                            Text(
                                                text = "Teks Ayat Disembunyikan (${mode.label})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = "Bacakan hafalan Anda melalui mikrofon di bawah ini.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                            if (quranState.tahfizHintWordsCount > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                        Text(
                                                            text = ScoringCalculator.firstWordsHint(
                                                                activeAyah.uthmaniText,
                                                                quranState.tahfizHintWordsCount
                                                            ),
                                                            fontFamily = AmiriFontFamily,
                                                            fontSize = 26.sp,
                                                            lineHeight = 46.sp,
                                                            textAlign = TextAlign.Center,
                                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                            modifier = Modifier.padding(12.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = onShowTahfizHint,
                                                    modifier = Modifier.testTag("tahfiz_hint_button")
                                                ) {
                                                    Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Bantuan Potongan Ayat")
                                                }
                                            }
                                        }
                                    } else {
                                        // Full Verified Uthmani + Tajweed Colors
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = if (quranState.showTajweedColors && parsed.annotatedText.text.isNotBlank()) {
                                                    parsed.annotatedText
                                                } else {
                                                    androidx.compose.ui.text.AnnotatedString(activeAyah.uthmaniText)
                                                },
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 28.sp,
                                                lineHeight = 52.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        if (quranState.showTranslation && activeAyah.translationId.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = activeAyah.translationId,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(12.dp)
                                                )
                                            }
                                        }

                                        // Detected Tajweed Rule chips for this ayah
                                        if (quranState.showTajweedColors && parsed.detectedRules.isNotEmpty()) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                parsed.detectedRules.take(8).forEach { rule ->
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = rule.color.copy(alpha = 0.14f),
                                                        border = BorderStroke(1.dp, rule.color.copy(alpha = 0.4f))
                                                    ) {
                                                        Text(
                                                            text = rule.name,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = rule.color,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Ayah navigation & Murottal preview controls
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val isMurottalPlaying = playbackState.isPlaying &&
                                            playbackState.activeKey == "murottal_${activeAyah.surahNumber}_${activeAyah.ayahNumberInSurah}"

                                        TextButton(
                                            onClick = onPrevAyah,
                                            enabled = quranState.currentAyahIndex > 0,
                                            modifier = Modifier.testTag("prev_ayah_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                                            Text("Sebelum")
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                if (isMurottalPlaying) {
                                                    onStopAudio()
                                                } else {
                                                    onPlayAudio(
                                                        activeAyah.audioUrl,
                                                        "murottal_${activeAyah.surahNumber}_${activeAyah.ayahNumberInSurah}"
                                                    )
                                                }
                                            },
                                            modifier = Modifier.testTag("play_murottal_sample_button")
                                        ) {
                                            Icon(
                                                imageVector = if (isMurottalPlaying) Icons.Default.Stop else Icons.Default.Headphones,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (isMurottalPlaying) "Berhenti" else "Contoh Audio")
                                        }

                                        TextButton(
                                            onClick = onNextAyah,
                                            enabled = quranState.currentAyahIndex < quranState.rangeAyahs.lastIndex,
                                            modifier = Modifier.testTag("next_ayah_button")
                                        ) {
                                            Text("Lanjut")
                                            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Microphone Recording Studio Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (recordingState.isRecording) StatusErrorRed.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = when {
                                    recordingState.isRecording -> "Sedang Merekam Bacaan..."
                                    recordingState.outputPath.isNotBlank() -> "Rekaman Siap Dianalisis / Diverifikasi"
                                    else -> "Ketuk Mikrofon untuk Mulai Membaca"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (recordingState.isRecording) StatusErrorRed else MaterialTheme.colorScheme.onSurface
                            )

                            SoundWaveVisualizer(
                                amplitudes = recordingState.amplitudeLevels,
                                isActive = recordingState.isRecording
                            )

                            val mins = recordingState.elapsedSeconds / 60
                            val secs = recordingState.elapsedSeconds % 60
                            Text(
                                text = String.format(Locale.US, "%02d:%02d", mins, secs),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            InteractiveMicButton(
                                isRecording = recordingState.isRecording,
                                onClick = {
                                    if (recordingState.isRecording) onStopRecording() else requestStartRecording()
                                }
                            )

                            // Playback / Reset / Analyze Controls
                            if (!recordingState.isRecording && recordingState.outputPath.isNotBlank()) {
                                val isPlayingMine = playbackState.isPlaying && playbackState.activeKey == "my_recording"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (isPlayingMine) onStopAudio() else onPlayAudio(recordingState.outputPath, "my_recording")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("play_my_recording_button")
                                    ) {
                                        Icon(if (isPlayingMine) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isPlayingMine) "Stop" else "Putar")
                                    }
                                    OutlinedButton(
                                        onClick = onResetRecording,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("reset_recording_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Ulangi")
                                    }
                                }

                                Button(
                                    onClick = onAnalyzeRecording,
                                    enabled = !isAnalyzing,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("analyze_recitation_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    if (isAnalyzing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Memproses...")
                                    } else {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(if (mode == RecitationMode.UJIAN) "Kirim Ujian untuk Verifikasi" else "Analisis Bacaan")
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Result / Honest Verification & Scoring Card
                if (analysisResult != null) {
                    item {
                        val scoreBreakdown = ScoringCalculator.breakdown(
                            analysisResult.scoreAccuracy,
                            analysisResult.scoreTajwid,
                            analysisResult.scoreMakhraj,
                            analysisResult.scoreMad,
                            analysisResult.scoreFluency
                        )
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, StatusVerifyAmber.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Hasil Evaluasi",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    RecitationStatusBadge(status = analysisResult.status)
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = analysisResult.noticeBanner,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }

                                Text(
                                    text = analysisResult.headline,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = analysisResult.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    ScoreDonutChart(
                                        score = scoreBreakdown.totalScore,
                                        label = scoreBreakdown.category.label
                                    )
                                    ScoreRubricBarChart(
                                        breakdown = scoreBreakdown,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (!analysisResult.samplePreviewNote.isNullOrBlank()) {
                                    Text(
                                        text = analysisResult.samplePreviewNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (lastSavedRecordId != null) {
                                    Button(
                                        onClick = { showGradingDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("open_teacher_grade_dialog_button")
                                    ) {
                                        Text("Beri / Sahkan Nilai Guru (0–100)")
                                    }
                                }
                            }
                        }
                    }
                }

                // Color Indicator Legend
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Indikator Status Bacaan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IndicatorDotLabel(StatusCorrectGreen, "Benar")
                                IndicatorDotLabel(StatusErrorRed, "Kesalahan")
                                IndicatorDotLabel(StatusVerifyAmber, "Perlu Verifikasi Guru")
                                IndicatorDotLabel(Color(0xFFCBD5E1), "Belum Dibaca")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConsentDialog) {
        VoiceConsentDialog(
            onAccept = {
                showConsentDialog = false
                onAcceptConsent()
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) {
                    onStartRecording()
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onDismiss = { showConsentDialog = false }
        )
    }

    if (showSurahPicker) {
        SurahJuzPickerDialog(
            surahs = quranState.surahs,
            selectedJuz = quranState.selectedJuzFilter,
            selectedSurahNumber = quranState.selectedSurahNumber,
            onSelectJuz = onSelectJuz,
            onSelectSurah = {
                showSurahPicker = false
                onSelectSurah(it)
            },
            onDismiss = { showSurahPicker = false }
        )
    }

    if (showRangeDialog) {
        AyahRangeDialog(
            maxAyah = quranState.ayahs.size.coerceAtLeast(1),
            initialStart = quranState.startAyah,
            initialEnd = quranState.endAyah,
            onConfirm = { s, e ->
                showRangeDialog = false
                onSetAyahRange(s, e)
            },
            onDismiss = { showRangeDialog = false }
        )
    }

    if (showTajweedLegend) {
        TajweedLegendDialog(onDismiss = { showTajweedLegend = false })
    }

    if (showGradingDialog && lastSavedRecordId != null) {
        TeacherGradingDialog(
            title = "Penilaian & Verifikasi Guru",
            onSave = { acc, taj, mak, mad, flu, status, notes ->
                showGradingDialog = false
                onSaveTeacherGrade(lastSavedRecordId.toInt(), acc, taj, mak, mad, flu, status, notes)
            },
            onDismiss = { showGradingDialog = false }
        )
    }

    if (showStudentPicker) {
        AlertDialog(
            onDismissRequest = { showStudentPicker = false },
            title = { Text("Pilih Siswa", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        ListItemOption(
                            title = "Siswa Mandiri",
                            subtitle = "Tanpa tautan data siswa",
                            selected = selectedStudentId == null
                        ) {
                            onSelectStudent(null)
                            showStudentPicker = false
                        }
                    }
                    items(students) { s ->
                        ListItemOption(
                            title = s.fullName,
                            subtitle = "Kelas ${s.className} • Target ${s.targetJuz} Juz",
                            selected = selectedStudentId == s.id
                        ) {
                            onSelectStudent(s.id)
                            showStudentPicker = false
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStudentPicker = false }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun ListItemOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun IndicatorDotLabel(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamSetupCard(
    examConfig: ActiveExamConfig,
    onUpdate: (ActiveExamConfig) -> Unit,
    students: List<StudentEntity>
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Konfigurasi Mode Ujian", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = examConfig.studentName,
                    onValueChange = { onUpdate(examConfig.copy(studentName = it)) },
                    label = { Text("Nama Siswa") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = examConfig.className,
                    onValueChange = { onUpdate(examConfig.copy(className = it)) },
                    label = { Text("Kelas") },
                    singleLine = true,
                    modifier = Modifier.weight(0.9f)
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ExamType.entries.forEach { t ->
                    FilterChip(
                        selected = examConfig.examType == t,
                        onClick = { onUpdate(examConfig.copy(examType = t)) },
                        label = { Text(t.label) }
                    )
                }
            }
            OutlinedTextField(
                value = examConfig.targetScore.toString(),
                onValueChange = { raw ->
                    raw.toIntOrNull()?.let { onUpdate(examConfig.copy(targetScore = it.coerceIn(0, 100))) }
                },
                label = { Text("Target Nilai Kelulusan (0–100)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (students.isNotEmpty()) {
                Text("Atau pilih cepat dari daftar siswa:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(students.take(8)) { s ->
                        FilterChip(
                            selected = examConfig.studentId == s.id,
                            onClick = {
                                onUpdate(examConfig.copy(studentId = s.id, studentName = s.fullName, className = s.className))
                            },
                            label = { Text(s.fullName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SurahJuzPickerDialog(
    surahs: List<SurahSummary>,
    selectedJuz: Int?,
    selectedSurahNumber: Int,
    onSelectJuz: (Int?) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredByJuz = remember(surahs, selectedJuz) {
        JuzRanges.filterSurahsByJuz(surahs, selectedJuz)
    }
    val finalList = remember(filteredByJuz, searchQuery) {
        if (searchQuery.isBlank()) filteredByJuz
        else filteredByJuz.filter {
            it.latinName.contains(searchQuery, ignoreCase = true) ||
                it.translationId.contains(searchQuery, ignoreCase = true) ||
                it.number.toString() == searchQuery.trim()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Juz & Surah (1–114)", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.height(420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Cari nama / nomor surah...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedJuz == null,
                            onClick = { onSelectJuz(null) },
                            label = { Text("Semua") }
                        )
                    }
                    items((1..30).toList().reversed()) { j ->
                        FilterChip(
                            selected = selectedJuz == j,
                            onClick = { onSelectJuz(j) },
                            label = { Text("Juz $j") }
                        )
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(finalList, key = { it.number }) { s ->
                        val selected = s.number == selectedSurahNumber
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSurah(s.number) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${s.number}. ${s.latinName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("${s.translationId} • ${s.numberOfAyahs} ayat • ${s.revelationType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(s.arabicName, fontFamily = AmiriFontFamily, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
private fun AyahRangeDialog(
    maxAyah: Int,
    initialStart: Int,
    initialEnd: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var startText by remember { mutableStateOf(initialStart.toString()) }
    var endText by remember { mutableStateOf(initialEnd.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rentang Ayat (1–$maxAyah)", fontWeight = FontWeight.Bold) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = startText,
                    onValueChange = { startText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ayat Awal") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = endText,
                    onValueChange = { endText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ayat Akhir") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val s = (startText.toIntOrNull() ?: 1).coerceIn(1, maxAyah)
                val e = (endText.toIntOrNull() ?: maxAyah).coerceIn(s, maxAyah)
                onConfirm(s, e)
            }) { Text("Terapkan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun TajweedLegendDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Panduan Warna Hukum Tajwid", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TajweedCatalog.allRules) { rule ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(rule.color)
                        )
                        Column {
                            Text(rule.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = rule.color)
                            Text(rule.shortDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}
