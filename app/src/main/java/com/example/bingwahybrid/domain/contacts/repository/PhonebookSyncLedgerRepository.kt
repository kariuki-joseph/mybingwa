package com.example.bingwahybrid.domain.contacts.repository

/**
 * `phonebook_sync_ledger`: primary key column `syncKey`, plus `contentHash` and `lastSyncedAt`.
 *
 * Canonical `syncKey` is E.164 when the device provides it, otherwise national format.
 * [getContentHash] and [upsert] may use [alternateSyncKey] when it differs from [syncKey]
 * so one logical contact does not leave two rows.
 */
interface PhonebookSyncLedgerRepository {

    /** Reads `contentHash` for [syncKey], then for [alternateSyncKey] if non-null and different. */
    suspend fun getContentHash(syncKey: String, alternateSyncKey: String?): String?

    suspend fun upsert(
        syncKey: String,
        contentHash: String,
        lastSyncedAtMillis: Long,
        /** Deletes the row with this `syncKey` after upsert when non-null and not equal to [syncKey]. */
        deleteAlternateSyncKeyIfPresent: String?,
    )

    suspend fun clearAll()
}
