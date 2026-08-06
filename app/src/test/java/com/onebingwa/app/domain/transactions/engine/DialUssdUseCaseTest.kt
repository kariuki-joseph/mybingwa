package com.onebingwa.app.domain.transactions.engine

import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DialUssdUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DialUssdUseCase

    @Test
    fun `skips dialing when transaction already succeeded`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SUCCESS)

        useCase(transaction)

        coVerify(exactly = 0) { TestFakes.transactionRepository.addLiveTransaction(any()) }
    }
}
