package com.onebingwa.app.transactions.engine

import com.onebingwa.app.transactions.engine.DialUssdUseCase
import androidx.test.core.app.ApplicationProvider
import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.onebingwa.app.transactions.domain.model.DialInputsStore
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], manifest = Config.NONE)
class DialUssdUseCaseDuplicateTest {

    private val ongoingTransactionsRepository = OngoingTransactionsRepositoryImpl()
    private val transactionRepository = mockk<TransactionRepository>(relaxed = true)
    private val updateTransactionUseCase = mockk<UpdateTransactionUseCase>(relaxed = true)
    private val useCase = DialUssdUseCase(
        context = ApplicationProvider.getApplicationContext(),
        validators = emptySet(),
        transactionRepository = transactionRepository,
        ongoingTransactionsRepository = ongoingTransactionsRepository,
        updateTransactionUseCase = updateTransactionUseCase,
        workerCredentials = com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore(),
        dialInputsStore = DialInputsStore(),
    )

    @Test
    fun `second dial attempt for same id does not enqueue duplicate`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)
        assertTrue(ongoingTransactionsRepository.add(transaction))

        useCase(transaction)

        assertEquals(1, ongoingTransactionsRepository.snapshotQueued().size)
        coVerify(exactly = 0) { transactionRepository.addLiveTransaction(transaction) }
    }

    @Test
    fun `dial attempt while transaction is processing does not enqueue duplicate`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)
        ongoingTransactionsRepository.add(transaction)
        ongoingTransactionsRepository.pollNext()

        useCase(transaction)

        assertFalse(ongoingTransactionsRepository.snapshotQueued().any { it.id == transaction.id })
        assertTrue(ongoingTransactionsRepository.contains(transaction.id))
        coVerify(exactly = 0) { transactionRepository.addLiveTransaction(transaction) }
    }
}
