package com.example.bingwahybrid.domain.usecase.customer

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DeleteCustomerUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DeleteCustomerUseCase

    @Test
    fun `deletes customer transactions before deleting customer`() = runTest {
        val customer = CommonFixtures.customer()

        useCase(customer)

        coVerifyOrder {
            TestFakes.transactionRepository.deleteTransactionsForCustomer(customer)
            TestFakes.customerRepository.deleteCustomer(customer)
        }
    }

    @Test
    fun `rethrows delete failures`() = runTest {
        val customer = CommonFixtures.customer()
        val error = RuntimeException("Delete failed")
        coEvery { TestFakes.transactionRepository.deleteTransactionsForCustomer(any()) } throws error

        val result = runCatching { useCase(customer) }

        assertEquals(error, result.exceptionOrNull())
    }
}
