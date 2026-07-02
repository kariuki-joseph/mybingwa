package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetCustomerBalanceUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetCustomerBalanceUseCase

    @Test
    fun `returns account balance for customer`() = runTest {
        val customer = CommonFixtures.customer()
        val stored = customer.copy(accountBalance = 250)
        coEvery { TestFakes.customerRepository.getCustomerById(customer.id) } returns stored

        val balance = useCase(customer)

        assertEquals(250, balance)
    }
}
