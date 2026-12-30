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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamEntity
import com.example.data.local.RecitationRecordEntity
import com.example.data.local.StudentEntity
import com.example.data.model.RecitationStatus
import com.example.ui.components.LhTopBar
import com.example.ui.components.RecitationStatusBadge
import com.example.ui.components.ScoreDonutChart
import com.example.ui.components.ScoreRubricBarChart
import com.example.ui.components.TeacherGradingDialog
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldPrimary
import com.example.util.ScoringCalculator

@Composable
fun TeacherDashboardScreen(
    initialTab: Int,
    students: List<StudentEntity>,
    records: List<RecitationRecordEntity>,
    exams: List<ExamEntity>,
    onBack: () -> Unit,
    onAddStudent: (name: String, nis: String, className: String, targetJuz: Int, parentName: String, notes: String) -> Unit,
    onUpdateStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onGradeRecord: (recordId: Int, acc: Int?, taj: Int?, mak: Int?, mad: Int?, flu: Int?, status: RecitationStatus, notes: String) -> Unit,
    onUpdateExam: (ExamEntity) -> Unit,
    onDeleteExam: (ExamEntity) -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showAddStudent by remember { mutableStateOf(false) }
    var recordToGrade by remember { mutableStateOf<RecitationRecordEntity?>(null) }

    val tabTitles = listOf("Ringkasan", "Data Siswa", "Rekap Nilai", "Ujian")

    // Compute real averages only from graded records (never fake numbers!)
    val gradedRecords = remember(records) { records.filter { it.totalScore != null } }
    val avgBreakdown = remember(gradedRecords) {
        ScoringCalculator.breakdown(
            accuracy = gradedRecords.mapNotNull { it.scoreAccuracy }.takeIf { it.isNotEmpty() }?.average()?.toInt(),
            tajwid = gradedRecords.mapNotNull { it.scoreTajwid }.takeIf { it.isNotEmpty() }?.average()?.toInt(),
            makhraj = gradedRecords.mapNotNull { it.scoreMakhraj }.takeIf { it.isNotEmpty() }?.average()?.toInt(),
            mad = gradedRecords.mapNotNull { it.scoreMad }.takeIf { it.isNotEmpty() }?.average()?.toInt(),
            fluency = gradedRecords.mapNotNull { it.scoreFluency }.takeIf { it.isNotEmpty() }?.average()?.toInt()
        )
    }

    Scaffold(
        topBar = {
            LhTopBar(
                title = "Dashboard Guru",
                subtitle = "${students.size} siswa • ${records.size} setoran",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddStudent = true },
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_student_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah siswa")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabTitles.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            // Summary & Charts
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text("Grafik Rata-rata Penilaian", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            ScoreDonutChart(
                                                score = avgBreakdown.totalScore,
                                                label = avgBreakdown.category.label
                                            )
                                            ScoreRubricBarChart(
                                                breakdown = avgBreakdown,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (gradedRecords.isEmpty()) {
                                            Text(
                                                text = "Belum ada nilai terverifikasi guru. Sahkan nilai pada tab Rekap Nilai atau Riwayat untuk menampilkan grafik.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onExportPdf,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("export_pdf_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Cetak PDF")
                                    }
                                    OutlinedButton(
                                        onClick = onExportCsv,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("export_excel_button")
                                    ) {
                                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Ekspor Excel")
                                    }
                                }
                            }

                            item {
                                Text("Perkembangan Hafalan Siswa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            if (students.isEmpty()) {
                                item {
                                    EmptySectionCard("Belum ada data siswa. Buka tab 'Data Siswa' dan ketuk tombol + untuk menambah siswa.")
                                }
                            } else {
                                items(students, key = { "sum_${it.id}" }) { s ->
                                    val progress = if (s.targetJuz > 0) (s.completedJuz / s.targetJuz).toFloat().coerceIn(0f, 1f) else 0f
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("${s.fullName} (${s.className})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                                Text("${s.completedJuz} / ${s.targetJuz} Juz", color = EmeraldPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                                            }
                                            LinearProgressIndicator(
                                                progress = { progress },
                                                modifier = Modifier.fillMaxWidth(),
                                                color = EmeraldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Data Siswa CRUD
                            if (students.isEmpty()) {
                                item {
                                    EmptySectionCard("Belum ada data siswa. Ketuk tombol + di kanan bawah untuk menambahkan siswa baru.")
                                }
                            } else {
                                items(students, key = { it.id }) { s ->
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(s.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text("Kelas ${s.className} • NIS: ${s.nis.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Target: ${s.targetJuz} Juz • Tercapai: ${s.completedJuz} Juz", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                                            }
                                            IconButton(onClick = { editingStudent = s }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit siswa")
                                            }
                                            IconButton(onClick = { onDeleteStudent(s) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus siswa", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Rekap Nilai & Pengesahan Guru
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(onClick = onExportPdf, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PDF")
                                    }
                                    OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Excel (CSV)")
                                    }
                                }
                            }
                            if (records.isEmpty()) {
                                item { EmptySectionCard("Belum ada rekaman atau nilai masuk.") }
                            } else {
                                items(records, key = { "recap_${it.id}" }) { r ->
                                    val st = RecitationStatus.entries.firstOrNull { it.name == r.statusName } ?: RecitationStatus.NEEDS_VERIFICATION
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("${r.studentName} • ${r.surahName} (${r.startAyah}-${r.endAyah})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                                Text("Nilai: ${ScoringCalculator.formatScore(r.totalScore)} (${r.categoryLabel})", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                                                RecitationStatusBadge(status = st)
                                            }
                                            Button(onClick = { recordToGrade = r }) {
                                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Koreksi")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            // Ujian list
                            if (exams.isEmpty()) {
                                item { EmptySectionCard("Belum ada ujian terkirim. Gunakan menu 'Mode Ujian' di Beranda untuk memulai ujian baru.") }
                            } else {
                                items(exams, key = { it.id }) { ex ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${ex.studentName} (${ex.className})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                                    Text("${ex.examType} • ${ex.surahName} (${ex.startAyah}-${ex.endAyah}) • Target ${ex.targetScore}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                IconButton(onClick = { onDeleteExam(ex) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Hapus ujian", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("Menunggu Verifikasi", "Lulus", "Mengulang").forEach { st ->
                                                    FilterChip(
                                                        selected = ex.status == st,
                                                        onClick = { onUpdateExam(ex.copy(status = st)) },
                                                        label = { Text(st, style = MaterialTheme.typography.labelSmall) }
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
            }
        }
    }

    if (showAddStudent) {
        StudentFormDialog(
            title = "Tambah Siswa Baru",
            initial = null,
            onSave = { name, nis, cls, target, _, parent, notes ->
                onAddStudent(name, nis, cls, target, parent, notes)
                showAddStudent = false
            },
            onDismiss = { showAddStudent = false }
        )
    }

    editingStudent?.let { st ->
        StudentFormDialog(
            title = "Edit Data Siswa",
            initial = st,
            onSave = { name, nis, cls, target, completed, parent, notes ->
                onUpdateStudent(
                    st.copy(
                        fullName = name,
                        nis = nis,
                        className = cls,
                        targetJuz = target,
                        completedJuz = completed,
                        parentName = parent,
                        notes = notes
                    )
                )
                editingStudent = null
            },
            onDismiss = { editingStudent = null }
        )
    }

    recordToGrade?.let { rec ->
        val st = RecitationStatus.entries.firstOrNull { it.name == rec.statusName } ?: RecitationStatus.NEEDS_VERIFICATION
        TeacherGradingDialog(
            title = "Koreksi Nilai: ${rec.studentName}",
            initialAccuracy = rec.scoreAccuracy,
            initialTajwid = rec.scoreTajwid,
            initialMakhraj = rec.scoreMakhraj,
            initialMad = rec.scoreMad,
            initialFluency = rec.scoreFluency,
            initialStatus = st,
            initialNotes = rec.teacherNotes,
            onSave = { acc, taj, mak, mad, flu, newSt, notes ->
                onGradeRecord(rec.id, acc, taj, mak, mad, flu, newSt, notes)
                recordToGrade = null
            },
            onDismiss = { recordToGrade = null }
        )
    }
}

@Composable
private fun EmptySectionCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun StudentFormDialog(
    title: String,
    initial: StudentEntity?,
    onSave: (name: String, nis: String, cls: String, targetJuz: Int, completedJuz: Double, parentName: String, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName.orEmpty()) }
    var nis by remember { mutableStateOf(initial?.nis.orEmpty()) }
    var cls by remember { mutableStateOf(initial?.className.orEmpty()) }
    var target by remember { mutableStateOf((initial?.targetJuz ?: 5).toString()) }
    var completed by remember { mutableStateOf((initial?.completedJuz ?: 0.0).toString()) }
    var parent by remember { mutableStateOf(initial?.parentName.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap Siswa *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("Kelas *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = nis, onValueChange = { nis = it }, label = { Text("NIS") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = target, onValueChange = { target = it.filter { c -> c.isDigit() } }, label = { Text("Target Juz") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = completed, onValueChange = { completed = it }, label = { Text("Tercapai (Juz)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = parent, onValueChange = { parent = it }, label = { Text("Nama Orang Tua / Wali") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Catatan Pembimbing") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && cls.isNotBlank(),
                onClick = {
                    onSave(
                        name.trim(),
                        nis.trim(),
                        cls.trim(),
                        (target.toIntOrNull() ?: 5).coerceIn(1, 30),
                        (completed.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 30.0),
                        parent.trim(),
                        notes.trim()
                    )
                },
                modifier = Modifier.testTag("save_student_button")
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
