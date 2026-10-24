package com.onebingwa.app.offers.infrastructure.mapper

import com.google.gson.Gson
import com.onebingwa.app.worker.infrastructure.dto.ClusterOfferDto
import com.onebingwa.app.worker.infrastructure.dto.ClusterOffers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.util.UUID

class OfferMapperTest {

    private val clusterId = "9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5"
    private val offerId = "11111111-1111-4111-8111-111111111111"

    @Test
    fun `maps worker offer code into the domain model not the catalog id`() {
        val json = """
            {
              "offers": [
                {
                  "id": "$offerId",
                  "ussd_code": "*544#",
                  "code": "sms_gitft_11",
                  "steps": []
                }
              ]
            }
        """.trimIndent()

        val offer = Gson().fromJson(json, ClusterOffers::class.java)
            .offers
            .single()
            .toDomain(clusterId)

        assertEquals(UUID.fromString(offerId), offer.id)
        assertEquals("sms_gitft_11", offer.code)
        assertEquals(clusterId, offer.namespace)
        assertEquals("*544#", offer.ussdCode)
        assertNotEquals(offer.id.toString(), offer.code)
    }

    @Test
    fun `round-trips stored json with code for namespace lookup`() {
        val json = """
            {
              "id": "$offerId",
              "ussd_code": "*544#",
              "code": "sms_gitft_11",
              "steps": []
            }
        """.trimIndent()
        val offer = Gson().fromJson(json, ClusterOfferDto::class.java).toDomain(clusterId)
        val restored = offer.toStoredDto().toDomain()!!

        assertEquals("sms_gitft_11", restored.code)
        assertEquals(clusterId, restored.namespace)
        assertEquals(UUID.fromString(offerId), restored.id)
    }

    @Test
    fun `requires code instead of falling back to catalog id`() {
        val dto = ClusterOfferDto(
            id = offerId,
            ussdCode = "*544#",
            code = "  ",
        )
        try {
            dto.toDomain(clusterId)
            error("expected missing code to fail")
        } catch (e: IllegalArgumentException) {
            assertEquals("Offer code is required", e.message)
        }
    }
}
