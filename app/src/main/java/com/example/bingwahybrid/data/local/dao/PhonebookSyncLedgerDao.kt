package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.PhonebookSyncLedgerEntity

@Dao
interface PhonebookSyncLedgerDao {
    @Query("SELECT contentHash FROM phonebook_sync_ledger WHERE syncKey = :syncKey LIMIT 1")
    suspend fun getContentHash(syncKey: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: PhonebookSyncLedgerEntity)

    @Query("DELETE FROM phonebook_sync_ledger WHERE syncKey = :syncKey")
    suspend fun deleteBySyncKey(syncKey: String)

    @Query("DELETE FROM phonebook_sync_ledger")
    suspend fun clearAll()
}