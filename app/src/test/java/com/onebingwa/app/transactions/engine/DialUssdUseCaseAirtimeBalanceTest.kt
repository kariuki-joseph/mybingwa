package com.onebingwa.app.transactions.engine

import androidx.test.core.app.ApplicationProvider
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferSettings
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], manifest = Config.NONE)
class DialUssdUseCaseAirtimeBalanceTest {

    private val ongoing = OngoingTransactionsRepositoryImpl()
    private val transactions = mockk<TransactionRepository>(relaxed = true)
    private val update = mockk<UpdateTransactionUseCase>(relaxed = true)
    private val credentials = FakeWorkerCredentialStore()

    private val useCase = DialUssdUseCase(
        context = ApplicationProvider.getApplicationContext(),
        validators = emptySet(),
        transactionRepository = transactions,
        ongoingTransactionsRepository = ongoing,
        updateTransactionUseCase = update,
        workerCredentials = credentials,
    )

    @Test
    fun `enqueues airtime balance check when a cluster membership can run ussd`() = runTest {
        credentials.save("cred", "cluster-a", "Crew", listOf("run_ussd"))
        val transaction = balanceCheck()

        useCase(transaction)

        assertEquals(1, ongoing.snapshotQueued().size)
        assertEquals(transaction.id, ongoing.snapshotQueued().single().id)
        coVerify(exactly = 1) { transactions.addLiveTransaction(transaction) }
    }

    @Test
    fun `rejects airtime balance check when no membership can run ussd`() = runTest {
        credentials.save("cred", "cluster-a", "Crew", listOf("send_messages"))
        val transaction = balanceCheck()

        val error = runCatching { useCase(transaction) }.exceptionOrNull()

        assertTrue(error is Exception)
        assertEquals(0, ongoing.snapshotQueued().size)
        coVerify(exactly = 0) { transactions.addLiveTransaction(any()) }
    }

    @Test
    fun `skips ordinary namespace dial when membership is missing`() = runTest {
        credentials.save("cred", "cluster-a", "Crew", listOf("run_ussd"))
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            namespace = "other-ns",
        )

        useCase(transaction)

        assertEquals(0, ongoing.snapshotQueued().size)
    }

    private fun balanceCheck(): Transaction {
        val offer = Offer.create(
            id = UUID.randomUUID(),
            namespace = "system",
            ussdCode = "*144#",
            code = "bal",
            settings = OfferSettings.EMPTY,
        )
        return Transaction.create(
            namespace = "system",
            offer = offer,
            type = TransactionType.AIRTIME_BALANCE_CHECK,
        )
    }
}
