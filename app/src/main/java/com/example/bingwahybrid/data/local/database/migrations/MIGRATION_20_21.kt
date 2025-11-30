package com.example.bingwahybrid.data.local.database.migrations

import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase

class MIGRATION_20_21: AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        super.onPostMigrate(db)
        db.execSQL("UPDATE offers SET numberOfRetries = 2 WHERE numberOfRetries = 0")
        db.execSQL("UPDATE offers SET retryIntervalMins = 1 WHERE retryIntervalMins = 0")
    }
}