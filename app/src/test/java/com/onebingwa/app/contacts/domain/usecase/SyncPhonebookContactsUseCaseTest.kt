package com.onebingwa.app.contacts.domain.usecase

import com.onebingwa.app.contacts.domain.PhonebookSyncMode
import com.onebingwa.app.contacts.domain.repository.PhonebookSyncLedgerRepository
import com.onebingwa.app.domain.utils.phonebookContentHash
import com.onebingwa.app.domain.utils.phonebookLedgerSyncKey
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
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

        val result = useCase(PhonebookSyncMode.Full)

        assertTrue(result.isSuccess)
        val hash = phonebookContentHash(contact.formattedNationalPhone, contact.displayName)
        assertEquals(hash, ledgerRepository.getContentHash(syncKey, null))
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
        assertEquals(hash, ledgerRepository.getContentHash(syncKey, null))
    }
}
