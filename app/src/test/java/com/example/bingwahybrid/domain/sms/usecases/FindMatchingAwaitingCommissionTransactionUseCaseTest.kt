package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class FindMatchingAwaitingCommissionTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: FindMatchingAwaitingCommissionTransactionUseCase

    @Test
    fun `returns null when no candidate phones are found`() = runTest {
        val result = useCase("Bundle delivered successfully")

        assertNull(result)
    }

    @Test
    fun `returns matching strict mode transaction`() = runTest {
        val customer = CommonFixtures.customer(phone = "0712345678")
        val offer = OfferFixtures.dataOffer().copy(
            strictMode = true,
            completionMessage = "@phone has received bundle",
        )
        val transaction = CommonFixtures.transaction(customer = customer, offer = offer)
        coEvery { TestFakes.customerRepository.getCustomerByPhoneOrNull("0712345678") } returns customer
        coEvery {
            TestFakes.transactionRepository.getStrictModeCandidateTransactions(customer, any())
        } returns listOf(transaction)

        val result = useCase("0712345678 has received bundle")

        assertEquals(transaction, result)
    }
}
