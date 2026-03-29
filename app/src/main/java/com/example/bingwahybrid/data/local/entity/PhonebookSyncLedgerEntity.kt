package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** @param syncKey E.164 when available from the device; otherwise local 10-digit (0…). */
@Entity(tableName = "phonebook_sync_ledger")
data class PhonebookSyncLedgerEntity(
    @PrimaryKey val syncKey: String,
    val contentHash: String,
    val lastSyncedAt: Long,
)
