package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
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
