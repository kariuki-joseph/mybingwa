package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.GetLastTransactionForCustomerUseCase
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID
import javax.inject.Inject

@HiltAndroidTest
class GetLastTransactionForCustomerUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetLastTransactionForCustomerUseCase

    @Test
    fun `returns last transaction for customer`() = runTest {
        val customer = CommonFixtures.customer()
        val transaction = CommonFixtures.transaction(customer = customer)
        coEvery { TestFakes.transactionRepository.getLastTransactionForCustomer(customer) } returns transaction

        val result = useCase(customer)

        assertEquals(transaction, result)
    }
}
