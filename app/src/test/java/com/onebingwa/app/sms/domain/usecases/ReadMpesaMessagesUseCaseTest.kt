package com.onebingwa.app.sms.domain.usecases

import android.content.Context
import com.onebingwa.app.subscriptions.domain.usecase.SubscriptionIdFetcherUseCase
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ReadMpesaMessagesUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var context: Context

    @Inject
    lateinit var subscriptionIdFetcherUseCase: SubscriptionIdFetcherUseCase

    @Test
    fun `returns empty list when inbox cursor is unavailable`() {
        val useCase = ReadMpesaMessagesUseCase(context, subscriptionIdFetcherUseCase)

        val messages = useCase()

        assertTrue(messages.isEmpty())
    }
}
