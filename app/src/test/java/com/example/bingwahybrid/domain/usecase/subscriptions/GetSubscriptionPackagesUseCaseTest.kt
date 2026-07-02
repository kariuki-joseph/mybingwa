package com.example.bingwahybrid.domain.usecase.subscriptions

import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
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
