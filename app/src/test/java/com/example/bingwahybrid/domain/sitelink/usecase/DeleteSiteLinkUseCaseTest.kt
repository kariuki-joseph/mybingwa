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
class DeleteSiteLinkUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DeleteSiteLinkUseCase

    @Test
    fun `deletes site link via repository`() = runTest {
        val siteLink = CommonFixtures.siteLink()

        useCase(siteLink)

        coVerify(exactly = 1) { TestFakes.siteLinkRepository.deleteSiteLink(siteLink) }
    }

    @Test
    fun `rethrows delete failures`() = runTest {
        val siteLink = CommonFixtures.siteLink()
        val error = RuntimeException("Delete failed")
        coEvery { TestFakes.siteLinkRepository.deleteSiteLink(any()) } throws error

        val result = runCatching { useCase(siteLink) }

        assertEquals(error, result.exceptionOrNull())
    }
}
