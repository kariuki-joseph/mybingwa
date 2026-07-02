package com.example.bingwahybrid.domain.contacts.usecase

import com.example.bingwahybrid.domain.contacts.PhonebookSyncMode
import com.example.bingwahybrid.domain.contacts.repository.PhonebookSyncLedgerRepository
import com.example.bingwahybrid.domain.utils.phonebookContentHash
import com.example.bingwahybrid.domain.utils.phonebookLedgerSyncKey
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
class SyncPhonebookContactsUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: SyncPhonebookContactsUseCase

    @Inject
    lateinit var ledgerRepository: PhonebookSyncLedgerRepository

    @Test
    fun `full sync clears ledger before processing contacts`() = runTest {
        val contact = CommonFixtures.deviceContact()
        val syncKey = phonebookLedgerSyncKey(contact.e164, contact.formattedNationalPhone)
        ledgerRepository.upsert(syncKey, "stale-hash", System.currentTimeMillis(), null)

        coEvery { TestFakes.deviceContactsRepository.readPhoneContacts() } returns listOf(contact)
        coEvery { TestFakes.customerRepository.isCustomerRegistered(any()) } returns false
        coEvery { TestFakes.customerRepository.insertCustomer(any()) } returns Unit

        val result = useCase(PhonebookSyncMode.Full)

        assertTrue(result.isSuccess)
        val hash = phonebookContentHash(contact.formattedNationalPhone, contact.displayName)
        assertEquals(hash, ledgerRepository.getContentHash(syncKey, null))
        coVerify(atLeast = 1) { TestFakes.customerRepository.insertCustomer(any()) }
    }

    @Test
    fun `delta sync skips contacts with unchanged hash`() = runTest {
        val contact = CommonFixtures.deviceContact()
        val syncKey = phonebookLedgerSyncKey(contact.e164, contact.formattedNationalPhone)
        val hash = phonebookContentHash(contact.formattedNationalPhone, contact.displayName)
        ledgerRepository.upsert(syncKey, hash, System.currentTimeMillis(), null)

        coEvery { TestFakes.deviceContactsRepository.readPhoneContacts() } returns listOf(contact)

        val result = useCase(PhonebookSyncMode.Delta)

        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { TestFakes.customerRepository.insertCustomer(any()) }
    }
}
