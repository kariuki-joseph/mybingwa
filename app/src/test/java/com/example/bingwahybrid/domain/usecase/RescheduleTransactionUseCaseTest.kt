package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.concurrent.PriorityBlockingQueue
import javax.inject.Inject

@HiltAndroidTest
class RescheduleTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: RescheduleTransactionUseCase

    private val ongoingTransactions = mutableSetOf<java.util.UUID>()
    private val transactionQueue = PriorityBlockingQueue<com.example.bingwahybrid.domain.model.Transaction>()

    @Before
    override fun setUpHilt() {
        super.setUpHilt()
        every { TestFakes.transactionRepository.ongoingTransactions } returns ongoingTransactions
        every { TestFakes.transactionRepository.transactionQueue } returns transactionQueue
    }

    @Test
    fun `reschedules transaction and relays event`() = runTest {
        val original = CommonFixtures.transaction(status = TransactionStatus.FAILED)
        val newTime = System.currentTimeMillis() + 60_000
        val rescheduled = original.copy(
            status = TransactionStatus.RESCHEDULED,
            rescheduleInfo = RescheduleInfo(time = newTime),
            externalRetries = 1,
        )
        coEvery {
            TestFakes.transactionRepository.updateTransactionReschedule(
                transactionId = original.id,
                rescheduleInfo = RescheduleInfo(time = newTime),
                status = TransactionStatus.RESCHEDULED,
                responseMessage = "Retry later",
                internalRetries = 0,
                externalRetries = 1,
            )
        } returns rescheduled

        runCatching { useCase(original, newTime, reason = "Retry later") }

        coVerify(exactly = 1) {
            TestFakes.transactionRepository.updateTransactionReschedule(
                transactionId = original.id,
                rescheduleInfo = RescheduleInfo(time = newTime),
                status = TransactionStatus.RESCHEDULED,
                responseMessage = "Retry later",
                internalRetries = 0,
                externalRetries = 1,
            )
        }
    }

    @Test
    fun `swaps offer when new offer is provided`() = runTest {
        val original = CommonFixtures.transaction()
        val newOffer = OfferFixtures.voiceOffer()
        val newTime = System.currentTimeMillis() + 30_000
        coEvery { TestFakes.transactionRepository.swapOffer(original.id, newOffer.id) } returns Unit
        coEvery {
            TestFakes.transactionRepository.updateTransactionReschedule(any(), any(), any(), any(), any(), any())
        } returns original.copy(status = TransactionStatus.RESCHEDULED)

        runCatching { useCase(original, newTime, newOffer = newOffer) }

        coVerify(exactly = 1) { TestFakes.transactionRepository.swapOffer(original.id, newOffer.id) }
    }
}
