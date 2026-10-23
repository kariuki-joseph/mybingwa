package com.onebingwa.app.transactions.engine

import androidx.test.core.app.ApplicationProvider
import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.transactions.engine.validation.TransactionSequenceValidator
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], manifest = Config.NONE)
class DialUssdUseCaseOfferSuccessHistoryTest {

    private val ongoingTransactionsRepository = OngoingTransactionsRepositoryImpl()
    private val transactionRepository = mockk<TransactionRepository>(relaxed = true)
    private val updateTransactionUseCase = mockk<UpdateTransactionUseCase>(relaxed = true)
    private val credentials = com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore()
    private val transactionSequenceValidator = TransactionSequenceValidator(
        TransactionStatusTransitionPolicy(transactionRepository),
    )
    private val useCase = DialUssdUseCase(
        context = ApplicationProvider.getApplicationContext(),
        validators = setOf(transactionSequenceValidator),
        transactionRepository = transactionRepository,
        ongoingTransactionsRepository = ongoingTransactionsRepository,
        updateTransactionUseCase = updateTransactionUseCase,
        workerCredentials = credentials,
    )

    @Test
    fun `skips dialing when history already has success for same offer`() = runTest {
        credentials.save("cred", "test-ns", "Crew", listOf("run_ussd"))
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns true

        useCase(transaction)

        coVerify(exactly = 0) { transactionRepository.addLiveTransaction(any()) }
        coVerify(exactly = 1) { updateTransactionUseCase(any()) }
    }

    @Test
    fun `dials when history has success for a different offer`() = runTest {
        credentials.save("cred", "test-ns", "Crew", listOf("run_ussd"))
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns false

        useCase(transaction)

        coVerify(exactly = 1) { transactionRepository.addLiveTransaction(transaction) }
    }
}
