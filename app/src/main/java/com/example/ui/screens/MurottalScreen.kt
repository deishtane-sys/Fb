package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PlaybackState
import com.example.ui.components.LhTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.viewmodel.QuranUiState

@Composable
fun MurottalScreen(
    quranState: QuranUiState,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onSelectJuz: (Int?) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onRetryLoad: () -> Unit,
    onPlayAyah: (source: String, key: String, onCompleted: (() -> Unit)?) -> Unit,
    onStopAudio: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showPicker by remember { mutableStateOf(false) }

    val ayahs = quranState.ayahs
    fun playFromIndex(idx: Int) {
        if (idx !in ayahs.indices) return
        val ayah = ayahs[idx]
        onPlayAyah(
            ayah.audioUrl,
            "mur_${ayah.surahNumber}_${ayah.ayahNumberInSurah}"
        ) {
            if (idx + 1 < ayahs.size) {
                playFromIndex(idx + 1)
            }
        }
    }

    val activeIdx = ayahs.indexOfFirst {
        playbackState.activeKey == "mur_${it.surahNumber}_${it.ayahNumberInSurah}"
    }

    Scaffold(
        topBar = {
            LhTopBar(
                title = "Audio Murottal",
                subtitle = "Syaikh Mishary Rashid Alafasy (Terverifikasi)",
                onBack = onBack
            )
        },
        bottomBar = {
            if (ayahs.isNotEmpty()) {
                Surface(
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        if (playbackState.durationMs > 0) {
                            LinearProgressIndicator(
                                progress = {
                                    (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                color = EmeraldPrimary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quranState.selectedSurah?.latinName ?: "Surah ${quranState.selectedSurahNumber}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (activeIdx >= 0) "Memutar Ayat ${ayahs[activeIdx].ayahNumberInSurah}" else "Siap memutar murottal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { playFromIndex((activeIdx - 1).coerceAtLeast(0)) },
                                    enabled = activeIdx > 0
                                ) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Ayat sebelumnya")
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldPrimary,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            if (playbackState.isPlaying || playbackState.isPreparing) {
                                                onStopAudio()
                                            } else {
                                                playFromIndex(if (activeIdx >= 0) activeIdx else 0)
                                            }
                                        }
                                        .testTag("murottal_play_all_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (playbackState.isPreparing) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = "Putar atau jeda murottal",
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { playFromIndex((activeIdx + 1).coerceAtMost(ayahs.lastIndex)) },
                                    enabled = activeIdx in 0 until ayahs.lastIndex
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Ayat berikutnya")
                                }
                                if (playbackState.activeKey != null) {
                                    IconButton(onClick = onStopAudio) {
                                        Icon(Icons.Default.Stop, contentDescription = "Hentikan")
                                    }
                                }
                            }
                        }
                    }
                }
            }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = { showPicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("murottal_select_surah_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = quranState.selectedSurah?.let {
                                "${it.number}. ${it.latinName} (${it.translationId}) • ${it.numberOfAyahs} Ayat"
                            } ?: "Pilih Surah",
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ExpandMore, contentDescription = null)
                    }
                }

                when {
                    quranState.isLoadingAyahs -> item {
                        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                        }
                    }
                    quranState.ayahError != null -> item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(quranState.ayahError, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                            Button(onClick = onRetryLoad) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Muat Ulang")
                            }
                        }
                    }
                    else -> {
                        itemsIndexed(ayahs, key = { _, a -> a.ayahNumberInSurah }) { idx, ayah ->
                            val isActive = idx == activeIdx
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { playFromIndex(idx) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                border = BorderStroke(
                                    width = if (isActive) 1.5.dp else 1.dp,
                                    color = if (isActive) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isActive) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "Ayat ${ayah.ayahNumberInSurah}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isActive && playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Putar ayat ${ayah.ayahNumberInSurah}",
                                            tint = if (isActive) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = ayah.uthmaniText,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 24.sp,
                                            lineHeight = 44.sp,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (ayah.translationId.isNotBlank()) {
                                        Text(
                                            text = ayah.translationId,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPicker) {
        SurahJuzPickerDialog(
            surahs = quranState.surahs,
            selectedJuz = quranState.selectedJuzFilter,
            selectedSurahNumber = quranState.selectedSurahNumber,
            onSelectJuz = onSelectJuz,
            onSelectSurah = {
                showPicker = false
                onSelectSurah(it)
            },
            onDismiss = { showPicker = false }
        )
    }
}
