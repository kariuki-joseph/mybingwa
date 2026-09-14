package com.onebingwa.app.offers.infrastructure.response

import com.google.gson.Gson
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toLocalOffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApiOfferVerificationInfoTest {

    private val gson = Gson()

    private val stepsJson = """[{"type":"SELECT","pattern":"OK"}]"""

    @Test
    fun `does not map legacy group_id onto namespace`() {
        val dto = gson.fromJson(
            """
            {
              "id": "11111111-1111-4111-8111-111111111111",
              "group_id": "ns-from-wire",
              "name": "250MB",
              "ussd_code": "*544#",
              "type": "DATA",
              "price": 20,
              "code": "250mbs.544",
              "version": 1,
              "max_pagination": 5,
              "steps": $stepsJson
            }
            """.trimIndent(),
            ApiOfferVerificationInfo::class.java,
        )

        assertNull(dto.namespace)
    }

    @Test
    fun `deserializes namespace from namespace key`() {
        val dto = gson.fromJson(
            """
            {
              "id": "11111111-1111-4111-8111-111111111111",
              "namespace": "ns-preferred",
              "name": "250MB",
              "ussd_code": "*544#",
              "type": "DATA",
              "price": 20,
              "code": "250mbs.544",
              "version": 1,
              "max_pagination": 5,
              "steps": $stepsJson
            }
            """.trimIndent(),
            ApiOfferVerificationInfo::class.java,
        )

        assertEquals("ns-preferred", dto.namespace)
        assertEquals("ns-preferred", dto.toDomain().first.namespace)
        assertEquals("ns-preferred", dto.toDomain().second.namespace)
        assertEquals("", dto.toDomain().first.name)
        assertEquals(0, dto.toDomain().first.price)
        assertEquals("250mbs.544", dto.toDomain().second.code)
        assertEquals("*544#", dto.toDomain().first.ussdCode)
        val local = dto.toLocalOffer()
        assertEquals(java.util.UUID.fromString("11111111-1111-4111-8111-111111111111"), local.id)
        assertEquals("*544#", local.ussdCode)
        assertEquals(1, local.steps.size)
    }

    @Test
    fun `cluster_id wins over namespace for worker offers`() {
        val dto = gson.fromJson(
            """
            {
              "id": "11111111-1111-4111-8111-111111111111",
              "cluster_id": "cluster-from-wire",
              "offer_id": "11111111-1111-4111-8111-111111111111",
              "namespace": "ns-ignored",
              "name": "250MB",
              "ussd_code": "*544#",
              "type": "DATA",
              "price": 20,
              "code": "250mbs.544",
              "version": 1,
              "max_pagination": 5,
              "steps": $stepsJson
            }
            """.trimIndent(),
            ApiOfferVerificationInfo::class.java,
        )

        assertEquals("cluster-from-wire", dto.clusterId)
        assertEquals("cluster-from-wire", dto.toDomain("fallback").first.namespace)
    }
}
