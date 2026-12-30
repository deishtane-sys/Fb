package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.TajweedGhunnahGreen
import com.example.ui.theme.TajweedIdghamBighunnahEmerald
import com.example.ui.theme.TajweedIdghamBilaghunnahOrange
import com.example.ui.theme.TajweedIdghamMimiCyan
import com.example.ui.theme.TajweedIkhfaPurple
import com.example.ui.theme.TajweedIkhfaSyafawiMagenta
import com.example.ui.theme.TajweedIqlabTeal
import com.example.ui.theme.TajweedLamQamariyahAmber
import com.example.ui.theme.TajweedLamSyamsiyahSlate
import com.example.ui.theme.TajweedMadJaizIndigo
import com.example.ui.theme.TajweedMadLazimNavy
import com.example.ui.theme.TajweedMadNormalBlue
import com.example.ui.theme.TajweedMadWajibDeepBlue
import com.example.ui.theme.TajweedQalqalahRed
import com.example.ui.theme.TajweedSilentGray
import com.example.ui.theme.TajweedTafkhimBrown
import com.example.ui.theme.TajweedTarqiqCyan

enum class AppRoute {
    HOME,
    DETEKSI_AI,
    TAHSIN,
    TAHFIZ,
    UJIAN,
    MUROTTAL,
    RIWAYAT,
    DASHBOARD_GURU,
    DATA_SISWA,
    REKAP_NILAI,
    TUNTAS_5_JUZ,
    PENGATURAN
}

enum class UserRole(val label: String) {
    SISWA("Siswa"),
    GURU("Guru"),
    ADMIN("Administrator")
}

enum class RecitationMode(val label: String, val description: String) {
    DETEKSI("Deteksi AI", "Analisis bacaan & hukum tajwid melalui mikrofon"),
    TAHSIN("Mode Tahsin", "Baca dengan teks Al-Qur'an dan evaluasi per ayat"),
    TAHFIZ("Mode Tahfiz", "Uji hafalan tanpa teks dengan bantuan potongan ayat"),
    UJIAN("Mode Ujian", "Penilaian ujian terstruktur dengan pengesahan guru")
}

enum class RecitationStatus(val label: String) {
    CORRECT("Bacaan Benar"),
    ERROR("Terdeteksi Kesalahan"),
    NEEDS_VERIFICATION("Perlu Verifikasi Guru"),
    UNREAD("Belum Dibaca")
}

enum class ExamType(val label: String) {
    TAHSIN("Tahsin"),
    TAHFIZ("Tahfiz"),
    TASMI("Tasmi'"),
    MUNAQASYAH("Munaqasyah")
}

enum class ScoreCategory(val label: String, val rangeLabel: String) {
    MUMTAZ("Mumtaz", "90–100"),
    JAYYID_JIDDAN("Jayyid Jiddan", "80–89"),
    JAYYID("Jayyid", "70–79"),
    MAQBUL("Maqbul", "60–69"),
    PERLU_BIMBINGAN("Perlu Bimbingan", "< 60"),
    BELUM_DINILAI("Belum Dinilai", "—")
}

enum class ThemePreference(val label: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Mode Terang"),
    DARK("Mode Gelap")
}

data class TajweedRuleInfo(
    val code: String,
    val name: String,
    val shortDesc: String,
    val color: Color
)

object TajweedCatalog {
    val allRules: List<TajweedRuleInfo> = listOf(
        TajweedRuleInfo("z", "Izhar Halqi", "Nun sukun/tanwin bertemu huruf tenggorokan dibaca jelas", TajweedLamQamariyahAmber),
        TajweedRuleInfo("a", "Idgham Bighunnah", "Melebur dengan dengung 2 harakat (ي ن م و)", TajweedIdghamBighunnahEmerald),
        TajweedRuleInfo("u", "Idgham Bilaghunnah", "Melebur tanpa dengung (ل ر)", TajweedIdghamBilaghunnahOrange),
        TajweedRuleInfo("i", "Iqlab", "Nun sukun/tanwin bertemu ب berubah jadi mim berdengung", TajweedIqlabTeal),
        TajweedRuleInfo("f", "Ikhfa Haqiqi", "Bacaan samar disertai dengung 2 harakat", TajweedIkhfaPurple),
        TajweedRuleInfo("c", "Ikhfa Syafawi", "Mim sukun bertemu ب dibaca samar di bibir", TajweedIkhfaSyafawiMagenta),
        TajweedRuleInfo("w", "Idgham Mimi", "Mim sukun bertemu م melebur disertai dengung", TajweedIdghamMimiCyan),
        TajweedRuleInfo("y", "Izhar Syafawi", "Mim sukun bertemu selain م & ب dibaca jelas", TajweedLamQamariyahAmber),
        TajweedRuleInfo("g", "Ghunnah", "Dengung pada nun atau mim bertasydid (2 harakat)", TajweedGhunnahGreen),
        TajweedRuleInfo("q", "Qalqalah", "Pantulan suara pada huruf ق ط ب ج د sukun", TajweedQalqalahRed),
        TajweedRuleInfo("n", "Mad Thabi'i", "Panjang alami 2 harakat", TajweedMadNormalBlue),
        TajweedRuleInfo("o", "Mad Wajib Muttasil", "Panjang wajib 4–5 harakat (satu kata dengan hamzah)", TajweedMadWajibDeepBlue),
        TajweedRuleInfo("p", "Mad Jaiz Munfasil", "Panjang 2/4/5 harakat (beda kata atau waqaf)", TajweedMadJaizIndigo),
        TajweedRuleInfo("m", "Mad Lazim", "Panjang wajib 6 harakat", TajweedMadLazimNavy),
        TajweedRuleInfo("l", "Alif Lam Syamsiyah", "Lam tidak dibaca, masuk ke huruf tasydid berikutnya", TajweedLamSyamsiyahSlate),
        TajweedRuleInfo("r", "Alif Lam Qamariyah", "Lam dibaca jelas", TajweedLamQamariyahAmber),
        TajweedRuleInfo("t", "Tafkhim", "Huruf dibaca tebal", TajweedTafkhimBrown),
        TajweedRuleInfo("e", "Tarqiq", "Huruf dibaca tipis", TajweedTarqiqCyan),
        TajweedRuleInfo("h", "Hamzatul Wasl", "Gugur ketika dibaca sambung", TajweedSilentGray),
        TajweedRuleInfo("s", "Huruf Tidak Dibaca", "Tanda huruf diam / tidak dilafalkan", TajweedSilentGray)
    )

