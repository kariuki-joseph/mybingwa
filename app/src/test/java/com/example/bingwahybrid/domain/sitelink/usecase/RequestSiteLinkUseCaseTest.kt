package com.example.bingwahybrid.domain.sitelink.usecase

import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class RequestSiteLinkUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: RequestSiteLinkUseCase

    @Test
    fun `creates site link via repository`() = runTest {
        useCase(
            siteName = "My Shop",
            accountNumber = "123456",
            accountType = SiteLinkAccountType.TILL,
            username = "shop-user",
        )

        coVerify(exactly = 1) {
            TestFakes.siteLinkRepository.createSiteLink(
                "My Shop",
                "123456",
                SiteLinkAccountType.TILL,
                "shop-user",
            )
        }
    }
}
