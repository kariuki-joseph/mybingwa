package com.onebingwa.app.subscriptions.domain.usecase

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class SubscriptionIdFetcherUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: SubscriptionIdFetcherUseCase

    @Test
    fun `getSlotFromSubId returns negative one when no subscriptions exist`() {
        val slot = useCase.getSlotFromSubId(1)

        assertEquals(-1, slot)
    }

    @Test
    fun `getUssdSubscriptionId throws when sim slot has no subscription`() = runTest {
        TestFakes.settingsRepository.set(AppSetting.DIAL_USSD_VIA_SIM_2, "false")

        val result = runCatching { useCase.getUssdSubscriptionId() }

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("No valid SIM card") == true)
    }
}
