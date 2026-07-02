package com.example.bingwahybrid.domain.validation.usecase

import com.example.bingwahybrid.domain.utils.Responses
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ValidateStartupUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ValidateStartupUseCase

    @Test
    fun `throws when automatic time is disabled`() = runTest {
        TestFakes.deviceSettingsRepository.autoTimeEnabled = false

        val result = runCatching { useCase() }

        assertEquals(Responses.AUTOMATIC_TIME_DISABLED, result.exceptionOrNull()?.message)
    }

    @Test
    fun `validates access token when automatic time is enabled`() = runTest {
        TestFakes.deviceSettingsRepository.autoTimeEnabled = true
        coEvery { TestFakes.tokenRepository.validateAccessToken() } returns Unit

        useCase()

        coVerify(exactly = 1) { TestFakes.tokenRepository.validateAccessToken() }
    }
}
