package com.onebingwa.app.domain.validation.usecase

import com.onebingwa.app.domain.utils.Responses
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    fun `does not require an agent access token`() = runTest {
        TestFakes.deviceSettingsRepository.autoTimeEnabled = true

        useCase()

        coVerify(exactly = 0) { TestFakes.tokenRepository.validateAccessToken() }
    }
}
