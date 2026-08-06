package com.onebingwa.app.domain.usecase

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ActivateSiteLinkUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ActivateSiteLinkUseCase

    @Test
    fun `activates site link when isActive is true`() = runTest {
        val siteLink = CommonFixtures.siteLink()

        useCase(siteLink, isActive = true)

        coVerify(exactly = 1) { TestFakes.siteLinkRepository.activateSiteLink(siteLink) }
        coVerify(exactly = 0) { TestFakes.siteLinkRepository.deactivateSiteLink(any()) }
    }

    @Test
    fun `deactivates site link when isActive is false`() = runTest {
        val siteLink = CommonFixtures.siteLink(isActive = true)

        useCase(siteLink, isActive = false)

        coVerify(exactly = 1) { TestFakes.siteLinkRepository.deactivateSiteLink(siteLink) }
        coVerify(exactly = 0) { TestFakes.siteLinkRepository.activateSiteLink(any()) }
    }
}
