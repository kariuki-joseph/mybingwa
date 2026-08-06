package com.onebingwa.app.domain.auth.usecase

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class RegisterUserUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: RegisterUserUseCase

    @Test
    fun `registers agent via auth repository`() = runTest {
        val agent = CommonFixtures.agent()

        useCase(agent)

        coVerify(exactly = 1) { TestFakes.authRepository.registerAgent(agent) }
    }
}
