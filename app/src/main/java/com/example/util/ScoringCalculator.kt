package com.example.util

import com.example.data.model.ScoreCategory
import com.example.data.model.WeightedScoreBreakdown
import java.util.Locale

object ScoringCalculator {
    fun breakdown(
        accuracy: Int?,
        tajwid: Int?,
        makhraj: Int?,
        mad: Int?,
        fluency: Int?
    ): WeightedScoreBreakdown = WeightedScoreBreakdown(
        accuracy = accuracy?.coerceIn(0, 100),
        tajwid = tajwid?.coerceIn(0, 100),
        makhraj = makhraj?.coerceIn(0, 100),
        mad = mad?.coerceIn(0, 100),
        fluency = fluency?.coerceIn(0, 100)
    )

    fun formatScore(score: Double?): String {
        return if (score == null) "—" else String.format(Locale.US, "%.1f", score)
    }

    fun categoryLabel(score: Double?): String {
        val cat = WeightedScoreBreakdown.classifyScore(score)
        return if (cat == ScoreCategory.BELUM_DINILAI) cat.label else "${cat.label} (${cat.rangeLabel})"
    }

    fun firstWordsHint(arabicText: String, wordCount: Int = 3): String {
        val words = arabicText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return ""
        val takeCount = wordCount.coerceAtMost(words.size)
        val suffix = if (words.size > takeCount) " ..." else ""
        return words.take(takeCount).joinToString(" ") + suffix
    }
}
