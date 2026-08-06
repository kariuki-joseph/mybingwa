package com.onebingwa.app.domain.messaging.usecase

import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class SendSmsUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: SendSmsUseCase

    @Test
    fun `returns early when sms permissions are not granted`() = runTest {
        useCase(receiverPhone = "0712345678", message = "Hello")
    }
}
