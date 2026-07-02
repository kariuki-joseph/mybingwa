package com.example.bingwahybrid.domain.auth.usecase

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class LogoutUserUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: LogoutUserUseCase

    @Before
    override fun setUpHilt() {
        super.setUpHilt()
        TestFakes.settingsRepository.set(AppSetting.AGENT_ID, "agent-id")
    }

    @Test
    fun `clears session state on logout`() = runTest {
        useCase()

        coVerify(exactly = 1) { TestFakes.authRepository.logoutUser() }
        coVerify(exactly = 1) { TestFakes.tokenRepository.clearAll() }
        assertEquals("", TestFakes.settingsRepository.getSetting(AppSetting.AGENT_ID))
    }

    @Test
    fun `rethrows logout failures`() = runTest {
        val error = RuntimeException("Logout failed")
        coEvery { TestFakes.authRepository.logoutUser() } throws error

        val result = runCatching { useCase() }

        assertEquals(error, result.exceptionOrNull())
    }
}