    private val byCode = allRules.associateBy { it.code }

    fun fromCode(code: String): TajweedRuleInfo {
        return byCode[code.lowercase()] ?: when (code.lowercase()) {
            "d" -> TajweedRuleInfo("d", "Idgham Mutajanisain", "Melebur dua huruf sejenis makhraj", TajweedIdghamBighunnahEmerald)
            "b" -> TajweedRuleInfo("b", "Idgham Mutaqaribain", "Melebur dua huruf berdekatan makhraj", TajweedIdghamBilaghunnahOrange)
            else -> TajweedRuleInfo(code, "Kaidah Tajwid", "Tanda baca tajwid Al-Qur'an", TajweedSilentGray)
        }
    }
}

data class SurahSummary(
    val number: Int,
    val arabicName: String,
    val latinName: String,
    val translationId: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

data class AyahContent(
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val uthmaniText: String,
    val tajweedRawText: String,
    val translationId: String,
    val audioUrl: String,
    val juz: Int
)

/**
 * Standard Mushaf Uthmani starting Surah index for each Juz 1..30.
 */
object JuzRanges {
    // Pair(startSurah, endSurah) for quick Surah filtering by Juz
    val juzSurahBounds: Map<Int, Pair<Int, Int>> = mapOf(
        1 to (1 to 2), 2 to (2 to 2), 3 to (2 to 3), 4 to (3 to 4), 5 to (4 to 4),
        6 to (4 to 5), 7 to (5 to 6), 8 to (6 to 7), 9 to (7 to 8), 10 to (8 to 9),
        11 to (9 to 11), 12 to (11 to 12), 13 to (12 to 14), 14 to (15 to 16), 15 to (17 to 18),
        16 to (18 to 20), 17 to (21 to 22), 18 to (23 to 25), 19 to (25 to 27), 20 to (27 to 29),
        21 to (29 to 33), 22 to (33 to 36), 23 to (36 to 39), 24 to (39 to 41), 25 to (41 to 45),
        26 to (46 to 51), 27 to (51 to 57), 28 to (58 to 66), 29 to (67 to 77), 30 to (78 to 114)
    )

    fun filterSurahsByJuz(surahs: List<SurahSummary>, juz: Int?): List<SurahSummary> {
        if (juz == null) return surahs
        val bounds = juzSurahBounds[juz] ?: return surahs
        return surahs.filter { it.number in bounds.first..bounds.second }
    }
}

data class RecitationAnalysisResult(
    val isAiConnected: Boolean,
    val status: RecitationStatus,
    val headline: String,
    val explanation: String,
    val noticeBanner: String,
    val recommendedAction: String,
    val scoreAccuracy: Int? = null,
    val scoreTajwid: Int? = null,
    val scoreMakhraj: Int? = null,
    val scoreMad: Int? = null,
    val scoreFluency: Int? = null,
    val samplePreviewNote: String? = null
)

data class WeightedScoreBreakdown(
    val accuracy: Int?,
    val tajwid: Int?,
    val makhraj: Int?,
    val mad: Int?,
    val fluency: Int?
) {
    val availableCount: Int
        get() = listOf(accuracy, tajwid, makhraj, mad, fluency).count { it != null }

    val totalScore: Double?
        get() {
            if (accuracy == null && tajwid == null && makhraj == null && mad == null && fluency == null) {
                return null
            }
            var weightedSum = 0.0
            var weightSum = 0.0
            accuracy?.let { weightedSum += it * 0.25; weightSum += 0.25 }
            tajwid?.let { weightedSum += it * 0.25; weightSum += 0.25 }
            makhraj?.let { weightedSum += it * 0.20; weightSum += 0.20 }
            mad?.let { weightedSum += it * 0.15; weightSum += 0.15 }
            fluency?.let { weightedSum += it * 0.15; weightSum += 0.15 }
            return if (weightSum > 0) weightedSum / weightSum else null
        }

    val category: ScoreCategory
        get() = classifyScore(totalScore)

    companion object {
        fun classifyScore(score: Double?): ScoreCategory {
            if (score == null) return ScoreCategory.BELUM_DINILAI
            return when {
                score >= 90.0 -> ScoreCategory.MUMTAZ
                score >= 80.0 -> ScoreCategory.JAYYID_JIDDAN
                score >= 70.0 -> ScoreCategory.JAYYID
                score >= 60.0 -> ScoreCategory.MAQBUL
                else -> ScoreCategory.PERLU_BIMBINGAN
            }
        }
    }
}

data class SchoolSettings(
    val appName: String = "LH QURAN AI",
    val schoolName: String = "SMP ISLAM TERPADU LUKMANUL HAKIM",
    val slogan: String = "Qur'ani, Cerdas, Berakhlak Mulia",
    val logoUri: String = "",
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val activeRole: UserRole = UserRole.SISWA,
    val voiceConsentAccepted: Boolean = false
)
