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
            version: Int, successPatterns: List<SuccessPattern>
        ): SuccessPatternConfig = SuccessPatternConfig(
            version = version,
            patterns = successPatterns.associateBy { it.id },
        )
    }

    fun patterns(): List<SuccessPattern> = patterns.values.toList()

    fun findByOfferCode(offerCode: String): List<SuccessPattern> =
        patterns.values
            .filter { it.isEnabled() }
            .filter { it.matchesOfferCode(offerCode) }


}

data class SuccessPattern(
    val id: String,
    val regex: String,
    val enabled: Boolean,
    val priority: Int,
    val offerCodes: List<String> = emptyList(),
) {
    fun isEnabled(): Boolean = enabled

    fun matchesOfferCode(offerCode: String): Boolean =
        offerCodes.isEmpty() || offerCode.isEmpty() || offerCode in offerCodes
}