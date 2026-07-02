package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.domain.customers.enums.CustomerSource
import com.example.bingwahybrid.domain.customers.exceptions.UnmaskNumberException
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetOrCreateCustomerUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetOrCreateCustomerUseCase

    @Test
    fun `creates new customer when phone is not registered`() = runTest {
        coEvery { TestFakes.customerRepository.isCustomerRegistered("0712345678") } returns false
        coEvery { TestFakes.customerRepository.insertCustomer(any()) } returns Unit

        val customer = useCase(phone = "0712345678", name = "Jane Doe")

        assertEquals("0712345678", customer.phone)
        assertEquals("Jane Doe", customer.name)
        coVerify(exactly = 1) { TestFakes.customerRepository.insertCustomer(any()) }
    }

    @Test
    fun `returns existing customer when phone is registered`() = runTest {
        val existing = CommonFixtures.customer()
        coEvery { TestFakes.customerRepository.isCustomerRegistered(existing.phone) } returns true
        coEvery { TestFakes.customerRepository.getCustomerByPhone(existing.phone) } returns existing

        val customer = useCase(phone = existing.phone, name = "Ignored")

        assertEquals(existing, customer)
        coVerify(exactly = 0) { TestFakes.customerRepository.insertCustomer(any()) }
    }

    @Test
    fun `throws when masked number cannot be resolved`() = runTest {
        coEvery {
            TestFakes.customerRepository.findMaskedCustomer(any(), any(), any())
        } returns null

        val result = runCatching {
            useCase(phone = "07******78", name = "Jane Doe")
        }

        assertTrue(result.exceptionOrNull() is UnmaskNumberException)
    }

    @Test
    fun `updates name for mpesa sender when search key changes`() = runTest {
        val existing = CommonFixtures.customer(name = "Old Name")
        coEvery { TestFakes.customerRepository.isCustomerRegistered(existing.phone) } returns true
        coEvery { TestFakes.customerRepository.getCustomerByPhone(existing.phone) } returns existing
        coEvery { TestFakes.customerRepository.updateCustomerInfo(any()) } returns Unit

        val customer = useCase(
            phone = existing.phone,
            name = "New Name",
            source = CustomerSource.MpesaTransaction,
        )

        assertEquals("New Name", customer.name)
        coVerify(exactly = 1) { TestFakes.customerRepository.updateCustomerInfo(any()) }
    }
}
