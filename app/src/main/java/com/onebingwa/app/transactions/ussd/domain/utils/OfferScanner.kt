package com.onebingwa.app.transactions.ussd.domain.utils

import com.onebingwa.app.transactions.ussd.domain.enums.StepAction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferScanner @Inject constructor() {

    private val indexRegex = Regex("([0-9#*]+)[\\s.:)]+(.*)", RegexOption.IGNORE_CASE)
    private val moreRegex = Regex("([0-9#*]+)\\s*[:.)]?\\s*(MORE|NEXT)", RegexOption.IGNORE_CASE)

    fun isInvalidChoice(screenText: String): Boolean {
        return screenText.contains("invalid choice", ignoreCase = true)
    }

    fun findAction(
        screenText: String,
        textRegex: String,
    ): StepAction? {
        if (textRegex.isBlank()) return null

        val targetRegex = try {
            Regex(textRegex, RegexOption.IGNORE_CASE)
        } catch (e: Exception) {
            return null
        }

        val lines = screenText.lines()

        for (line in lines) {
            val match = indexRegex.matchEntire(line.trim())
            if (match != null) {
                val (index, text) = match.destructured
                if (targetRegex.containsMatchIn(text)) {
                    return StepAction.TargetFound(index)
                }
            }
        }

        for (line in lines) {
            val matches = moreRegex.findAll(line)
            for (match in matches) {
                val (index, _) = match.destructured
                return StepAction.More(index)
            }
        }

        return null
    }
}
