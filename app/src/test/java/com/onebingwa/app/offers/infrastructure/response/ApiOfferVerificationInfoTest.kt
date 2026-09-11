package com.onebingwa.app.offers.infrastructure.response

import com.google.gson.Gson
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiOfferVerificationInfoTest {

    private val gson = Gson()

    private val stepsJson = """[{"type":"SELECT","pattern":"OK"}]"""

    @Test
    fun `deserializes namespace from group_id`() {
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

        assertEquals("ns-from-wire", dto.namespace)
        assertEquals("ns-from-wire", dto.toDomain().first.namespace)
        assertEquals("ns-from-wire", dto.toDomain().second.namespace)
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
    }
}
