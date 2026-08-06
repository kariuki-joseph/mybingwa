package com.onebingwa.app.domain.usecase

import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.model.AutoReply
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetAutoRepliesUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetAutoRepliesUseCase

    @Test
    fun `loads auto replies into state flow`() = runTest {
        val replies = listOf(
            AutoReply(title = "Success", message = "Done", type = AutoReplyType.SUCCESS, isActive = true),
        )
        coEvery { TestFakes.autoReplyRepository.getAutoReplies() } returns replies

        val flow = useCase()

        assertEquals(replies, flow.value)
        assertEquals(replies, useCase.autoReplies.value)
    }
}
