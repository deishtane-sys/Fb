package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.RecitationStatus
import com.example.data.model.WeightedScoreBreakdown
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusCorrectGreen
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusUnreadLight
import com.example.ui.theme.StatusVerifyAmber
import com.example.util.ScoringCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LhTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("topbar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun AiDisconnectedBanner(
    title: String = "AI Belum Terhubung",
    message: String = "Analisis otomatis Gemini memerlukan Firebase AI Logic. Saat ini sistem menyimpan rekaman lokal & mendukung verifikasi guru.",
    onInfoClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(GoldPrimary.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = "AI belum terhubung",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                )
            }
            if (onInfoClick != null) {
                IconButton(onClick = onInfoClick, modifier = Modifier.testTag("ai_info_button")) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Petunjuk konfigurasi AI",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}

@Composable
fun RecitationStatusBadge(status: RecitationStatus, modifier: Modifier = Modifier) {
    val (bg, fg, dot) = when (status) {
        RecitationStatus.CORRECT -> Triple(
            StatusCorrectGreen.copy(alpha = 0.14f),
            StatusCorrectGreen,
            StatusCorrectGreen
        )
        RecitationStatus.ERROR -> Triple(
            StatusErrorRed.copy(alpha = 0.14f),
            StatusErrorRed,
            StatusErrorRed
        )
        RecitationStatus.NEEDS_VERIFICATION -> Triple(
            StatusVerifyAmber.copy(alpha = 0.16f),
            StatusVerifyAmber,
            StatusVerifyAmber
        )
        RecitationStatus.UNREAD -> Triple(
            StatusUnreadLight.copy(alpha = 0.25f),
            MaterialTheme.colorScheme.onSurfaceVariant,
            StatusUnreadLight
        )
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, dot.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SoundWaveVisualizer(
    amplitudes: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp
) {
    val activeColor = if (isActive) EmeraldBright else MaterialTheme.colorScheme.outline
    val goldAccent = GoldPrimary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val count = amplitudes.size.coerceAtLeast(1)
        val totalSpacing = size.width * 0.35f
        val gap = totalSpacing / (count - 1).coerceAtLeast(1)
        val barWidth = ((size.width - totalSpacing) / count).coerceAtLeast(3f)
        val centerY = size.height / 2f

        amplitudes.forEachIndexed { index, rawLevel ->
            val level = if (isActive) rawLevel.coerceIn(0.12f, 1f) else 0.14f
            val barHeight = (size.height * 0.9f) * level
            val x = index * (barWidth + gap)
            val color = when {
                !isActive -> activeColor.copy(alpha = 0.45f)
                index % 5 == 2 -> goldAccent
                else -> activeColor
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun InteractiveMicButton(
    isRecording: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.18f else 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isRecording) 700 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val outerColor = if (isRecording) StatusErrorRed else EmeraldPrimary
    val gradient = if (isRecording) {
        Brush.linearGradient(listOf(StatusErrorRed, Color(0xFF991B1B)))
    } else {
        Brush.linearGradient(listOf(EmeraldBright, EmeraldDeep))
    }

    Box(
        modifier = modifier.size(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(outerColor.copy(alpha = if (isRecording) 0.25f else 0.15f))
        )
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(gradient)
                .clickable(onClick = onClick)
                .testTag("mic_record_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = if (isRecording) "Hentikan rekaman" else "Mulai merekam bacaan",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
fun ScoreDonutChart(
    score: Double?,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp
) {
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val sweepColor = when {
        score == null -> trackColor
        score >= 90 -> StatusCorrectGreen
        score >= 80 -> EmeraldPrimary
        score >= 70 -> GoldPrimary
        score >= 60 -> StatusVerifyAmber
        else -> StatusErrorRed
    }
    val sweepAngle = ((score ?: 0.0) / 100.0 * 360.0).toFloat().coerceIn(0f, 360f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (score != null) {
                drawArc(
                    color = sweepColor,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = ScoringCalculator.formatScore(score),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun ScoreRubricBarChart(
    breakdown: WeightedScoreBreakdown,
    modifier: Modifier = Modifier
) {
    val entries = listOf(
        Triple("Ketepatan Ayat (25%)", breakdown.accuracy, EmeraldPrimary),
        Triple("Tajwid (25%)", breakdown.tajwid, Color(0xFF2563EB)),
        Triple("Makharijul Huruf (20%)", breakdown.makhraj, GoldPrimary),
        Triple("Panjang Pendek (15%)", breakdown.mad, Color(0xFF9333EA)),
        Triple("Kelancaran (15%)", breakdown.fluency, Color(0xFF0D9488))
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        entries.forEach { (label, value, color) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = value?.let { "$it / 100" } ?: "Belum dinilai",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (value != null) color else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { (value ?: 0) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (value != null) color else MaterialTheme.colorScheme.outlineVariant,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun IslamicGeometricDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = GoldPrimary.copy(alpha = 0.45f)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(GoldPrimary)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = GoldPrimary.copy(alpha = 0.45f)
        )
    }
}

@Composable
fun VoiceConsentDialog(
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = "Persetujuan privasi",
                tint = EmeraldPrimary
            )
        },
        title = {
            Text("Persetujuan Perekaman Suara", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Sebelum merekam bacaan Al-Qur'an, mohon setujui bahwa suara Anda akan direkam menggunakan mikrofon perangkat dan disimpan secara lokal di perangkat ini untuk pemutaran ulang dan evaluasi guru.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Anda dapat menghapus rekaman kapan saja dari menu Riwayat Bacaan atau Pengaturan.\n• Data tidak dikirim ke server eksternal selama Firebase belum diaktifkan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                modifier = Modifier.testTag("consent_accept_button")
            ) {
                Text("Saya Setuju & Lanjutkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun TeacherGradingDialog(
    title: String,
    initialAccuracy: Int? = null,
    initialTajwid: Int? = null,
    initialMakhraj: Int? = null,
    initialMad: Int? = null,
    initialFluency: Int? = null,
    initialStatus: RecitationStatus = RecitationStatus.CORRECT,
    initialNotes: String = "",
    onSave: (
        accuracy: Int?,
        tajwid: Int?,
        makhraj: Int?,
        mad: Int?,
        fluency: Int?,
        status: RecitationStatus,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var acc by remember { mutableFloatStateOf((initialAccuracy ?: 85).toFloat()) }
    var taj by remember { mutableFloatStateOf((initialTajwid ?: 85).toFloat()) }
    var mak by remember { mutableFloatStateOf((initialMakhraj ?: 82).toFloat()) }
    var mad by remember { mutableFloatStateOf((initialMad ?: 85).toFloat()) }
    var flu by remember { mutableFloatStateOf((initialFluency ?: 85).toFloat()) }
    var status by remember { mutableStateOf(initialStatus) }
    var notes by remember { mutableStateOf(initialNotes) }

    val preview = ScoringCalculator.breakdown(
        acc.toInt(), taj.toInt(), mak.toInt(), mad.toInt(), flu.toInt()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Nilai Akhir Terbobot", style = MaterialTheme.typography.labelMedium)
                            Text(
                                ScoringCalculator.categoryLabel(preview.totalScore),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = ScoringCalculator.formatScore(preview.totalScore),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                GradeSliderRow("Ketepatan Ayat (25%)", acc) { acc = it }
                GradeSliderRow("Tajwid (25%)", taj) { taj = it }
                GradeSliderRow("Makharijul Huruf (20%)", mak) { mak = it }
                GradeSliderRow("Panjang Pendek (15%)", mad) { mad = it }
                GradeSliderRow("Kelancaran (15%)", flu) { flu = it }

                Text("Status Bacaan", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        RecitationStatus.CORRECT to "Benar",
                        RecitationStatus.ERROR to "Perbaikan",
                        RecitationStatus.NEEDS_VERIFICATION to "Verifikasi"
                    ).forEach { (st, lbl) ->
                        val selected = status == st
                        OutlinedButton(
                            onClick = { status = st },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Koreksi Guru") },
                    placeholder = { Text("Contoh: Perjelas ghunnah & panjang mad 4 harakat") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(acc.toInt(), taj.toInt(), mak.toInt(), mad.toInt(), flu.toInt(), status, notes)
                },
                modifier = Modifier.testTag("save_teacher_grade_button")
            ) {
                Text("Sahkan Nilai")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun GradeSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                "${value.toInt()}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..100f
        )
    }
}

@Composable
fun LhBrandLogoEmblem(size: Dp = 44.dp) {
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(12.dp),
        color = NavyDeep,
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.8f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size * 0.72f)) {
                val w = this.size.width
                val h = this.size.height
                val bars = listOf(0.28f, 0.55f, 0.85f, 0.62f, 0.92f, 0.55f, 0.30f)
                val gap = w * 0.06f
                val barW = (w - gap * (bars.size - 1)) / bars.size
                bars.forEachIndexed { idx, frac ->
                    val bh = h * frac * 0.65f
                    drawRoundRect(
                        color = if (idx == 4 || idx == 2) GoldBright else EmeraldBright,
                        topLeft = Offset(idx * (barW + gap), (h - bh) / 2f + h * 0.08f),
                        size = Size(barW, bh),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }
        }
    }
}
