package com.onebingwa.app.successpatterns.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuccessPatternConfigTest {

    @Test
    fun `offer-scoped pattern matches only that offer`() {
        val config = config(
            pattern("data-ok", "(?i)purchased", offerCodes = listOf("DATA")),
        )

        assertTrue(config.matches("You have purchased the bundle", "DATA"))
        assertTrue(config.matches("You have purchased the bundle", "data"))
        assertFalse(config.matches("You have purchased the bundle", "VOICE"))
    }

    @Test
    fun `other offer's scoped pattern does not classify this offer as success`() {
        val config = config(
            pattern("voice-ok", "(?i)transferred", offerCodes = listOf("VOICE")),
        )

        assertFalse(config.matches("You have transferred 10.00 KSH", "DATA"))
        assertTrue(config.matches("You have transferred 10.00 KSH", "VOICE"))
    }

    @Test
    fun `global pattern applies together with scoped patterns`() {
        val config = config(
            pattern("data-ok", "(?i)purchased", offerCodes = listOf("DATA"), priority = 1),
            pattern("global-ok", "(?i)kindly wait", priority = 10),
        )

        assertTrue(config.matches("You have purchased the bundle", "DATA"))
        assertTrue(config.matches("Kindly wait as we process your request", "DATA"))
        assertTrue(config.matches("Kindly wait as we process your request", "VOICE"))
        assertFalse(config.matches("You have purchased the bundle", "VOICE"))
    }

    @Test
    fun `blank or null offerCode uses globals only`() {
        val config = config(
            pattern("data-ok", "(?i)purchased", offerCodes = listOf("DATA")),
            pattern("global-ok", "(?i)kindly wait"),
        )

        assertFalse(config.matches("You have purchased the bundle", null))
        assertFalse(config.matches("You have purchased the bundle", ""))
        assertFalse(config.matches("You have purchased the bundle", "  "))
        assertTrue(config.matches("Kindly wait as we process your request", null))
        assertTrue(config.matches("Kindly wait as we process your request", ""))
    }

    @Test
    fun `disabled pattern is ignored`() {
        val config = config(
            pattern("data-ok", "(?i)purchased", offerCodes = listOf("DATA"), enabled = false),
            pattern("global-ok", "(?i)kindly wait", enabled = false),
        )

        assertFalse(config.matches("You have purchased the bundle", "DATA"))
        assertFalse(config.matches("Kindly wait as we process your request", "DATA"))
        assertFalse(config.matches("Kindly wait as we process your request", null))
    }

    @Test
    fun `invalid regex is skipped`() {
        // create() rejects invalid regex; reconstitute mirrors persisted/server payloads.
        val config = SuccessPatternConfig.reconstitute(
            version = 1,
            patterns = listOf(
                pattern("bad", "[unclosed", offerCodes = listOf("DATA")),
                pattern("ok", "(?i)purchased", offerCodes = listOf("DATA")),
            ),
        )

        assertTrue(config.matches("You have purchased the bundle", "DATA"))
        assertFalse(config.matches("[unclosed", "DATA"))
    }

    @Test
    fun `no matching pattern is unsuccessful without hardcoded fallback`() {
        val config = config(
            pattern("data-ok", "(?i)purchased", offerCodes = listOf("DATA")),
        )

        assertFalse(
            config.matches(
                "You have successfully purchased a bundle",
                "VOICE",
            ),
        )
        assertFalse(config.matches("unrelated failure message", "DATA"))
        assertFalse(config.matches("", "DATA"))
        assertFalse(config.matches("   ", "DATA"))
    }

    private fun config(vararg patterns: SuccessPattern): SuccessPatternConfig =
        SuccessPatternConfig.create(version = 1, patterns = patterns.toList())

    private fun pattern(
        id: String,
        regex: String,
        offerCodes: List<String> = emptyList(),
        enabled: Boolean = true,
        priority: Int = 0,
    ): SuccessPattern = SuccessPattern(
        id = id,
        regex = regex,
        enabled = enabled,
        priority = priority,
        offerCodes = offerCodes,
    )
}
