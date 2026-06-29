package com.example.bingwahybrid.domain.sms.utils

import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits

object CompletionMessageMatcher {
    const val PHONE_PLACEHOLDER = "@phone"
    const val AMOUNT_PLACEHOLDER = "@amount"
    private const val PHONE_PATTERN = """\d{9,12}"""
    private const val AMOUNT_PATTERN = """Ksh\s*\.?\s*\d+(?:\.\d{1,2})?"""

    private val PLACEHOLDER_PATTERNS = mapOf(
        PHONE_PLACEHOLDER to PHONE_PATTERN,
        AMOUNT_PLACEHOLDER to AMOUNT_PATTERN,
    )

    private val CANDIDATE_PHONE_REGEX = Regex(PHONE_PATTERN)
    private val CANDIDATE_AMOUNT_REGEX = Regex(AMOUNT_PATTERN)
    private val PLACEHOLDER_REGEX = Regex(
        PLACEHOLDER_PATTERNS.keys.joinToString(separator = "|") { Regex.escape(it) },
    )

    fun hasPhonePlaceholder(template: String): Boolean = template.contains(PHONE_PLACEHOLDER)

    fun matches(message: String, template: String): Boolean =
        matchTemplate(message, template) != null
    
    fun extractCandidatePhones(message: String): List<String> =
        CANDIDATE_PHONE_REGEX.findAll(message)
            .map { formatPhoneToTenDigits(it.value) }
            .distinct()
            .toList()

    fun replacePhoneNumbersWithPlaceholder(text: String): String =
        CANDIDATE_PHONE_REGEX.replace(text, PHONE_PLACEHOLDER)

    fun replaceAmountsWithPlaceholder(text: String): String =
        CANDIDATE_AMOUNT_REGEX.replace(text, AMOUNT_PLACEHOLDER)

    fun applyAutoDetectPlaceholders(text: String): String =
        replaceAmountsWithPlaceholder(replacePhoneNumbersWithPlaceholder(text))

    private fun capture(placeholder: String, message: String, template: String): String? {
        val match = matchTemplate(message, template) ?: return null
        val groupIndex = captureGroupIndex(template, placeholder)
        if (groupIndex == 0) return null
        return match.groupValues.getOrNull(groupIndex)?.takeIf { it.isNotBlank() }
    }

    private fun matchTemplate(message: String, template: String): MatchResult? {
        if (template.isBlank() || !template.contains(PHONE_PLACEHOLDER)) return null
        return templateToRegex(template).find(message.trim())
    }

    private fun captureGroupIndex(template: String, placeholder: String): Int {
        placeholdersInTemplate(template).forEachIndexed { index, candidate ->
            if (candidate == placeholder) return index + 1
        }
        return 0
    }

    private fun placeholdersInTemplate(template: String): List<String> =
        PLACEHOLDER_REGEX.findAll(template).map { it.value }.toList()

    private fun templateToRegex(template: String): Regex {
        val pattern = buildString {
            append('^')
            var lastEnd = 0
            PLACEHOLDER_REGEX.findAll(template).forEach { match ->
                append(Regex.escape(template.substring(lastEnd, match.range.first)))
                append('(')
                append(PLACEHOLDER_PATTERNS.getValue(match.value))
                append(')')
                lastEnd = match.range.last + 1
            }
            append(Regex.escape(template.substring(lastEnd)))
            append('$')
        }
        return Regex(pattern, RegexOption.DOT_MATCHES_ALL)
    }
}
