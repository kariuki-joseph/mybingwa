package com.example.bingwahybrid.domain.messaging.usecase

import com.example.bingwahybrid.testutil.UseCaseHiltTest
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
