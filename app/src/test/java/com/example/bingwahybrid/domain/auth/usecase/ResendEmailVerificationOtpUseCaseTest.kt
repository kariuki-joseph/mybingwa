package com.example.bingwahybrid.domain.auth.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ResendEmailVerificationOtpUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ResendEmailVerificationOtpUseCase

    @Test
    fun `sends otp for given email`() = runTest {
        useCase("agent@test.com")

        coVerify(exactly = 1) { TestFakes.authRepository.sendOtp("agent@test.com") }
    }
}
