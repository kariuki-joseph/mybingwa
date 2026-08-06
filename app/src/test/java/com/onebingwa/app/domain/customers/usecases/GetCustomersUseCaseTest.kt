package com.onebingwa.app.domain.customers.usecases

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
class GetCustomersUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetCustomersUseCase

    @Test
    fun `loads customers into state flow`() = runTest {
        val customers = listOf(CommonFixtures.customer(), CommonFixtures.customer(phone = "0798765432"))
        coEvery { TestFakes.customerRepository.getAllCustomers() } returns customers

        useCase()

        assertEquals(customers, useCase.customer.value)
    }
}
