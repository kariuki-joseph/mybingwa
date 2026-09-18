package com.onebingwa.app.successpatterns.infrastructure.mapper

import com.google.gson.Gson
import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SuccessPatternMappersTest {

    private val gson = Gson()

    @Test
    fun `reconstitutes aggregate from map-keyed stored json`() {
        val json = """
            {"version":4,"patterns":{"data-ok":{"id":"data-ok","regex":"(?i)purchased","enabled":true,"priority":1,"offerCodes":["DATA"]}}}
        """.trimIndent()

        val config = storedSuccessPatternConfigFromJson(gson, json)

        assertNotNull(config)
        assertEquals(4, config!!.version)
        assertTrue(config.matches("You have purchased the bundle", "DATA"))
        assertFalse(config.matches("You have purchased the bundle", "VOICE"))
    }

    @Test
    fun `reconstitutes aggregate from list stored json with offer_codes`() {
        val json = """
            {"version":2,"patterns":[{"id":"sms-ok","regex":"(?i)message sent","enabled":true,"priority":0,"offer_codes":["SMS"]}]}
        """.trimIndent()

        val config = storedSuccessPatternConfigFromJson(gson, json)

        assertNotNull(config)
        assertEquals(2, config!!.version)
        assertTrue(config.matches("Message sent successfully", "SMS"))
        assertFalse(config.matches("Message sent successfully", "DATA"))
    }

    @Test
    fun `round-trips whole aggregate through stored dto then reconstitutes`() {
        val original = SuccessPatternConfig.create(
            version = 5,
            patterns = listOf(
                SuccessPattern(
                    id = "data-ok",
                    regex = "(?i)purchased",
                    enabled = true,
                    priority = 1,
                    offerCodes = listOf("DATA"),
                ),
                SuccessPattern(
                    id = "global-ok",
                    regex = "(?i)kindly wait",
                    enabled = true,
                    priority = 10,
                ),
            ),
        )

        val json = gson.toJson(original.toStoredDto())
        val restored = storedSuccessPatternConfigFromJson(gson, json)

        assertNotNull(restored)
        assertEquals(5, restored!!.version)
        assertTrue(restored.matches("You have purchased the bundle", "DATA"))
        assertTrue(restored.matches("Kindly wait as we process your request", "VOICE"))
        assertFalse(restored.matches("You have purchased the bundle", "VOICE"))
    }

    @Test
    fun `uses map key as id when stored pattern omits id`() {
        val json = """
            {"version":1,"patterns":{"legacy":{"regex":"(?i)success","enabled":true,"priority":0}}}
        """.trimIndent()

        val config = storedSuccessPatternConfigFromJson(gson, json)

        assertNotNull(config)
        assertEquals("legacy", config!!.patterns().single().id)
        assertTrue(config.matches("Success", null))
    }
}
