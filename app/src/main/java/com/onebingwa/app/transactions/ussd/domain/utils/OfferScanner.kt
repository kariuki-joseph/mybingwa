package com.onebingwa.app.transactions.ussd.domain.utils

import com.onebingwa.app.transactions.ussd.domain.enums.StepAction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferScanner @Inject constructor() {
    private val moreRegex = Regex("([0-9#*]+)\\s*[:.)]?\\s*(MORE|NEXT)", RegexOption.IGNORE_CASE)

    fun isInvalidInput(screenText: String): Boolean =
        UssdInvalidInput.isInvalidScreen(screenText)

    fun findAction(
        screenText: String,
        textRegex: String,
    ): StepAction? {
        if (textRegex.isBlank()) return null

        val targetRegex = try {
            Regex(textRegex, RegexOption.IGNORE_CASE)
        } catch (_: Exception) {
            return null
        }

        UssdMenuOptionIndex.find(screenText, targetRegex)?.let {
            return StepAction.TargetFound(it)
        }

        for (line in screenText.lines()) {
            for (match in moreRegex.findAll(line)) {
                val (index, _) = match.destructured
                return StepAction.More(index)
            }
        }

        return null
    }

    fun matchesInputScreen(screenText: String, pattern: String?): Boolean {
        if (pattern.isNullOrBlank()) return true
        return try {
            Regex(pattern, RegexOption.IGNORE_CASE).containsMatchIn(screenText)
        } catch (_: Exception) {
            false
        }
    }
}
