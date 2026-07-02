package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DecrementCustomerBalanceUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DecrementCustomerBalanceUseCase

    @Test
    fun `decrements customer balance via repository`() = runTest {
        val customer = CommonFixtures.customer()

        useCase(customer, 50)

        coVerify(exactly = 1) { TestFakes.customerRepository.decrementAccountBalance(customer, 50) }
    }
}
