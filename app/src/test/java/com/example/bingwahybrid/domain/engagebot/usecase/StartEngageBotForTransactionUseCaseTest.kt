package com.example.bingwahybrid.domain.engagebot.usecase

import com.example.bingwahybrid.domain.engagebot.model.EngageBot
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class StartEngageBotForTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: StartEngageBotForTransactionUseCase

    @Test
    fun `starts session when engage bot is active`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.engageBotRepository.getEngageBot() } returns EngageBot(isActive = true)

        val started = useCase(transaction)

        assertTrue(started)
        coVerify(exactly = 1) {
            TestFakes.engageBotSessionLifecycle.startSession(transaction.customer, transaction)
        }
    }

    @Test
    fun `returns false when engage bot is inactive`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.engageBotRepository.getEngageBot() } returns EngageBot(isActive = false)

        val started = useCase(transaction)

        assertFalse(started)
        coVerify(exactly = 0) { TestFakes.engageBotSessionLifecycle.startSession(any(), any()) }
    }

    @Test
    fun `startTopUpSession uses default engage message when blank`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.engageBotRepository.getEngageBot() } returns EngageBot(isActive = true)

        val started = useCase.startTopUpSession(transaction, engageMessage = "  ")

        assertTrue(started)
        coVerify(exactly = 1) {
            TestFakes.engageBotSessionLifecycle.startSession(
                customer = transaction.customer,
                transaction = transaction,
                engagedAmount = transaction.amount,
                engageMessage = EngageBotDefaults.TOP_UP_ENGAGE_MESSAGE,
                isTopUp = true,
            )
        }
    }
}
