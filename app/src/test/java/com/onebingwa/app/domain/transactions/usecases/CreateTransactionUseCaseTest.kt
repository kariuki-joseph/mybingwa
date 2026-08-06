package com.onebingwa.app.domain.transactions.usecases

import com.onebingwa.app.domain.transactions.usecases.CreateTransactionUseCase
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class CreateTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: CreateTransactionUseCase

    @Test
    fun `creates transaction and relays new event`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.transactionRepository.createTransaction(transaction) } returns Unit
        coEvery { TestFakes.customerRepository.updateLastPurchaseTime(any(), any()) } returns Unit

        val result = useCase(transaction)

        assertEquals(transaction, result)
        coVerify(exactly = 1) { TestFakes.transactionRepository.createTransaction(transaction) }
        coVerify(exactly = 1) { TestFakes.customerRepository.updateLastPurchaseTime(transaction.customer, any()) }
    }
}
