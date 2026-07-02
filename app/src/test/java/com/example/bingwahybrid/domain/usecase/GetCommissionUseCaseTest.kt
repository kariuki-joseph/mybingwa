package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetCommissionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetCommissionUseCase

    @Test
    fun `calculates rounded commission from rate`() = runTest {
        coEvery { TestFakes.commissionRateRepository.getCommissionRateForAmount(100) } returns 0.055

        val commission = useCase(100)

        assertEquals(6, commission)
    }

    @Test
    fun `returns zero commission when rate is zero`() = runTest {
        coEvery { TestFakes.commissionRateRepository.getCommissionRateForAmount(50) } returns 0.0

        val commission = useCase(50)

        assertEquals(0, commission)
    }
}
