package com.onebingwa.app.domain.usecase.customer

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class SaveContactToPhoneBookUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: SaveContactToPhoneBookUseCase

    @Test
    fun `returns early when auto save contacts is disabled`() = runTest {
        TestFakes.settingsRepository.set(AppSetting.AUTO_SAVE_CONTACTS, "false")

        useCase("0712345678")

        coVerify(exactly = 0) { TestFakes.customerRepository.getCustomerByPhone(any()) }
    }
}
