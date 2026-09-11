package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.transactions.domain.usecases.GetTransactionsForPeriodUseCase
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
class GetTransactionsForPeriodUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetTransactionsForPeriodUseCase

    @Test
    fun `returns transactions between start and end time`() = runTest {
        val transactions = listOf(CommonFixtures.transaction())
        coEvery { TestFakes.transactionRepository.getTransactionsBetween(1000L, 2000L) } returns transactions

        val result = useCase(1000L, 2000L)

        assertEquals(transactions, result)
    }
}
