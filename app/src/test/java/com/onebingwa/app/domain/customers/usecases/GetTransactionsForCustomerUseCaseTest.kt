package com.onebingwa.app.domain.customers.usecases

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetTransactionsForCustomerUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetTransactionsForCustomerUseCase

    @Test
    fun `returns transactions for customer from repository`() = runTest {
        val customer = CommonFixtures.customer()
        val transactions = listOf(CommonFixtures.transaction(customer = customer))
        coEvery { TestFakes.transactionRepository.getTransactionsForCustomer(customer) } returns transactions

        val result = useCase(customer)

        assertEquals(transactions, result)
    }
}
