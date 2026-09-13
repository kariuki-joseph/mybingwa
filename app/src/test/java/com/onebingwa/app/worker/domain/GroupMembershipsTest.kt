package com.onebingwa.app.worker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupMembershipsTest {

    @Test
    fun `requiresUssdDial is false when memberships are empty`() {
        val memberships = GroupMemberships.reconstitute(emptyList())

        assertFalse(memberships.requiresUssdDial())
        assertFalse(memberships.mayQueryAirtime())
        assertTrue(memberships.canRunUssd())
        assertTrue(memberships.canSendMessages())
        assertEquals(emptyList<String>(), memberships.publishedCapabilities())
    }

    @Test
    fun `requiresUssdDial is false when only send_messages is joined`() {
        val memberships = GroupMemberships.reconstitute(
            listOf(subscription("ns-sms", listOf(ClusterCapability.SEND_MESSAGES))),
        )

        assertFalse(memberships.requiresUssdDial())
        assertFalse(memberships.canRunUssd())
        assertTrue(memberships.requiresSmsSend())
        assertTrue(memberships.canSendMessages())
        assertEquals(listOf(ClusterCapability.SEND_MESSAGES), memberships.publishedCapabilities())
    }

    @Test
    fun `requiresUssdDial is true when any joined group has run_ussd`() {
        val memberships = GroupMemberships.create(
            listOf(
                GroupSubscription.create(
                    namespace = "ns-sms",
                    groupName = "Inbox",
                    credential = "dk_sms",
                    capabilities = listOf(ClusterCapability.SEND_MESSAGES),
                ),
                GroupSubscription.create(
                    namespace = "ns-ussd",
                    groupName = "Till",
                    credential = "dk_ussd",
                    capabilities = listOf(ClusterCapability.RUN_USSD),
                ),
            ),
        )

        assertTrue(memberships.requiresUssdDial())
        assertTrue(memberships.canRunUssd())
        assertTrue(memberships.mayQueryAirtime())
        assertEquals(
            listOf(ClusterCapability.SEND_MESSAGES, ClusterCapability.RUN_USSD),
            memberships.publishedCapabilities(),
        )
    }

    @Test
    fun `create rejects a membership without identity`() {
        val invalid = GroupSubscription.reconstitute(
            namespace = "",
            groupName = "Till",
            credential = "",
        )

        val error = runCatching { GroupMemberships.create(listOf(invalid)) }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals("Group membership requires a namespace", error?.message)
    }

    @Test
    fun `create rejects blank capability tokens`() {
        val error = runCatching {
            GroupSubscription.create(
                namespace = "ns-a",
                groupName = "Till",
                credential = "dk_a",
                capabilities = listOf("run_ussd", "  "),
            )
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals("Capability tokens must not be blank", error?.message)
    }

    @Test
    fun `create rejects duplicate namespaces`() {
        val first = GroupSubscription.create("ns-a", "Till", "dk_a")
        val second = GroupSubscription.create("ns-a", "Inbox", "dk_b")

        val error = runCatching { GroupMemberships.create(listOf(first, second)) }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals("Duplicate group namespace: ns-a", error?.message)
    }

    @Test
    fun `reconstitute loads imperfect stored memberships`() {
        val stored = GroupSubscription.reconstitute(
            namespace = "legacy",
            groupName = "Till desk",
            credential = "",
            capabilities = listOf(" run_ussd ", "", "send_messages"),
        )
        val memberships = GroupMemberships.reconstitute(listOf(stored))

        assertTrue(memberships.requiresUssdDial())
        assertEquals("", stored.credential)
        assertEquals(
            listOf("run_ussd", "send_messages"),
            stored.serializedCapabilities(),
        )
    }

    @Test
    fun `enrollment create rejects blank identity while reconstitute still loads`() {
        val createError = runCatching {
            GroupEnrollment.create(
                namespace = "  ",
                clusterName = "Till",
                capabilities = listOf(ClusterCapability.RUN_USSD),
                deviceId = "otter-7k",
                deviceName = "Cedar",
                credential = "dk_a",
            )
        }.exceptionOrNull()
        val loaded = GroupEnrollment.reconstitute(
            namespace = "",
            clusterName = "Till",
            capabilities = listOf(" run_ussd ", ""),
            deviceId = "otter-7k",
            deviceName = "Cedar",
            credential = "",
        )

        assertTrue(createError is IllegalArgumentException)
        assertTrue(loaded.canDownloadOffers())
        assertEquals(listOf("run_ussd"), loaded.serializedCapabilities())
    }

    private fun subscription(namespace: String, capabilities: List<String>) =
        GroupSubscription.reconstitute(
            namespace = namespace,
            groupName = namespace,
            credential = "dk_$namespace",
            capabilities = capabilities,
        )
}
