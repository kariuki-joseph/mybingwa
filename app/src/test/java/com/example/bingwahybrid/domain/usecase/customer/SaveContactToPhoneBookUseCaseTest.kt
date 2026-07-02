package com.example.bingwahybrid.domain.usecase.customer

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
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
