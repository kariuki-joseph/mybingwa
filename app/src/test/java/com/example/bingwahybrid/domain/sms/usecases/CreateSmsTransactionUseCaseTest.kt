package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class CreateSmsTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: CreateSmsTransactionUseCase

    @Test
    fun `creates scheduled transaction when offer is provided`() = runTest {
        val customer = CommonFixtures.customer()
        val offer = OfferFixtures.dataOffer()
        val sms = CommonFixtures.mpesaSms()
        coEvery { TestFakes.transactionRepository.getTransactionByMpesaCode(sms.mpesaCode) } returns null
        coEvery { TestFakes.transactionRepository.createTransaction(any()) } returns Unit
        coEvery { TestFakes.customerRepository.updateLastPurchaseTime(any(), any()) } returns Unit

        val transaction = useCase(customer, offer, sms)

        assertEquals(TransactionStatus.SCHEDULED, transaction.status)
        assertEquals(TransactionType.MPESA, transaction.type)
        assertEquals(offer.price, transaction.amount)
        coVerify(exactly = 1) { TestFakes.transactionRepository.createTransaction(any()) }
    }

    @Test
    fun `creates unmatched transaction when offer is null`() = runTest {
        val customer = CommonFixtures.customer()
        val sms = CommonFixtures.mpesaSms(amount = 150)
        coEvery { TestFakes.transactionRepository.getTransactionByMpesaCode(sms.mpesaCode) } returns null
        coEvery { TestFakes.transactionRepository.createTransaction(any()) } returns Unit
        coEvery { TestFakes.customerRepository.updateLastPurchaseTime(any(), any()) } returns Unit

        val transaction = useCase(customer, null, sms)

        assertEquals(TransactionStatus.UNMATCHED, transaction.status)
        assertEquals(150, transaction.amount)
    }

    @Test
    fun `rejects duplicate mpesa code`() = runTest {
        val customer = CommonFixtures.customer()
        val sms = CommonFixtures.mpesaSms()
        coEvery { TestFakes.transactionRepository.getTransactionByMpesaCode(sms.mpesaCode) } returns
            CommonFixtures.transaction(customer = customer)

        val result = runCatching { useCase(customer, OfferFixtures.dataOffer(), sms) }

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { TestFakes.transactionRepository.createTransaction(any()) }
    }
}
