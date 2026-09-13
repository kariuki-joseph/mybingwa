package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.RescheduleInfo
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class RescheduleTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: RescheduleTransactionUseCase

    @Test
    fun `reschedules transaction`() = runTest {
        val original = CommonFixtures.transaction(status = TransactionStatus.FAILED)
        val newTime = System.currentTimeMillis() + 60_000
        val rescheduled = original.copy(
            status = TransactionStatus.RESCHEDULED,
            rescheduleInfo = RescheduleInfo(time = newTime),
            externalRetries = 1,
            internalRetries = 0,
            responseMessage = "Retry later",
        )
        coEvery { TestFakes.transactionRepository.getTransactionById(original.id) } returnsMany listOf(
            original,
            rescheduled,
        )
        coEvery {
            TestFakes.transactionRepository.updateTransactionFields(
                transactionId = original.id,
                status = TransactionStatus.RESCHEDULED,
                responseMessage = "Retry later",
                internalRetries = 0,
                externalRetries = 1,
            )
        } returns Unit
        coEvery {
            TestFakes.transactionRepository.updateRescheduleInfo(
                original.id,
                RescheduleInfo(time = newTime),
            )
        } returns Unit

        val result = useCase(original, newTime, reason = "Retry later")

        assertEquals(rescheduled, result)
        coVerify(exactly = 1) {
            TestFakes.transactionRepository.updateTransactionFields(
                transactionId = original.id,
                status = TransactionStatus.RESCHEDULED,
                responseMessage = "Retry later",
                internalRetries = 0,
                externalRetries = 1,
            )
        }
        coVerify(exactly = 1) {
            TestFakes.transactionRepository.updateRescheduleInfo(
                original.id,
                RescheduleInfo(time = newTime),
            )
        }
    }

    @Test
    fun `swaps offer when new offer is provided`() = runTest {
        val original = CommonFixtures.transaction()
        val newOffer = OfferFixtures.voiceOffer()
        val newTime = System.currentTimeMillis() + 30_000
        val rescheduled = original.copy(
            status = TransactionStatus.RESCHEDULED,
            offer = newOffer,
            rescheduleInfo = RescheduleInfo(time = newTime),
            externalRetries = 1,
            internalRetries = 0,
        )
        coEvery { TestFakes.transactionRepository.getTransactionById(original.id) } returnsMany listOf(
            original,
            rescheduled,
        )
        coEvery { TestFakes.transactionRepository.swapOffer(original.id, newOffer.id) } returns Unit
        coEvery {
            TestFakes.transactionRepository.updateTransactionFields(any(), any(), any(), any(), any())
        } returns Unit
        coEvery {
            TestFakes.transactionRepository.updateRescheduleInfo(any(), any())
        } returns Unit

        useCase(original, newTime, newOffer = newOffer)

        coVerify(exactly = 1) { TestFakes.transactionRepository.swapOffer(original.id, newOffer.id) }
    }

    @Test
    fun `skips reschedule when transaction is not persisted`() = runTest {
        val original = CommonFixtures.transaction(status = TransactionStatus.FAILED)
        val newTime = System.currentTimeMillis() + 60_000
        coEvery { TestFakes.transactionRepository.getTransactionById(original.id) } returns null

        val result = useCase(original, newTime, reason = "Retry later")

        assertEquals(original, result)
        coVerify(exactly = 0) {
            TestFakes.transactionRepository.updateRescheduleInfo(any(), any())
        }
        coVerify(exactly = 0) {
            TestFakes.transactionRepository.updateTransactionFields(any(), any(), any(), any(), any())
        }
    }
}
