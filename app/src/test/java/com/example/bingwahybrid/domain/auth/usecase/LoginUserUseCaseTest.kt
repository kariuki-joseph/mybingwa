package com.example.bingwahybrid.domain.auth.usecase

import com.example.bingwahybrid.domain.enums.AppSetting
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
class LoginUserUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: LoginUserUseCase

    @Test
    fun `persists auth details and agent id on successful login`() = runTest {
        val authDetails = CommonFixtures.authDetails()
        coEvery { TestFakes.authRepository.loginUser("agent@test.com", "1234") } returns authDetails

        val result = useCase("agent@test.com", "1234")

        assertEquals(authDetails, result)
        coVerifyOrder {
            TestFakes.authRepository.loginUser("agent@test.com", "1234")
            TestFakes.authRepository.saveAgent(authDetails.agent)
            TestFakes.tokenRepository.saveAccessToken(authDetails.token)
            TestFakes.tokenRepository.saveRefreshToken(authDetails.refreshToken)
        }
        assertEquals(
            authDetails.agent.id.toString(),
            TestFakes.settingsRepository.getSetting(AppSetting.AGENT_ID),
        )
    }

    @Test
    fun `rethrows login failures`() = runTest {
        val error = RuntimeException("Invalid credentials")
        coEvery { TestFakes.authRepository.loginUser(any(), any()) } throws error

        val result = runCatching { useCase("agent@test.com", "wrong") }

        assertEquals(error, result.exceptionOrNull())
    }
}
