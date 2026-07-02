package com.example.bingwahybrid.domain.statistics.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class IncrementCustomerBalanceUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: IncrementCustomerBalanceUseCase

    @Test
    fun `increments customer balance via repository`() = runTest {
        val customer = CommonFixtures.customer()

        useCase(customer, 75)

        coVerify(exactly = 1) { TestFakes.customerRepository.incrementAccountBalance(customer, 75) }
    }
}
