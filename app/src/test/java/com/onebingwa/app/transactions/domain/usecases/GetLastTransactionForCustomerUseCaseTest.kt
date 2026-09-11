package com.onebingwa.app.transactions.domain.usecases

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
class GetLastTransactionForCustomerUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetLastTransactionForCustomerUseCase

    @Test
    fun `returns last transaction for customer`() = runTest {
        val customer = CommonFixtures.customer()
        val transaction = CommonFixtures.transaction(customer = customer)
        coEvery {
            TestFakes.transactionRepository.getLastTransactionForCustomerPhone(customer.phone)
        } returns transaction

        val result = useCase(customer.phone)

        assertEquals(transaction, result)
    }
}
