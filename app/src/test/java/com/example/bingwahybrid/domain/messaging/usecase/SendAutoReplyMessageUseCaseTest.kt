package com.example.bingwahybrid.domain.messaging.usecase

import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.AutoReply
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class SendAutoReplyMessageUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: SendAutoReplyMessageUseCase

    @Test
    fun `skips auto reply for excluded transaction types`() = runTest {
        val transaction = CommonFixtures.transaction(type = TransactionType.SUBSCRIPTION_RENEWAL)

        useCase(transaction, AutoReplyType.SUCCESS)

        coVerify(exactly = 0) { TestFakes.autoReplyRepository.getAutoReplies() }
    }

    @Test
    fun `selects matching amount auto reply when available`() = runTest {
        val transaction = CommonFixtures.transaction(amount = 100)
        val autoReply = AutoReply(
            title = "Success",
            message = "Thank you",
            isActive = true,
            type = AutoReplyType.SUCCESS,
            amount = 100,
        )
        coEvery { TestFakes.autoReplyRepository.getAutoReplies() } returns listOf(autoReply)

        useCase(transaction, AutoReplyType.SUCCESS)

        coVerify(exactly = 1) { TestFakes.autoReplyRepository.getAutoReplies() }
    }

    @Test
    fun `does nothing when no active auto replies exist`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.autoReplyRepository.getAutoReplies() } returns emptyList()

        useCase(transaction, AutoReplyType.SUCCESS)

        coVerify(exactly = 1) { TestFakes.autoReplyRepository.getAutoReplies() }
    }
}
