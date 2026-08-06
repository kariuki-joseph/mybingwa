package com.onebingwa.app.domain.auth.usecase

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class LoginCoordinatorTest : UseCaseHiltTest() {

    @Inject
    lateinit var coordinator: LoginCoordinator

    @Test
    fun `delegates login to login use case`() = runTest {
        val authDetails = CommonFixtures.authDetails()
        coEvery { TestFakes.authRepository.loginUser(any(), any()) } returns authDetails

        coordinator("agent@test.com", "1234")

        coVerify(exactly = 1) { TestFakes.authRepository.loginUser(any(), any()) }
    }

    @Test
    fun `rethrows login failures`() = runTest {
        val error = RuntimeException("Login failed")
        coEvery { TestFakes.authRepository.loginUser(any(), any()) } throws error

        val result = runCatching { coordinator("agent@test.com", "wrong") }

        assertEquals(error, result.exceptionOrNull())
    }
}
