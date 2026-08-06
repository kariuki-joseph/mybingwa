package com.onebingwa.app.domain.usecase

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class RefreshCommissionRatesUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: RefreshCommissionRatesUseCase

    @Test
    fun `refreshes commission rates via repository`() = runTest {
        useCase()

        coVerify(exactly = 1) { TestFakes.commissionRateRepository.refreshCommissionRates() }
    }
}
