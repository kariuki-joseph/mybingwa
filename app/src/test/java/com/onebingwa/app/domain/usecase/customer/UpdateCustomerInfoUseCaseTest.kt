package com.onebingwa.app.domain.usecase.customer

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class UpdateCustomerInfoUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: UpdateCustomerInfoUseCase

    @Test
    fun `updates customer with normalized name search key`() = runTest {
        val customer = CommonFixtures.customer(name = "Jane Marie")

        useCase(customer)

        coVerify(exactly = 1) {
            TestFakes.customerRepository.updateCustomerInfo(
                match { it.nameSearchKey == "jane marie" },
            )
        }
    }
}
