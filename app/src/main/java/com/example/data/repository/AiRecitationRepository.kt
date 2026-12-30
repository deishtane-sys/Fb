package com.example.data.repository

import com.example.data.model.RecitationAnalysisResult
import com.example.data.model.RecitationMode
import com.example.data.model.RecitationStatus

/**
 * Single boundary interface for AI recitation analysis.
 * Backed by Firebase AI Logic once Firebase is enabled by the user.
 */
interface AiRecitationRepository {
    val isConnected: Boolean
    val statusLabel: String
    val setupInstructions: String

    suspend fun analyzeRecitation(
        mode: RecitationMode,
        surahName: String,
        startAyah: Int,
        endAyah: Int,
        recordingPath: String,
        durationSeconds: Int
    ): RecitationAnalysisResult
}

/**
 * Honest unconfigured implementation used when Firebase setup was declined.
 * Never fabricates recitation errors or fake numeric scores.
 */
class UnconfiguredAiRecitationRepository : AiRecitationRepository {
    override val isConnected: Boolean = false
    override val statusLabel: String = "AI Belum Terhubung"
    override val setupInstructions: String =
        "Analisis audio bacaan Al-Qur'an berbasis Gemini pada aplikasi Android AI Studio memerlukan " +
            "Firebase AI Logic (tanpa API key manual). Saat ini fitur berjalan dalam mode verifikasi guru: " +
            "rekaman Anda tetap tersimpan secara lokal dan dapat dinilai langsung oleh guru."

    override suspend fun analyzeRecitation(
        mode: RecitationMode,
        surahName: String,
        startAyah: Int,
        endAyah: Int,
        recordingPath: String,
        durationSeconds: Int
    ): RecitationAnalysisResult {
        val range = if (startAyah == endAyah) "Ayat $startAyah" else "Ayat $startAyah–$endAyah"
        return RecitationAnalysisResult(
            isAiConnected = false,
            status = RecitationStatus.NEEDS_VERIFICATION,
            headline = "AI Belum Terhubung — Perlu Verifikasi Guru",
            explanation = "Rekaman $surahName ($range, durasi ${durationSeconds} dtk) berhasil disimpan di perangkat. " +
                "Karena layanan AI Gemini (Firebase AI Logic) belum diaktifkan, sistem tidak membuat kesalahan " +
                "atau nilai palsu. Silakan putar ulang rekaman dan minta verifikasi serta penilaian dari guru Al-Qur'an.",
            noticeBanner = "Fitur analisis otomatis AI memerlukan Firebase. Saat ini ditampilkan status placeholder verifikasi guru.",
            recommendedAction = "Dengarkan contoh murottal terverifikasi, ulangi bacaan bila perlu, atau tekan 'Beri Nilai Guru' untuk mengisi rubrik penilaian 0–100.",
            scoreAccuracy = null,
            scoreTajwid = null,
            scoreMakhraj = null,
            scoreMad = null,
            scoreFluency = null,
            samplePreviewNote = "Pratinjau format evaluasi (${mode.label}): Ketepatan ayat 25%, Tajwid 25%, Makharijul huruf 20%, Panjang pendek 15%, Kelancaran 15%. Nilai akan terhitung otomatis setelah guru mengisi komponen atau setelah AI terhubung."
        )
    }
}
