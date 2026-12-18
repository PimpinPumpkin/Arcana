package com.arcana.service.ai

import android.content.Context
import java.util.Locale

/**
 * The prompt for a large hosted model, which can be trusted with the whole reading at once. The
 * on-device model gets [ReadingScript] instead.
 */
internal object PromptBuilder {

    fun system(
        tone: InterpretationTone,
        language: String? = null,
        summaryHeading: String = "## Summary",
    ): String = buildString {
        append(ReadingScript.voice(tone))
        append("\n\n")
        append("Format the reading in Markdown, exactly like this:\n\n")
        append("One section per card, in the order given, each under the heading shown for it and 2 or 3 sentences long. Tie the card's meaning to its place in the spread.\n\n")
        append("Then a last section headed \"$summaryHeading\": 2 to 4 sentences on what the cards add up to. If a question was asked, answer it plainly here.\n\n")
        append("Cover every card. Do not add cards that were not drawn. No preamble and no sign-off.")
        if (!language.isNullOrBlank()) {
            append("\n\nAnswer in $language.")
        }
    }

    fun user(request: InterpretationRequest, language: String? = null): String = buildString {
        val drawn = request.drawnCards.sortedBy { it.positionIndex }
        val question = ReadingScript.question(request)
        val chinese = language?.contains("Chinese", ignoreCase = true) == true
        appendLine(if (question != null) "The reader asks: \"$question\"" else "The reader has no particular question. They want to know where things stand right now.")
        appendLine("Spread: ${request.spread.name}.")
        appendLine()
        drawn.forEachIndexed { i, card ->
            val position = request.spread.positions.firstOrNull { it.index == card.positionIndex }
            appendLine(ReadingScript.cardBrief(i + 1, drawn.size, card, position))
            appendLine("Heading to use: ${ReadingScript.heading(card, position, numbered = drawn.size > 1, chinese = chinese)}")
            appendLine()
        }
    }

    fun responseLanguage(context: Context): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
        return when (locale.language) {
            "zh" -> {
                val traditional = locale.script == "Hant" || locale.country == "TW" || locale.country == "HK" || locale.country == "MO"
                if (traditional) "Traditional Chinese" else "Simplified Chinese"
            }
            "en" -> "English"
            else -> locale.getDisplayLanguage(Locale.ENGLISH).ifBlank { "English" }
        }
    }
}
