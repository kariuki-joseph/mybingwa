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
class GetSubscriptionPackageUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetSubscriptionPackageUseCase

    @Test
    fun `returns subscription package by id`() = runTest {
        val id = UUID.randomUUID()
        val subscription = SubscriptionPackage(
            id = id,
            name = "Monthly",
            price = 500,
            description = "Unlimited",
            limit = 1000.0,
            type = SubscriptionType.LIMITED,
        )
        coEvery { TestFakes.subscriptionPackageRepository.getSubscription(id) } returns subscription

        val result = useCase(id)

        assertEquals(subscription, result)
    }
}
