package com.onebingwa.app.successpatterns.domain.model

import java.util.regex.PatternSyntaxException

data class SuccessPattern(
    val id: String,
    val regex: String,
    val enabled: Boolean,
    val priority: Int,
    val offerCodes: List<String> = emptyList(),
) {
    private val compiledRegex: Regex? by lazy {
        try {
            Regex(regex)
        } catch (_: PatternSyntaxException) {
            null
        }
    }

    internal fun isGlobal(): Boolean = offerCodes.isEmpty()
    internal fun hasValidRegex(): Boolean = compiledRegex != null

    internal fun appliesTo(offerCode: String): Boolean {
        if (isGlobal()) return true
        val code = offerCode.trim()
        return code.isNotEmpty() && offerCodes.any { it.equals(code, ignoreCase = true) }
    }

    internal fun matches(response: String): Boolean =
        compiledRegex?.containsMatchIn(response) ?: false
}