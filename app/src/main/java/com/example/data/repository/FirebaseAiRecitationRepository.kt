package com.example.data.repository

import android.util.Log
import com.example.data.model.RecitationAnalysisResult
import com.example.data.model.RecitationMode
import com.example.data.model.RecitationStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File

private const val AI_TAG = "QuranAiLogic"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_INLINE_AUDIO_BYTES = 19 * 1024 * 1024 // < 20MB limit

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

/**
 * Real Firebase AI Logic implementation sending the recorded audio file (.m4a)
 * alongside verified Quran reference metadata to Gemini for Tajwid/Makhraj/Mad/Fluency analysis.
 */
class FirebaseAiRecitationRepository : AiRecitationRepository {
    override val isConnected: Boolean = true
    override val statusLabel: String = "AI Terhubung (Firebase AI Logic)"
    override val setupInstructions: String =
        "Firebase AI Logic (Gemini) aktif dan diamankan melalui Firebase App Check tanpa API key manual. " +
            "Hasil analisis AI bersifat bantuan pembelajaran — tetap konfirmasikan ke guru Al-Qur'an untuk pengesahan nilai akhir."

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "status" to Schema.enumeration(
                values = listOf("CORRECT", "ERROR", "NEEDS_VERIFICATION"),
                description = "Use NEEDS_VERIFICATION whenever audio is unclear or teacher validation is needed"
            ),
            "headline" to Schema.string(description = "Short Indonesian summary title"),
            "explanation" to Schema.string(description = "Detailed Indonesian explanation of observed recitation quality, errors, tajwid, makhraj, mad, and waqaf. Do NOT invent errors if audio is unclear."),
            "recommendedAction" to Schema.string(description = "Actionable Indonesian tip to improve recitation"),
            "scoreAccuracy" to Schema.integer(description = "0-100 or null if audio unclear", nullable = true),
            "scoreTajwid" to Schema.integer(description = "0-100 or null if audio unclear", nullable = true),
            "scoreMakhraj" to Schema.integer(description = "0-100 or null if audio unclear", nullable = true),
            "scoreMad" to Schema.integer(description = "0-100 or null if audio unclear", nullable = true),
            "scoreFluency" to Schema.integer(description = "0-100 or null if audio unclear", nullable = true)
        ),
        optionalProperties = listOf(
            "scoreAccuracy", "scoreTajwid", "scoreMakhraj", "scoreMad", "scoreFluency"
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = evaluationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val systemPrompt = content {
        text(
            "Anda adalah asisten pengajar Al-Qur'an (Tahsin, Tahfiz, Tilawah) untuk siswa SMP Islam Terpadu Lukmanul Hakim. " +
                "Analisis rekaman audio yang dikirimkan secara jujur dan akurat dalam Bahasa Indonesia. " +
                "Evaluasi ketepatan ayat, hukum tajwid (izhar, idgham, iqlab, ikhfa, ghunnah, qalqalah, mad, alif lam, tafkhim/tarqiq), " +
                "makharijul huruf, panjang-pendek (mad), dan kelancaran/waqaf. " +
                "ATURAN PENTING: JANGAN mengarang kesalahan atau nilai palsu apabila audio sunyi, berisik, terlalu pendek, atau tidak dapat dipastikan. " +
                "Jika tidak yakin pada suatu komponen, isi nilai komponen tersebut dengan null dan gunakan status NEEDS_VERIFICATION. " +
                "Ingatkan dengan sopan bahwa AI adalah asisten pembelajaran dan bukan pengganti guru Al-Qur'an."
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun analyzeRecitation(
        mode: RecitationMode,
        surahName: String,
        startAyah: Int,
        endAyah: Int,
        recordingPath: String,
        durationSeconds: Int
    ): RecitationAnalysisResult = withContext(Dispatchers.IO) {
        val audioFile = File(recordingPath)
        if (!audioFile.exists() || audioFile.length() == 0L) {
            throw IllegalStateException("File rekaman audio tidak ditemukan atau kosong.")
        }
        if (audioFile.length() > MAX_INLINE_AUDIO_BYTES) {
            throw IllegalStateException("Ukuran rekaman melebihi batas 19 MB. Rekam rentang ayat yang lebih pendek.")
        }

        val audioBytes = audioFile.readBytes()
        val range = if (startAyah == endAyah) "Ayat $startAyah" else "Ayat $startAyah–$endAyah"
        val prompt = content {
            inlineData(audioBytes, "audio/mp4")
            text(
                "Mode latihan: ${mode.label}. Surah target: $surahName ($range). " +
                    "Durasi rekaman: $durationSeconds detik. " +
                    "Dengarkan audio bacaan ini dan berikan analisis jujur dalam format JSON yang diminta."
            )
        }

        val jsonText = runWithFallback { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { sb.append(it) }
            }
            sb.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini mengembalikan respons kosong. Silakan coba lagi.")
        }

        val json = JSONObject(jsonText)
        val rawStatus = json.optString("status", "NEEDS_VERIFICATION")
        val status = RecitationStatus.entries.firstOrNull { it.name == rawStatus }
            ?: RecitationStatus.NEEDS_VERIFICATION

        fun optNullableScore(key: String): Int? =
            if (json.has(key) && !json.isNull(key)) json.optInt(key).coerceIn(0, 100) else null

        RecitationAnalysisResult(
            isAiConnected = true,
            status = status,
            headline = json.optString("headline", "Hasil Analisis Gemini AI"),
            explanation = json.optString("explanation", ""),
            noticeBanner = "Dianalisis oleh Gemini melalui Firebase AI Logic. Tetap sahkan bersama guru Al-Qur'an.",
            recommendedAction = json.optString("recommendedAction", "Dengarkan contoh murottal dan ulangi latihan."),
            scoreAccuracy = optNullableScore("scoreAccuracy"),
            scoreTajwid = optNullableScore("scoreTajwid"),
            scoreMakhraj = optNullableScore("scoreMakhraj"),
            scoreMad = optNullableScore("scoreMad"),
            scoreFluency = optNullableScore("scoreFluency"),
            samplePreviewNote = null
        )
    }
}
