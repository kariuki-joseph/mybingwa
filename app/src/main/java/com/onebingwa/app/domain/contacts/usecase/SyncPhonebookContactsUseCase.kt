package com.onebingwa.app.domain.contacts.usecase

import com.onebingwa.app.domain.contacts.PhonebookSyncMode
import com.onebingwa.app.domain.contacts.repository.DeviceContactsRepository
import com.onebingwa.app.domain.contacts.repository.PhonebookSyncLedgerRepository
import com.onebingwa.app.domain.customers.enums.CustomerSource
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.utils.normalizeNameSearchKey
import com.onebingwa.app.domain.utils.phonebookContentHash
import com.onebingwa.app.domain.utils.phonebookLedgerSyncKey
import kotlinx.coroutines.yield
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncPhonebookContactsUseCase @Inject constructor(
    private val deviceContactsRepository: DeviceContactsRepository,
    private val ledgerRepository: PhonebookSyncLedgerRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
) {

    suspend operator fun invoke(mode: PhonebookSyncMode): Result<Unit> = runCatching {
        val contacts = deviceContactsRepository.readPhoneContacts()
        if (mode == PhonebookSyncMode.Full) {
            ledgerRepository.clearAll()
        }

        val toProcess = contacts.filter { contact ->
            val syncKey = phonebookLedgerSyncKey(contact.e164, contact.formattedNationalPhone)
            val alternateSyncKey =
                contact.formattedNationalPhone.takeIf { it != syncKey }
            val hash = phonebookContentHash(contact.formattedNationalPhone, contact.displayName)
            val previous = ledgerRepository.getContentHash(syncKey, alternateSyncKey)
            previous != hash
        }

        toProcess.chunked(CHUNK_SIZE).forEach { chunk ->
            chunk.forEach { contact ->
                val syncKey = phonebookLedgerSyncKey(contact.e164, contact.formattedNationalPhone)
                val alternateSyncKey =
                    contact.formattedNationalPhone.takeIf { it != syncKey }
                val hash = phonebookContentHash(contact.formattedNationalPhone, contact.displayName)
                val nameSearchKey = normalizeNameSearchKey(contact.displayName)
                getOrCreateCustomerUseCase(
                    phone = contact.formattedNationalPhone,
                    name = contact.displayName,
                    e164 = contact.e164,
                    contactLookupKey = contact.contactLookupKey,
                    nameSearchKey = nameSearchKey,
                    source = CustomerSource.PhonebookImport,
                )
                ledgerRepository.upsert(
                    syncKey = syncKey,
                    contentHash = hash,
                    lastSyncedAtMillis = System.currentTimeMillis(),
                    deleteAlternateSyncKeyIfPresent = alternateSyncKey,
                )
            }
            yield()
        }
    }

    companion object {
        private const val CHUNK_SIZE = 500
    }
}
