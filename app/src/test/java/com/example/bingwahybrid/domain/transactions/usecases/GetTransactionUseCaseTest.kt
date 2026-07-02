package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.GetTransactionUseCase
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetTransactionUseCase

    @Test
    fun `returns transaction when found`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.transactionRepository.getTransactionById(transaction.id) } returns transaction

        val result = useCase(transaction.id)

        assertEquals(transaction, result)
    }

    @Test
    fun `throws when transaction is missing`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.transactionRepository.getTransactionById(transaction.id) } returns null

        val result = runCatching { useCase(transaction.id) }

        assertTrue(result.isFailure)
        assertEquals("No transaction with the given ID was found", result.exceptionOrNull()?.message)
    }
}
