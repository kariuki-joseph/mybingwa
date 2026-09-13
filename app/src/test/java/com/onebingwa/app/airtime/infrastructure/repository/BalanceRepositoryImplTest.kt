package com.onebingwa.app.airtime.infrastructure.repository

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class BalanceRepositoryImplTest {

    @Test
    fun `refreshAirtimeBalance dials local SIM USSD without a logged-in agent`() = runTest {
        val fixture = fixture(this)

        val balance = fixture.repository.refreshAirtimeBalance()

        assertEquals("25.50", balance)
        coVerifyOrder {
            fixture.createTransaction(any())
            fixture.dialUssd(
                match { tx ->
                    tx.type == TransactionType.AIRTIME_BALANCE_CHECK &&
                        tx.offer?.ussdCode == "*144#" &&
                        tx.customer.phone == TransactionParty.DEVICE_PHONE
                },
                any(),
            )
        }
    }

    @Test
    fun `refreshAirtimeBalance persists before dial`() = runTest {
        val fixture = fixture(this)

        fixture.repository.refreshAirtimeBalance()

        coVerify(exactly = 1) {
            fixture.createTransaction(
                match { tx ->
                    tx.type == TransactionType.AIRTIME_BALANCE_CHECK &&
                        tx.offer?.ussdCode == "*144#"
                },
            )
        }
    }

    @Test
    fun `first refresh creates balance check transaction once`() = runTest {
        val fixture = fixture(this)

        fixture.repository.refreshAirtimeBalance()

        coVerify(exactly = 1) { fixture.createTransaction(any()) }
        coVerify(exactly = 0) { fixture.updateTransaction(any(), any()) }
    }

    @Test
    fun `second refresh updates same balance check id without creating another`() = runTest {
        val existingId = UUID.randomUUID()
        val existing = CommonFixtures.transaction(
            id = existingId,
            status = TransactionStatus.SUCCESS,
            type = TransactionType.AIRTIME_BALANCE_CHECK,
            customer = TransactionParty.DEVICE,
            amount = 0,
        )
        val fixture = fixture(this, existingBalanceCheck = existing)
        val updated = slot<Transaction>()
        coEvery { fixture.updateTransaction(capture(updated), any()) } just runs

        fixture.repository.refreshAirtimeBalance()

        coVerify(exactly = 0) { fixture.createTransaction(any()) }
        coVerify(exactly = 1) {
            fixture.updateTransaction(
                match { tx ->
                    tx.id == existingId &&
                        tx.status == TransactionStatus.SCHEDULED &&
                        tx.type == TransactionType.AIRTIME_BALANCE_CHECK &&
                        tx.offer?.ussdCode == "*144#"
                },
                persistResponse = false,
            )
        }
        coVerify {
            fixture.dialUssd(
                match { tx -> tx.id == existingId },
                any(),
            )
        }
        coVerify(exactly = 1) { fixture.ongoing.remove(existingId) }
        assertEquals(existingId, updated.captured.id)
    }

    @Test
    fun `refreshAirtimeBalance writes the SIM balance to local settings`() = runTest {
        val fixture = fixture(this)

        fixture.repository.refreshAirtimeBalance()

        assertEquals("25.50", fixture.settings.getSetting(AppSetting.STATS_AIRTIME_BALANCE))
        assertEquals("25.50", fixture.repository.getAirtimeBalance().value)
    }

    @Test
    fun `refreshAirtimeBalance surfaces USSD failure without treating it as logout`() = runTest {
        val fixture = fixture(this, outcome = false to "USSD timeout")

        val error = runCatching { fixture.repository.refreshAirtimeBalance() }.exceptionOrNull()

        assertTrue(error is Exception)
        assertTrue(error!!.message!!.contains("Failed to fetch balance"))
        assertEquals("false", fixture.settings.getSetting(AppSetting.STATS_AIRTIME_BALANCE))
    }

    private fun fixture(
        scope: TestScope,
        outcome: Pair<Boolean, String> = true to "Airtime Bal: 25.50KSH",
        existingBalanceCheck: Transaction? = null,
    ): Fixture {
        val settings = FakeSettingsRepository()
        val transactionRepository = mockk<TransactionRepository>()
        val ongoing = mockk<OngoingTransactionsRepository>(relaxed = true)
        val createTransaction = mockk<CreateTransactionUseCase>()
        val updateTransaction = mockk<UpdateTransactionUseCase>()
        val dialUssd = mockk<DialUssdUseCase>()
        val observeStatus = mockk<ObserveTransactionStatusUseCase>()

        coEvery {
            transactionRepository.getOldestTransactionByTypeAndCustomer(
                TransactionType.AIRTIME_BALANCE_CHECK,
                TransactionParty.DEVICE_PHONE,
            )
        } returns existingBalanceCheck
        every { observeStatus(any<UUID>()) } returns flowOf(outcome)
        coEvery { createTransaction(any()) } answers { firstArg<Transaction>() }
        coEvery { updateTransaction(any(), any()) } just runs
        coEvery { dialUssd(any(), any()) } just runs
        coEvery { dialUssd(any()) } just runs

        return Fixture(
            settings = settings,
            createTransaction = createTransaction,
            updateTransaction = updateTransaction,
            dialUssd = dialUssd,
            ongoing = ongoing,
            repository = BalanceRepositoryImpl(
                applicationScope = CoroutineScope(UnconfinedTestDispatcher(scope.testScheduler)),
                settingsRepository = settings,
                transactionRepository = transactionRepository,
                ongoingTransactionsRepository = ongoing,
                createTransactionUseCase = createTransaction,
                updateTransactionUseCase = updateTransaction,
                dialUssdUseCase = dialUssd,
                observeTransactionStatusUseCase = observeStatus,
            ),
        )
    }

    private class Fixture(
        val settings: FakeSettingsRepository,
        val createTransaction: CreateTransactionUseCase,
        val updateTransaction: UpdateTransactionUseCase,
        val dialUssd: DialUssdUseCase,
        val ongoing: OngoingTransactionsRepository,
        val repository: BalanceRepositoryImpl,
    )
}
