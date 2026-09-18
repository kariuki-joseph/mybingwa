package com.onebingwa.app.successpatterns.domain.model


class SuccessPatternConfig private constructor(
    val version: Int,
    private val patterns: Map<String, SuccessPattern>,
) {
    companion object {
        fun create(version: Int, patterns: List<SuccessPattern>): SuccessPatternConfig {
            require(patterns.map { it.id }.distinct().size == patterns.size) {
                "Pattern IDs must be unique"
            }

            return SuccessPatternConfig(
                version = version,
                patterns = patterns.associateBy { it.id },
            )
        }

        fun reconstitute(
            version: Int,
            patterns: List<SuccessPattern>,
        ): SuccessPatternConfig = SuccessPatternConfig(
            version = version,
            patterns = patterns.associateBy { it.id },
        )
    }

    fun patterns(): List<SuccessPattern> = patterns.values.toList()

    /**
     * Enabled patterns that apply to [offerCode]: scoped patterns for that code, plus globals.
     * Patterns scoped to other offers are excluded. Blank [offerCode] uses globals only.
     */
    fun findByOfferCode(offerCode: String): List<SuccessPattern> =
        matchingPatterns(offerCode)

    fun matches(response: String, offerCode: String? = null): Boolean {
        if (response.isBlank()) return false
        return matchingPatterns(offerCode.orEmpty()).any { it.matches(response) }
    }

    private fun matchingPatterns(offerCode: String): List<SuccessPattern> =
        patterns.values
            .filter { it.isEnabled() }
            .filter { it.appliesTo(offerCode) }
            .sortedBy { it.priority }
}

data class SuccessPattern(
    val id: String,
    val regex: String,
    val enabled: Boolean,
    val priority: Int,
    val offerCodes: List<String> = emptyList(),
) {
    internal fun isEnabled(): Boolean = enabled

    internal fun isGlobal(): Boolean = offerCodes.isEmpty()

    internal fun appliesTo(offerCode: String): Boolean {
        if (isGlobal()) return true
        val code = offerCode.trim()
        if (code.isEmpty()) return false
        return offerCodes.any { it.equals(code, ignoreCase = true) }
    }

    internal fun matches(response: String): Boolean {
        val compiled = compiledRegex() ?: return false
        return compiled.containsMatchIn(response)
    }

    private fun compiledRegex(): Regex? {
        return try {
            val options = if (regex.contains("(?i)")) {
                setOf(RegexOption.IGNORE_CASE)
            } else {
                emptySet()
            }
            if (options.isEmpty()) Regex(regex) else Regex(regex, options)
        } catch (_: Exception) {
            null
        }
    }
}
