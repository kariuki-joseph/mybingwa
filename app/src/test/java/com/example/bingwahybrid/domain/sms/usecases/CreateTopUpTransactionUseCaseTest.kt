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
class CreateTopUpTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: CreateTopUpTransactionUseCase

    @Test
    fun `creates successful top up linked to parent transaction`() = runTest {
        val parent = CommonFixtures.transaction()
        val sms = CommonFixtures.mpesaSms(mpesaCode = "TOP123", amount = 50)
        coEvery { TestFakes.transactionRepository.getTransactionByMpesaCode(sms.mpesaCode) } returns null
        coEvery { TestFakes.transactionRepository.createTransaction(any()) } returns Unit

        val topUp = useCase(parent, sms, matchedOffer = null)

        assertEquals(TransactionStatus.SUCCESS, topUp.status)
        assertEquals(TransactionType.TOP_UP, topUp.type)
        assertEquals(parent.id, topUp.parentTransactionId)
        assertEquals(parent.offer, topUp.offer)
        coVerify(exactly = 1) { TestFakes.transactionRepository.createTransaction(any()) }
    }

    @Test
    fun `rejects duplicate top up mpesa code`() = runTest {
        val parent = CommonFixtures.transaction()
        val sms = CommonFixtures.mpesaSms(mpesaCode = "DUP123")
        coEvery { TestFakes.transactionRepository.getTransactionByMpesaCode(sms.mpesaCode) } returns
            CommonFixtures.transaction()

        val result = runCatching { useCase(parent, sms, OfferFixtures.dataOffer()) }

        assertTrue(result.isFailure)
    }
}
