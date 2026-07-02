package com.example.bingwahybrid.domain.auth.usecase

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
class UpdateAgentUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: UpdateAgentUseCase

    @Test
    fun `updates remote agent then saves locally`() = runTest {
        val agent = CommonFixtures.agent()

        useCase(agent)

        coVerifyOrder {
            TestFakes.authRepository.updateAgentRemote(agent)
            TestFakes.authRepository.saveAgent(agent)
        }
    }

    @Test
    fun `rethrows remote update failures`() = runTest {
        val agent = CommonFixtures.agent()
        val error = RuntimeException("Update failed")
        coEvery { TestFakes.authRepository.updateAgentRemote(any()) } throws error

        val result = runCatching { useCase(agent) }

        assertEquals(error, result.exceptionOrNull())
        coVerify(exactly = 0) { TestFakes.authRepository.saveAgent(any()) }
    }
}
