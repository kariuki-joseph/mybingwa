package com.onebingwa.app.successpatterns.domain.model

class SuccessPatternConfig private constructor(
    val version: Int,
    private val patternsById: Map<String, SuccessPattern>,
) {
    val patterns: List<SuccessPattern> = patternsById.values.toList()
    private val activePatterns: List<SuccessPattern> =
        patterns.filter { it.enabled }.sortedBy { it.priority }

    fun findByOfferCode(offerCode: String?): List<SuccessPattern> {
        val code = offerCode.orEmpty()
        return activePatterns.filter { it.appliesTo(code) }
    }

    fun matches(response: String, offerCode: String? = null): Boolean =
        response.isNotBlank() && findByOfferCode(offerCode).any { it.matches(response) }

    fun applicableTo(offerCodes: Collection<String>): SuccessPatternConfig {
        val allowed = offerCodes.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
        val kept = patterns.filter { pattern ->
            pattern.isGlobal() || pattern.offerCodes.any { it.trim().lowercase() in allowed }
        }
        return SuccessPatternConfig.reconstitute(version, kept)
    }

    companion object {
        fun create(version: Int, patterns: List<SuccessPattern>): SuccessPatternConfig {
            val unique = patterns.distinct()

            val duplicateIds = unique.groupBy { it.id }.filterValues { it.size > 1 }.keys
            require(duplicateIds.isEmpty()) { "Pattern IDs must be unique: $duplicateIds" }

            val invalidIds = unique.filterNot { it.hasValidRegex() }.map { it.id }
            require(invalidIds.isEmpty()) { "Patterns with invalid regex: $invalidIds" }

            return SuccessPatternConfig(version, unique.associateBy { it.id })
        }

        fun reconstitute(version: Int, patterns: List<SuccessPattern>): SuccessPatternConfig =
            SuccessPatternConfig(version, patterns.associateBy { it.id })
    }
}