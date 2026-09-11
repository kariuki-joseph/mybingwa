package com.onebingwa.app.worker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupMembershipCodecTest {

    @Test
    fun `legacy single group_id payload loads as one membership`() {
        val json = """
            {
              "group_id": "group-legacy",
              "group_name": "Till desk",
              "credential": "dk_test_old",
              "capabilities": ["run_ussd"]
            }
        """.trimIndent()

        val memberships = GroupMembershipCodec.decode(json)

        assertEquals(1, memberships.size)
        assertEquals("group-legacy", memberships.single().groupId)
        assertEquals("Till desk", memberships.single().groupName)
        assertEquals("dk_test_old", memberships.single().credential)
        assertEquals(listOf("run_ussd"), memberships.single().capabilities)
    }

    @Test
    fun `legacy prefs keys load as one membership`() {
        val memberships = GroupMembershipCodec.fromLegacy(
            credential = "dk_test_old",
            clusterId = null,
            groupId = "worker-group-1",
            clusterName = null,
            groupName = "Inbox",
            capabilitiesCsv = "send_messages",
        )

        assertEquals(listOf("worker-group-1"), memberships.map { it.groupId })
        assertEquals("Inbox", memberships.single().groupName)
        assertEquals(listOf("send_messages"), memberships.single().capabilities)
    }

    @Test
    fun `device can persist two group partitions`() {
        val encoded = GroupMembershipCodec.encode(
            listOf(
                GroupSubscription(
                    groupId = "group-a",
                    groupName = "Till A",
                    credential = "dk_a",
                    description = "Front till",
                    offerIds = setOf("offer-a"),
                    lastSyncCursor = "cursor-a",
                ),
                GroupSubscription(
                    groupId = "group-b",
                    groupName = "Till B",
                    credential = "dk_b",
                    offerIds = setOf("offer-b"),
                ),
            ),
        )

        val decoded = GroupMembershipCodec.decode(encoded)
        assertEquals(listOf("group-a", "group-b"), decoded.map { it.groupId })
        assertEquals("Front till", decoded[0].description)
        assertEquals("", decoded[1].description)
        assertEquals(setOf("offer-a"), decoded[0].offerIds)
        assertEquals("cursor-a", decoded[0].lastSyncCursor)
        assertEquals(setOf("offer-b"), decoded[1].offerIds)
        assertTrue(decoded[1].lastSyncCursor == null)
    }

    @Test
    fun `legacy routing metadata is ignored`() {
        val json = """
            [{
              "groupId": "group-a",
              "groupName": "Till A",
              "credential": "dk_a",
              "routingAmounts": [5, 10],
              "offerSellPrices": [
                {
                  "groupId": "group-a",
                  "offerId": "11111111-1111-4111-8111-111111111111",
                  "sellAmounts": [6, 5]
                }
              ]
            }]
        """.trimIndent()

        val decoded = GroupMembershipCodec.decode(json)

        assertEquals("group-a", decoded.single().groupId)
        assertEquals("Till A", decoded.single().groupName)
        assertEquals("dk_a", decoded.single().credential)
    }
}
