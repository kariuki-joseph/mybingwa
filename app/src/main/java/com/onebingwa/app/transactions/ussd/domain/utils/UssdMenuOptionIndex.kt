package com.onebingwa.app.transactions.ussd.domain.utils

object UssdMenuOptionIndex {
    val DELIMITERS: Set<Char> = setOf(':', '.', ')')

    fun find(screenText: String, labelRegex: Regex): String? {
        for (match in labelRegex.findAll(screenText)) {
            extractLeftOf(screenText, match.range.first)?.let { return it }
        }
        return null
    }

    fun extractLeftOf(screenText: String, labelStart: Int): String? {
        if (labelStart <= 0 || labelStart > screenText.length) return null

        var i = labelStart - 1
        while (i >= 0 && screenText[i] !in DELIMITERS) i--
        if (i < 0) return null

        i--
        while (i >= 0 && screenText[i].isWhitespace()) i--
        if (i < 0) return null

        val end = i
        while (i >= 0 && !screenText[i].isWhitespace() && screenText[i] !in DELIMITERS) i--
        val token = screenText.substring(i + 1, end + 1)
        return token.takeIf { it.isNotEmpty() }
    }
}
