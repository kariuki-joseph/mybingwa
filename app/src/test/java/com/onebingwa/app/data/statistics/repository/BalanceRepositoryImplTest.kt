package com.onebingwa.app.data.statistics.repository

import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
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
        coVerify(exactly = 1) {
            fixture.getOrCreateCustomer(
                "0000000000",
                "Device SIM",
                any(),
                any(),
                any(),
                any(),
            )
        }
        coVerify(exactly = 1) {
            fixture.dialUssd(
                match { tx ->
                    tx.type == TransactionType.AIRTIME_BALANCE_CHECK &&
                        tx.offer?.ussdCode == "*144#" &&
                        tx.customer.phone == "0000000000"
                },
                any(),
            )
        }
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
    ): Fixture {
        val settings = FakeSettingsRepository()
        val getOrCreateCustomer = mockk<GetOrCreateCustomerUseCase>()
        val dialUssd = mockk<DialUssdUseCase>()
        val observeStatus = mockk<ObserveTransactionStatusUseCase>()
        val customer = CommonFixtures.customer(phone = "0000000000", name = "Device SIM")

        coEvery {
            getOrCreateCustomer(any(), any(), any(), any(), any(), any())
        } returns customer
        every { observeStatus(any<UUID>()) } returns flowOf(outcome)
        coEvery { dialUssd(any(), any()) } just runs
        coEvery { dialUssd(any()) } just runs

        return Fixture(
            settings = settings,
            getOrCreateCustomer = getOrCreateCustomer,
            dialUssd = dialUssd,
            repository = BalanceRepositoryImpl(
                applicationScope = CoroutineScope(UnconfinedTestDispatcher(scope.testScheduler)),
                settingsRepository = settings,
                dialUssdUseCase = dialUssd,
                observeTransactionStatusUseCase = observeStatus,
                getOrCreateCustomerUseCase = getOrCreateCustomer,
            ),
        )
    }

    private class Fixture(
        val settings: FakeSettingsRepository,
        val getOrCreateCustomer: GetOrCreateCustomerUseCase,
        val dialUssd: DialUssdUseCase,
        val repository: BalanceRepositoryImpl,
    )
}
