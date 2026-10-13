package com.onebingwa.app.successpatterns.application.service

import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassifyUssdSuccessHandlerTest {

    @Test
    fun `delegates classification to reconstituted aggregate`() {
        val config = SuccessPatternConfig.reconstitute(
            version = 3,
            patterns = listOf(
                SuccessPattern(
                    id = "data-ok",
                    regex = "(?i)purchased",
                    enabled = true,
                    priority = 1,
                    offerCodes = listOf("DATA"),
                ),
            ),
        )
        val handler = ClassifyUssdSuccessHandler(FakeSuccessPatternConfigRepository(config))

        assertTrue(handler.isSuccessful("You have purchased the bundle", "DATA"))
        assertFalse(handler.isSuccessful("You have purchased the bundle", "VOICE"))
        assertFalse(handler.isSuccessful("You have successfully purchased", "VOICE"))
    }

    @Test
    fun `missing config is unsuccessful`() {
        val handler = ClassifyUssdSuccessHandler(FakeSuccessPatternConfigRepository(null))

        assertFalse(handler.isSuccessful("You have successfully purchased", "DATA"))
        assertFalse(handler.isSuccessful("Kindly wait as we process your request", null))
    }

    @Test
    fun `blank response is unsuccessful without loading a match`() {
        val config = SuccessPatternConfig.reconstitute(
            version = 1,
            patterns = listOf(
                SuccessPattern(
                    id = "global-ok",
                    regex = ".*",
                    enabled = true,
                    priority = 0,
                ),
            ),
        )
        val handler = ClassifyUssdSuccessHandler(FakeSuccessPatternConfigRepository(config))

        assertFalse(handler.isSuccessful("", "DATA"))
        assertFalse(handler.isSuccessful("   ", "DATA"))
    }

    private class FakeSuccessPatternConfigRepository(
        private val config: SuccessPatternConfig?,
    ) : SuccessPatternConfigRepository {
        override fun get(): SuccessPatternConfig? = config
        override fun getEtag(): String? = null
        override fun save(config: SuccessPatternConfig, etag: String?) = error("unused")
        override fun clear() = error("unused")
    }
}
