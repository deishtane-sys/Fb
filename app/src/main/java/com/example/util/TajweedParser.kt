package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.data.model.TajweedCatalog
import com.example.data.model.TajweedRuleInfo

data class ParsedTajweedAyah(
    val annotatedText: AnnotatedString,
    val detectedRules: List<TajweedRuleInfo>
)

/**
 * Parses Al-Quran Cloud `quran-tajweed` notation: e.g. `[h:1[ٱ]]`, `[l[ل]]`, `[n[ا]]`.
 */
object TajweedParser {
    private val tokenRegex = Regex("""\[([a-zA-Z])(?::\d+)?\[([^\]\[]*)\]""")

    fun parse(rawTajweed: String, defaultColor: Color, enableColors: Boolean): ParsedTajweedAyah {
        if (rawTajweed.isBlank()) {
            return ParsedTajweedAyah(AnnotatedString(""), emptyList())
        }
        val detectedCodes = linkedSetOf<String>()
        val annotated = buildAnnotatedString {
            var cursor = 0
            for (match in tokenRegex.findAll(rawTajweed)) {
                val start = match.range.first
                if (start > cursor) {
                    withStyle(SpanStyle(color = defaultColor)) {
                        append(rawTajweed.substring(cursor, start))
                    }
                }
                val code = match.groupValues[1].lowercase()
                val text = match.groupValues[2]
                val rule = TajweedCatalog.fromCode(code)
                detectedCodes.add(code)
                if (enableColors) {
                    withStyle(SpanStyle(color = rule.color)) {
                        append(text)
                    }
                } else {
                    withStyle(SpanStyle(color = defaultColor)) {
                        append(text)
                    }
                }
                cursor = match.range.last + 1
            }
            if (cursor < rawTajweed.length) {
                // Append any trailing characters stripping leftover stray brackets
                val tail = rawTajweed.substring(cursor).replace("[", "").replace("]", "")
                withStyle(SpanStyle(color = defaultColor)) {
                    append(tail)
                }
            }
        }
        val rules = detectedCodes.map { TajweedCatalog.fromCode(it) }.distinctBy { it.name }
        return ParsedTajweedAyah(annotatedText = annotated, detectedRules = rules)
    }

    fun stripMarkup(rawTajweed: String): String {
        return tokenRegex.replace(rawTajweed) { it.groupValues[2] }
            .replace("[", "")
            .replace("]", "")
    }
}
