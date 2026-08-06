package com.onebingwa.app.domain.sitelink.usecase

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetSiteLinkUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetSiteLinkUseCase

    @Test
    fun `returns site link from repository`() = runTest {
        val siteLink = CommonFixtures.siteLink()
        coEvery { TestFakes.siteLinkRepository.getMySiteLink() } returns siteLink

        val result = useCase()

        assertEquals(siteLink, result)
    }

    @Test
    fun `returns null when no site link exists`() = runTest {
        coEvery { TestFakes.siteLinkRepository.getMySiteLink() } returns null

        val result = useCase()

        assertEquals(null, result)
    }
}
