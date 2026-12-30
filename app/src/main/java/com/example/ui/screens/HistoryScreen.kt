package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.PlaybackState
import com.example.data.local.RecitationRecordEntity
import com.example.data.model.RecitationMode
import com.example.data.model.RecitationStatus
import com.example.ui.components.LhTopBar
import com.example.ui.components.RecitationStatusBadge
import com.example.ui.components.TeacherGradingDialog
import com.example.ui.theme.EmeraldPrimary
import com.example.util.ScoringCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    records: List<RecitationRecordEntity>,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onPlayAudio: (source: String, key: String) -> Unit,
    onStopAudio: () -> Unit,
    onGradeRecord: (recordId: Int, acc: Int?, taj: Int?, mak: Int?, mad: Int?, flu: Int?, status: RecitationStatus, notes: String) -> Unit,
    onDeleteRecord: (RecitationRecordEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    var modeFilter by remember { mutableStateOf<RecitationMode?>(null) }
    var recordToGrade by remember { mutableStateOf<RecitationRecordEntity?>(null) }
    var recordToDelete by remember { mutableStateOf<RecitationRecordEntity?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }

    val filtered = remember(records, modeFilter) {
        if (modeFilter == null) records else records.filter { it.modeName == modeFilter?.name }
    }

    Scaffold(
        topBar = {
            LhTopBar(
                title = "Riwayat Bacaan",
                subtitle = "${records.size} rekaman tersimpan di perangkat",
                onBack = onBack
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = modeFilter == null,
                                onClick = { modeFilter = null },
                                label = { Text("Semua (${records.size})") }
                            )
                        }
                        items(RecitationMode.entries) { m ->
                            FilterChip(
                                selected = modeFilter == m,
                                onClick = { modeFilter = m },
                                label = { Text(m.label) }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_empty_recitation_1798587525835)
                        } else null

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = R.drawable.img_empty_recitation_1798587525835,
                                    contentDescription = "Ilustrasi Al-Qur'an dan gelombang suara",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Text(
                                    text = "Belum Ada Riwayat Bacaan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Rekam bacaan Anda melalui menu Deteksi Bacaan AI, Tahsin, Tahfiz, atau Ujian untuk mulai menyimpan progres.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        val status = RecitationStatus.entries.firstOrNull { it.name == item.statusName }
                            ?: RecitationStatus.NEEDS_VERIFICATION
                        val isPlaying = playbackState.isPlaying && playbackState.activeKey == "hist_${item.id}"

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.surahName} • Ayat ${item.startAyah}–${item.endAyah}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${item.studentName} (${item.className}) • ${item.modeName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    RecitationStatusBadge(status = status)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dateFormat.format(Date(item.createdAt)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "Nilai: ${ScoringCalculator.formatScore(item.totalScore)} (${item.categoryLabel})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                if (item.teacherNotes.isNotBlank()) {
                                    Text(
                                        text = "Catatan Guru: ${item.teacherNotes}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EmeraldPrimary
                                    )
                                } else if (item.aiSummary.isNotBlank()) {
                                    Text(
                                        text = item.aiSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (item.recordingPath.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                if (isPlaying) onStopAudio() else onPlayAudio(item.recordingPath, "hist_${item.id}")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isPlaying) "Stop" else "Putar (${item.durationSeconds}d)")
                                        }
                                    } else {
                                        Text(
                                            text = "Audio telah dihapus",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { recordToGrade = item },
                                        modifier = Modifier.testTag("grade_record_${item.id}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Nilai")
                                    }
                                    IconButton(
                                        onClick = { recordToDelete = item },
                                        modifier = Modifier.testTag("delete_record_${item.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus rekaman",
                                            tint = MaterialTheme.colorScheme.error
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

    recordToGrade?.let { rec ->
        val status = RecitationStatus.entries.firstOrNull { it.name == rec.statusName }
            ?: RecitationStatus.NEEDS_VERIFICATION
        TeacherGradingDialog(
            title = "Nilai: ${rec.studentName}",
            initialAccuracy = rec.scoreAccuracy,
            initialTajwid = rec.scoreTajwid,
            initialMakhraj = rec.scoreMakhraj,
            initialMad = rec.scoreMad,
            initialFluency = rec.scoreFluency,
            initialStatus = status,
            initialNotes = rec.teacherNotes,
            onSave = { acc, taj, mak, mad, flu, st, notes ->
                onGradeRecord(rec.id, acc, taj, mak, mad, flu, st, notes)
                recordToGrade = null
            },
            onDismiss = { recordToGrade = null }
        )
    }

    recordToDelete?.let { rec ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("Hapus Rekaman & Riwayat?") },
            text = {
                Text("File rekaman audio milik ${rec.studentName} (${rec.surahName}) akan dihapus permanen dari perangkat.")
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteRecord(rec)
                    recordToDelete = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) { Text("Batal") }
            }
        )
    }
}
