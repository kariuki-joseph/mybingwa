package com.example.bingwahybrid.domain.sms.utils

import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits

object CompletionMessageMatcher {
    const val PHONE_PLACEHOLDER = "@phone"
    private val PHONE_PATTERN = """\d{9,12}"""
    private val CANDIDATE_PHONE_REGEX = Regex("""\d{9,12}""")

    fun hasPhonePlaceholder(template: String): Boolean =
        template.contains(PHONE_PLACEHOLDER)

    fun matches(message: String, template: String): Boolean {
        if (template.isBlank() || !template.contains(PHONE_PLACEHOLDER)) return false
        return templateToRegex(template).matches(message.trim())
    }

    fun extractPhone(message: String, template: String): String? {
        if (!matches(message, template)) return null
        val regex = templateToRegex(template)
        val match = regex.find(message.trim()) ?: return null
        val phoneGroupIndex = phoneCaptureGroupIndex(template)
        val digits = match.groupValues.getOrNull(phoneGroupIndex)?.takeIf { it.isNotBlank() }
            ?: return null
        return formatPhoneToTenDigits(digits)
    }

    fun extractCandidatePhones(message: String): List<String> {
        return CANDIDATE_PHONE_REGEX.findAll(message)
            .map { formatPhoneToTenDigits(it.value) }
            .distinct()
            .toList()
    }

    fun replacePhoneNumbersWithPlaceholder(text: String): String =
        CANDIDATE_PHONE_REGEX.replace(text, PHONE_PLACEHOLDER)

    private fun templateToRegex(template: String): Regex {
        val parts = template.split(PHONE_PLACEHOLDER)
        val pattern = buildString {
            append('^')
            parts.forEachIndexed { index, part ->
                append(Regex.escape(part))
                if (index < parts.lastIndex) {
                    append('(')
                    append(PHONE_PATTERN)
                    append(')')
                }
            }
            append('$')
        }
        return Regex(pattern, RegexOption.DOT_MATCHES_ALL)
    }

    private fun phoneCaptureGroupIndex(template: String): Int {
        val placeholderCount = template.split(PHONE_PLACEHOLDER).size - 1
        return placeholderCount.coerceAtLeast(1)
    }
}
