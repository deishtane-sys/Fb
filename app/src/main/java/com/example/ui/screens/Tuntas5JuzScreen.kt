package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ScheduleEventEntity
import com.example.data.local.TuntasProgressEntity
import com.example.ui.components.LhTopBar
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep

@Composable
fun Tuntas5JuzScreen(
    progressList: List<TuntasProgressEntity>,
    schedules: List<ScheduleEventEntity>,
    onBack: () -> Unit,
    onSaveProgress: (TuntasProgressEntity) -> Unit,
    onDeleteProgress: (TuntasProgressEntity) -> Unit,
    onAddSchedule: (ScheduleEventEntity) -> Unit,
    onDeleteSchedule: (ScheduleEventEntity) -> Unit,
    onShareParentReport: (TuntasProgressEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddProgress by remember { mutableStateOf(false) }
    var showAddSchedule by remember { mutableStateOf(false) }

    val avgPct = remember(progressList) {
        if (progressList.isEmpty()) 0
        else progressList.map { item ->
            if (item.targetJuzSemester > 0) (item.achievedJuz / item.targetJuzSemester * 100).coerceIn(0.0, 100.0) else 0.0
        }.average().toInt()
    }
    val graduatedCount = remember(progressList) {
        progressList.count { it.graduationStatus.contains("Tuntas") || it.graduationStatus.contains("Lulus") }
    }

    Scaffold(
        topBar = {
            LhTopBar(
                title = "Program Tuntas 5 Juz",
                subtitle = "SMP Islam Terpadu Lukmanul Hakim",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) showAddProgress = true else showAddSchedule = true
                },
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("tuntas_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah data")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Monitoring Hafalan", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Munaqasyah & Tasmi'", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium) }
                )
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Program Overview Hero Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = NavyDeep),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldBright)
                                    Text("Ringkasan Target 5 Juz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("${progressList.size}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = GoldBright)
                                        Text("Peserta", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                    }
                                    Column {
                                        Text("$avgPct%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                        Text("Rata-rata Capaian", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                    }
                                    Column {
                                        Text("$graduatedCount", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("Tuntas / Lulus", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { avgPct / 100f },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                    color = GoldBright,
                                    trackColor = Color.White.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }

                    if (selectedTab == 0) {
                        if (progressList.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = "Belum ada monitoring siswa Program Tuntas 5 Juz. Ketuk tombol + untuk mencatat target semester, setoran, dan murajaah.",
                                        modifier = Modifier.padding(20.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(progressList, key = { it.id }) { item ->
                                val pct = if (item.targetJuzSemester > 0) {
                                    ((item.achievedJuz / item.targetJuzSemester) * 100).coerceIn(0.0, 100.0).toInt()
                                } else 0
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${item.studentName} (${item.className})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                                Text(item.semester, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = item.graduationStatus,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        LinearProgressIndicator(
                                            progress = { pct / 100f },
                                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                            color = EmeraldPrimary
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Capaian: ${item.achievedJuz} / ${item.targetJuzSemester} Juz ($pct%)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                            Text("Setoran: ${item.setoranCount} • Murajaah: ${item.murajaahCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        if (item.lastSurahNote.isNotBlank()) {
                                            Text("Catatan: ${item.lastSurahNote}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    onSaveProgress(item.copy(setoranCount = item.setoranCount + 1, lastActivityType = "Setoran"))
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("+1 Setoran") }
                                            OutlinedButton(
                                                onClick = {
                                                    onSaveProgress(item.copy(murajaahCount = item.murajaahCount + 1, lastActivityType = "Murajaah"))
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("+1 Murajaah") }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = { onShareParentReport(item) },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                            ) {
                                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Laporan Orang Tua")
                                            }
                                            IconButton(onClick = { onDeleteProgress(item) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus progres", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (schedules.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = "Belum ada jadwal Munaqasyah atau Tasmi'. Ketuk tombol + untuk menjadwalkan.",
                                        modifier = Modifier.padding(20.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(schedules, key = { it.id }) { ev ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Event, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(28.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("${ev.eventType} — ${ev.title}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                            Text("${ev.studentOrClass} • ${ev.dateLabel} ${ev.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (ev.examinerName.isNotBlank()) {
                                                Text("Penguji: ${ev.examinerName}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                            }
                                        }
                                        IconButton(onClick = { onDeleteSchedule(ev) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus jadwal", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddProgress) {
        TuntasProgressFormDialog(
            onSave = {
                onSaveProgress(it)
                showAddProgress = false
            },
            onDismiss = { showAddProgress = false }
        )
    }

    if (showAddSchedule) {
        ScheduleFormDialog(
            onSave = {
                onAddSchedule(it)
                showAddSchedule = false
            },
            onDismiss = { showAddSchedule = false }
        )
    }
}

@Composable
private fun TuntasProgressFormDialog(
    onSave: (TuntasProgressEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("Semester Ganjil 2026/2027") }
    var target by remember { mutableStateOf("1.5") }
    var achieved by remember { mutableStateOf("0.0") }
    var status by remember { mutableStateOf("Dalam Proses") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Monitoring Tuntas 5 Juz", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = studentName, onValueChange = { studentName = it }, label = { Text("Nama Siswa *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Kelas *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = semester, onValueChange = { semester = it }, label = { Text("Semester") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Juz") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = achieved, onValueChange = { achieved = it }, label = { Text("Tercapai") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Dalam Proses", "Siap Munaqasyah", "Tuntas / Lulus").forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Surah Terakhir") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = studentName.isNotBlank() && className.isNotBlank(),
                onClick = {
                    onSave(
                        TuntasProgressEntity(
                            studentName = studentName.trim(),
                            className = className.trim(),
                            semester = semester.trim(),
                            targetJuzSemester = (target.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1),
                            achievedJuz = (achieved.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            graduationStatus = status,
                            lastSurahNote = note.trim()
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun ScheduleFormDialog(
    onSave: (ScheduleEventEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("Munaqasyah") }
    var studentOrClass by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf("") }
    var timeLabel by remember { mutableStateOf("08:00 WIB") }
    var examiner by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Jadwal Munaqasyah / Tasmi'", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Munaqasyah", "Tasmi'").forEach { t ->
                        FilterChip(
                            selected = eventType == t,
                            onClick = { eventType = t },
                            label = { Text(t) }
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul / Juz Ujian *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = studentOrClass, onValueChange = { studentOrClass = it }, label = { Text("Nama Siswa / Kelas *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = { Text("Tanggal") }, placeholder = { Text("15 Jan 2027") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = timeLabel, onValueChange = { timeLabel = it }, label = { Text("Jam") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = examiner, onValueChange = { examiner = it }, label = { Text("Nama Penguji / Guru") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && studentOrClass.isNotBlank(),
                onClick = {
                    onSave(
                        ScheduleEventEntity(
                            title = title.trim(),
                            eventType = eventType,
                            studentOrClass = studentOrClass.trim(),
                            dateLabel = dateLabel.trim().ifBlank { "Menyusul" },
                            timeLabel = timeLabel.trim(),
                            examinerName = examiner.trim()
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
