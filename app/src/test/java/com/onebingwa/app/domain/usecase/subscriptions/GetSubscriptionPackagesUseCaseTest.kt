package com.onebingwa.app.domain.usecase.subscriptions

import com.onebingwa.app.domain.enums.SubscriptionType
import com.onebingwa.app.domain.model.SubscriptionPackage
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID
import javax.inject.Inject

@HiltAndroidTest
class GetSubscriptionPackagesUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetSubscriptionPackagesUseCase

    @Test
    fun `loads subscription packages into state flow`() = runTest {
        val packages = listOf(
            SubscriptionPackage(
                id = UUID.randomUUID(),
                name = "Weekly",
                price = 200,
                description = "Basic",
                limit = 500.0,
                type = SubscriptionType.UNLIMITED,
            ),
        )
        coEvery { TestFakes.subscriptionPackageRepository.getSubscriptions() } returns packages

        val flow = useCase()

        assertEquals(packages, flow.value)
        assertEquals(packages, useCase.subscriptions.value)
    }
}
