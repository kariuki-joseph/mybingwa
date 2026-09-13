package com.onebingwa.app.airtime.domain

import com.onebingwa.app.worker.domain.ClusterCapability
import com.onebingwa.app.worker.domain.GroupMemberships
import com.onebingwa.app.worker.domain.GroupSubscription
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AirtimeBalanceTest {

    @Test
    fun `reportable is zero and does not read storage without USSD`() {
        var read = false

        val balance = AirtimeBalance.reportable(messagesOnly()) {
            read = true
            "12.50"
        }

        assertEquals(0.0, balance.amount, 0.0)
        assertEquals("0.00", balance.formatted())
        assertFalse(read)
    }

    @Test
    fun `query does not invoke fetch without USSD`() = runTest {
        var fetched = false

        val balance = AirtimeBalance.query(GroupMemberships.empty()) {
            fetched = true
            "12.50"
        }

        assertEquals(0.0, balance.amount, 0.0)
        assertFalse(fetched)
    }

    @Test
    fun `reportable and query return the parsed amount when USSD is required`() = runTest {
        val memberships = ussdRequired()

        val reported = AirtimeBalance.reportable(memberships) { "Airtime 12.50" }
        val queried = AirtimeBalance.query(memberships) { "5.00" }

        assertEquals(12.5, reported.amount, 0.0)
        assertEquals(5.0, queried.amount, 0.0)
        assertEquals("5.00", queried.formatted())
    }

    @Test
    fun `create rejects a queried non-zero balance when USSD is not required`() {
        val error = runCatching {
            AirtimeBalance.create("12.50", messagesOnly())
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals(
            "AirtimeBalance cannot report a queried non-zero balance unless USSD dial is required",
            error?.message,
        )
    }

    @Test
    fun `create accepts zero without USSD and a measured amount when USSD is required`() {
        val zero = AirtimeBalance.create("0.00", GroupMemberships.empty())
        val measured = AirtimeBalance.create("8.25", ussdRequired())

        assertEquals(0.0, zero.amount, 0.0)
        assertEquals(8.25, measured.amount, 0.0)
    }

    @Test
    fun `reconstitute loads a stored non-zero amount without memberships`() {
        val stored = AirtimeBalance.reconstitute("12.50")

        assertEquals(12.5, stored.amount, 0.0)
        assertEquals("12.50", stored.formatted())
    }

    private fun messagesOnly(): GroupMemberships = GroupMemberships.reconstitute(
        listOf(
            GroupSubscription.reconstitute(
                namespace = "ns-sms",
                groupName = "Inbox",
                credential = "dk_sms",
                capabilities = listOf(ClusterCapability.SEND_MESSAGES),
            ),
        ),
    )

    private fun ussdRequired(): GroupMemberships = GroupMemberships.create(
        listOf(
            GroupSubscription.create(
                namespace = "ns-ussd",
                groupName = "Till",
                credential = "dk_ussd",
                capabilities = listOf(ClusterCapability.RUN_USSD),
            ),
        ),
    )
}
