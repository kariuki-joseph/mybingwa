package com.example.bingwahybrid.domain.sitelink.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class UpdateSiteLinkUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: UpdateSiteLinkUseCase

    @Test
    fun `updates site link via repository`() = runTest {
        val siteLink = CommonFixtures.siteLink()

        useCase(siteLink)

        coVerify(exactly = 1) { TestFakes.siteLinkRepository.updateSiteLink(siteLink) }
    }

    @Test
    fun `rethrows update failures`() = runTest {
        val siteLink = CommonFixtures.siteLink()
        val error = RuntimeException("Update failed")
        coEvery { TestFakes.siteLinkRepository.updateSiteLink(any()) } throws error

        val result = runCatching { useCase(siteLink) }

        assertEquals(error, result.exceptionOrNull())
    }
}
