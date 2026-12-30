package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.RecitationRecordEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TuntasProgressEntity
import com.example.data.model.SchoolSettings
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {
    private val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"))

    private fun exportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    fun exportRecapPdf(
        context: Context,
        settings: SchoolSettings,
        students: List<StudentEntity>,
        records: List<RecitationRecordEntity>,
        tuntasList: List<TuntasProgressEntity>
    ): Result<File> = runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerBg = Paint().apply { color = Color.parseColor("#0B1739") }
        val accentPaint = Paint().apply { color = Color.parseColor("#059669") }
        val goldPaint = Paint().apply { color = Color.parseColor("#D4AF37") }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 11f
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = Color.parseColor("#064E3B")
            textSize = 13f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 10f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 9f
            isAntiAlias = true
        }

        // Header Banner
        canvas.drawRect(0f, 0f, 595f, 92f, headerBg)
        canvas.drawRect(0f, 88f, 595f, 92f, goldPaint)
        canvas.drawText(settings.appName, 32f, 34f, titlePaint)
        canvas.drawText(settings.schoolName, 32f, 54f, subtitlePaint)
        canvas.drawText(settings.slogan, 32f, 72f, subtitlePaint)

        var y = 122f
        canvas.drawText("LAPORAN REKAPITULASI PENILAIAN & TUNTAS 5 JUZ", 32f, y, headingPaint)
        y += 16f
        canvas.drawText("Dicetak: ${dateFormat.format(Date())}", 32f, y, mutedPaint)
        y += 22f

        // Summary line
        canvas.drawRect(32f, y, 563f, y + 40f, Paint().apply { color = Color.parseColor("#ECFDF5") })
        canvas.drawRect(32f, y, 36f, y + 40f, accentPaint)
        val graded = records.mapNotNull { it.totalScore }
        val avg = if (graded.isNotEmpty()) String.format(Locale.US, "%.1f", graded.average()) else "—"
        canvas.drawText(
            "Total Siswa: ${students.size}   |   Total Setoran/Rekaman: ${records.size}   |   Rata-rata Nilai: $avg",
            48f,
            y + 24f,
            bodyPaint
        )
        y += 60f

        // Recent Recitations table
        canvas.drawText("Riwayat Penilaian Bacaan Terbaru", 32f, y, headingPaint)
        y += 16f
        canvas.drawLine(32f, y, 563f, y, accentPaint)
        y += 14f

        canvas.drawText("Siswa", 32f, y, Paint(bodyPaint).apply { isFakeBoldText = true })
        canvas.drawText("Surah / Ayat", 170f, y, Paint(bodyPaint).apply { isFakeBoldText = true })
        canvas.drawText("Mode", 315f, y, Paint(bodyPaint).apply { isFakeBoldText = true })
        canvas.drawText("Nilai", 390f, y, Paint(bodyPaint).apply { isFakeBoldText = true })
        canvas.drawText("Predikat / Status", 440f, y, Paint(bodyPaint).apply { isFakeBoldText = true })
        y += 14f

        records.take(15).forEach { r ->
            if (y < 690f) {
                canvas.drawText(r.studentName.take(22), 32f, y, bodyPaint)
                canvas.drawText("${r.surahName} (${r.startAyah}-${r.endAyah})".take(24), 170f, y, bodyPaint)
                canvas.drawText(r.modeName.take(10), 315f, y, bodyPaint)
                canvas.drawText(ScoringCalculator.formatScore(r.totalScore), 390f, y, bodyPaint)
                canvas.drawText(r.categoryLabel.take(20), 440f, y, bodyPaint)
                y += 16f
            }
        }

        if (records.isEmpty()) {
            canvas.drawText("Belum ada riwayat rekaman bacaan tersimpan.", 32f, y, mutedPaint)
            y += 20f
        }

        y += 16f
        canvas.drawText("Monitoring Program Tuntas 5 Juz", 32f, y, headingPaint)
        y += 16f
        canvas.drawLine(32f, y, 563f, y, goldPaint)
        y += 14f
        tuntasList.take(10).forEach { t ->
            if (y < 780f) {
                val pct = if (t.targetJuzSemester > 0) {
                    ((t.achievedJuz / t.targetJuzSemester) * 100).coerceIn(0.0, 100.0).toInt()
                } else 0
                canvas.drawText(
                    "${t.studentName} (${t.className}) — ${t.achievedJuz}/${t.targetJuzSemester} Juz ($pct%) — ${t.graduationStatus}",
                    32f,
                    y,
                    bodyPaint
                )
                y += 15f
            }
        }
        if (tuntasList.isEmpty()) {
            canvas.drawText("Belum ada data monitoring Program Tuntas 5 Juz.", 32f, y, mutedPaint)
        }

        canvas.drawText(
            "Catatan: AI merupakan asisten pembelajaran dan bukan pengganti guru Al-Qur'an.",
            32f,
            815f,
            mutedPaint
        )

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Rekap_LH_QURAN_AI_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }

    fun exportRecapCsv(
        context: Context,
        records: List<RecitationRecordEntity>,
        tuntasList: List<TuntasProgressEntity>
    ): Result<File> = runCatching {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel opens Indonesian characters cleanly
        sb.append('\uFEFF')
        sb.appendLine("Tanggal,Siswa,Kelas,Mode,Surah,Juz,Ayat Awal,Ayat Akhir,Ketepatan Ayat (25%),Tajwid (25%),Makhraj (20%),Mad (15%),Kelancaran (15%),Total Nilai,Kategori,Verifikasi Guru,Catatan")
        records.forEach { r ->
            sb.appendLine(
                listOf(
                    csv(dateFormat.format(Date(r.createdAt))),
                    csv(r.studentName),
                    csv(r.className),
                    csv(r.modeName),
                    csv(r.surahName),
                    r.juz.toString(),
                    r.startAyah.toString(),
                    r.endAyah.toString(),
                    r.scoreAccuracy?.toString().orEmpty(),
                    r.scoreTajwid?.toString().orEmpty(),
                    r.scoreMakhraj?.toString().orEmpty(),
                    r.scoreMad?.toString().orEmpty(),
                    r.scoreFluency?.toString().orEmpty(),
                    ScoringCalculator.formatScore(r.totalScore),
                    csv(r.categoryLabel),
                    if (r.teacherVerified) "Disahkan Guru" else "Menunggu Verifikasi",
                    csv(r.teacherNotes)
                ).joinToString(",")
            )
        }
        sb.appendLine()
        sb.appendLine("PROGRAM TUNTAS 5 JUZ")
        sb.appendLine("Siswa,Kelas,Semester,Target Juz,Tercapai Juz,Setoran,Murajaah,Status")
        tuntasList.forEach { t ->
            sb.appendLine(
                listOf(
                    csv(t.studentName),
                    csv(t.className),
                    csv(t.semester),
                    t.targetJuzSemester.toString(),
                    t.achievedJuz.toString(),
                    t.setoranCount.toString(),
                    t.murajaahCount.toString(),
                    csv(t.graduationStatus)
                ).joinToString(",")
            )
        }
        val outFile = File(exportsDir(context), "Rekap_LH_QURAN_AI_${System.currentTimeMillis()}.csv")
        outFile.writeText(sb.toString(), Charsets.UTF_8)
        outFile
    }

    fun exportParentProgressText(
        settings: SchoolSettings,
        item: TuntasProgressEntity
    ): String {
        val pct = if (item.targetJuzSemester > 0) {
            ((item.achievedJuz / item.targetJuzSemester) * 100).coerceIn(0.0, 100.0).toInt()
        } else 0
        return buildString {
            appendLine("*LAPORAN PERKEMBANGAN TUNTAS 5 JUZ*")
            appendLine("${settings.schoolName}")
            appendLine("${settings.appName} — ${settings.slogan}")
            appendLine()
            appendLine("Assalamu'alaikum Warahmatullahi Wabarakatuh,")
            appendLine("Berikut laporan perkembangan hafalan Al-Qur'an ananda:")
            appendLine("• Nama Siswa: ${item.studentName}")
            appendLine("• Kelas: ${item.className}")
            appendLine("• Semester: ${item.semester}")
            appendLine("• Capaian Hafalan: ${item.achievedJuz} dari ${item.targetJuzSemester} Juz ($pct%)")
            appendLine("• Jumlah Setoran: ${item.setoranCount} kali")
            appendLine("• Jumlah Murajaah: ${item.murajaahCount} kali")
            appendLine("• Status Program: ${item.graduationStatus}")
            if (item.lastSurahNote.isNotBlank()) {
                appendLine("• Catatan Terakhir: ${item.lastSurahNote}")
            }
            appendLine()
            appendLine("Jazakumullahu Khairan Katsiran.")
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun shareText(context: Context, text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun csv(value: String): String = "\"${value.replace("\"", "\"\"")}\""
}
