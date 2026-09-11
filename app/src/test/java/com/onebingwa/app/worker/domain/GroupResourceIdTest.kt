package com.onebingwa.app.worker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class GroupResourceIdTest {

    @Test
    fun `encodes group and catalog offer id`() {
        val offerId = UUID.fromString("9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5")
        assertEquals(
            "group-a/9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5",
            GroupResourceId.encode("group-a", offerId),
        )
    }

    @Test
    fun `local offers keep the bare catalog id`() {
        val offerId = UUID.fromString("9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5")
        assertEquals(offerId.toString(), GroupResourceId.encode("", offerId))
    }

    @Test
    fun `parses namespaced and legacy catalog keys`() {
        val offerId = UUID.fromString("9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5")
        val namespaced = GroupResourceId.parse("group-a/$offerId")!!
        assertEquals("group-a", namespaced.namespace)
        assertEquals(offerId, namespaced.offerId)
        assertTrue(namespaced.namespaced)

        val legacy = GroupResourceId.parse(offerId.toString())!!
        assertEquals("", legacy.namespace)
        assertEquals(offerId, legacy.offerId)
        assertFalse(legacy.namespaced)
        assertNull(GroupResourceId.parse("not-a-key"))
    }
}
