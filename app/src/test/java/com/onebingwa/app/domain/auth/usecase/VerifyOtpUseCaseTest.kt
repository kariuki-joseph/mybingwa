package com.onebingwa.app.domain.auth.usecase

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class VerifyOtpUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: VerifyOtpUseCase

    @Test
    fun `saves tokens and agent after otp verification`() = runTest {
        val token = CommonFixtures.authToken()
        val agent = CommonFixtures.agent()
        coEvery { TestFakes.authRepository.verifyOtp("123456") } returns token
        coEvery { TestFakes.authRepository.getMyProfile() } returns agent

        useCase("123456")

        coVerifyOrder {
            TestFakes.authRepository.verifyOtp("123456")
            TestFakes.tokenRepository.saveAccessToken(token.accessToken)
            TestFakes.tokenRepository.saveRefreshToken(token.refreshToken)
            TestFakes.authRepository.getMyProfile()
            TestFakes.authRepository.saveAgent(agent)
        }
        assertEquals(agent.id.toString(), TestFakes.settingsRepository.getSetting(AppSetting.AGENT_ID))
    }

    @Test
    fun `rethrows verification failures`() = runTest {
        val error = RuntimeException("Invalid OTP")
        coEvery { TestFakes.authRepository.verifyOtp(any()) } throws error

        val result = runCatching { useCase("000000") }

        assertEquals(error, result.exceptionOrNull())
    }
}
