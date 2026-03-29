package com.example.bingwahybrid.data.contacts

import com.example.bingwahybrid.data.local.dao.PhonebookSyncLedgerDao
import com.example.bingwahybrid.data.local.entity.PhonebookSyncLedgerEntity
import com.example.bingwahybrid.domain.contacts.repository.PhonebookSyncLedgerRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhonebookSyncLedgerRepositoryImpl @Inject constructor(
    private val dao: PhonebookSyncLedgerDao,
) : PhonebookSyncLedgerRepository {

    override suspend fun getContentHash(syncKey: String, alternateSyncKey: String?): String? {
        dao.getContentHash(syncKey)?.let { return it }
        if (alternateSyncKey != null && alternateSyncKey != syncKey) {
            return dao.getContentHash(alternateSyncKey)
        }
        return null
    }

    override suspend fun upsert(
        syncKey: String,
        contentHash: String,
        lastSyncedAtMillis: Long,
        deleteAlternateSyncKeyIfPresent: String?,
    ) {
        dao.upsert(
            PhonebookSyncLedgerEntity(
                syncKey = syncKey,
                contentHash = contentHash,
                lastSyncedAt = lastSyncedAtMillis,
            )
        )
        if (deleteAlternateSyncKeyIfPresent != null &&
            deleteAlternateSyncKeyIfPresent != syncKey
        ) {
            dao.deleteBySyncKey(deleteAlternateSyncKeyIfPresent)
        }
    }

    override suspend fun clearAll() {
        dao.clearAll()
    }
}
