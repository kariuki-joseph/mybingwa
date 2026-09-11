package com.onebingwa.app.subscriptions.domain.usecase

import android.content.Context
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.sim.domain.AvailableSim
import com.onebingwa.app.sim.domain.SimCardService
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionIdFetcherUseCaseSimResolutionTest {

    private val context: Context = mockk(relaxed = true)
    private val settingsRepository = FakeSettingsRepository()

    @Test
    fun `uses preferred slot when that SIM is present`() = runTest {
        settingsRepository.set(AppSetting.DIAL_USSD_VIA_SIM_2, "true")
        val useCase = fetcher(
            AvailableSim(slot = 1, subscriptionId = 11, displayName = "SIM 1"),
            AvailableSim(slot = 2, subscriptionId = 22, displayName = "Work"),
        )

        assertEquals(22, useCase.getUssdSubscriptionId())
    }

    @Test
    fun `falls back to the only available SIM when preferred slot is empty`() = runTest {
        settingsRepository.set(AppSetting.DIAL_USSD_VIA_SIM_2, "false")
        val useCase = fetcher(
            AvailableSim(slot = 2, subscriptionId = 42, displayName = "Safaricom"),
        )

        assertEquals(42, useCase.getUssdSubscriptionId())
    }

    @Test
    fun `throws when no SIM cards are available`() = runTest {
        settingsRepository.set(AppSetting.DIAL_USSD_VIA_SIM_2, "false")
        val useCase = fetcher()

        val result = runCatching { useCase.getUssdSubscriptionId() }

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("No valid SIM card") == true)
    }

    @Test
    fun `getSubscriptionIdForSimSlot does not fall back to another slot`() {
        val useCase = fetcher(
            AvailableSim(slot = 2, subscriptionId = 42, displayName = "SIM 2"),
        )

        assertNull(useCase.getSubscriptionIdForSimSlot(1))
        assertEquals(42, useCase.getSubscriptionIdForSimSlot(2))
    }

    @Test
    fun `explicit preferred slot overrides settings`() = runTest {
        settingsRepository.set(AppSetting.DIAL_USSD_VIA_SIM_2, "true")
        val useCase = fetcher(
            AvailableSim(slot = 1, subscriptionId = 11, displayName = "SIM 1"),
            AvailableSim(slot = 2, subscriptionId = 22, displayName = "Work"),
        )

        assertEquals(11, useCase.getUssdSubscriptionId(preferredSlot = 1))
        assertEquals(22, useCase.getUssdSubscriptionId(preferredSlot = 2))
    }

    @Test
    fun `explicit preferred slot still falls back to the only available SIM`() = runTest {
        settingsRepository.set(AppSetting.DIAL_USSD_VIA_SIM_2, "false")
        val useCase = fetcher(
            AvailableSim(slot = 2, subscriptionId = 42, displayName = "Safaricom"),
        )

        assertEquals(42, useCase.getUssdSubscriptionId(preferredSlot = 1))
    }

    private fun fetcher(vararg sims: AvailableSim): SubscriptionIdFetcherUseCase {
        return SubscriptionIdFetcherUseCase(
            context,
            settingsRepository,
            FakeSimCardService(sims.toList()),
        )
    }

    private class FakeSimCardService(
        private val sims: List<AvailableSim>,
    ) : SimCardService {
        override fun getAvailableSims(): List<AvailableSim> = sims
    }
}
