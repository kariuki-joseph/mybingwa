package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionAggregateTest {

    @Test
    fun `create rejects negative amount and blank customer phone`() {
        val amountError = runCatching {
            Transaction.create(
                amount = -1,
                customer = TransactionParty.of("0712345678"),
                offer = OfferFixtures.dataOffer(),
            )
        }.exceptionOrNull()
        val phoneError = runCatching {
            Transaction.create(
                amount = 10,
                customer = TransactionParty(phone = " ", name = "x"),
                offer = null,
            )
        }.exceptionOrNull()

        assertTrue(amountError is IllegalArgumentException)
        assertEquals("Transaction amount must be non-negative", amountError?.message)
        assertTrue(phoneError is IllegalArgumentException)
        assertEquals("Transaction requires a customer phone", phoneError?.message)
    }

    @Test
    fun `canTransitionTo blocks non-success when prior offer success exists`() {
        val tx = CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)

        assertFalse(tx.canTransitionTo(TransactionStatus.PROCESSING, hadSuccessfulHistoryForOffer = true))
        assertTrue(tx.canTransitionTo(TransactionStatus.SUCCESS, hadSuccessfulHistoryForOffer = true))
        assertTrue(tx.canTransitionTo(TransactionStatus.PROCESSING, hadSuccessfulHistoryForOffer = false))
    }

    @Test
    fun `allowsTransition without offer always permits`() {
        assertTrue(
            Transaction.allowsTransition(
                offerPresent = false,
                targetStatus = TransactionStatus.FAILED,
                hadSuccessfulHistoryForOffer = true,
            ),
        )
    }

    @Test
    fun `shouldInvalidateAirtimeOnSuccess skips balance check and dry run`() {
        val till = CommonFixtures.transaction(
            status = TransactionStatus.SUCCESS,
            type = TransactionType.TILL,
        )
        val balance = CommonFixtures.transaction(
            status = TransactionStatus.SUCCESS,
            type = TransactionType.AIRTIME_BALANCE_CHECK,
        )

        assertTrue(till.shouldInvalidateAirtimeOnSuccess())
        assertFalse(balance.shouldInvalidateAirtimeOnSuccess())
        assertTrue(till.isAlreadySucceeded())
    }

    @Test
    fun `reconstitute loads imperfect stored transactions`() {
        val loaded = Transaction.reconstitute(
            amount = -9,
            customer = TransactionParty(phone = "", name = ""),
            offer = null,
            internalRetries = -1,
        )

        assertEquals(-9, loaded.amount)
        assertEquals("", loaded.customer.phone)
        assertEquals(-1, loaded.internalRetries)
    }
}
