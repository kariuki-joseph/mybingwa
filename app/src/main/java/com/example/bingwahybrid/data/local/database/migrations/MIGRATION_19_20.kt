package com.example.bingwahybrid.data.local.database.migrations

import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase

class MIGRATION_19_20: AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        super.onPostMigrate(db)
        db.execSQL("UPDATE offers SET autoRetryConnectionProblems = 1 WHERE autoRetryConnectionProblems = 0")
        db.execSQL("UPDATE offers SET autoRetry = 1 WHERE autoRetry = 0")
        db.execSQL("UPDATE offers SET numberOfRetries = 1 WHERE numberOfRetries = 0")
        db.execSQL("UPDATE offers SET retryIntervalMins = 2 WHERE retryIntervalMins = 0")
        db.execSQL("UPDATE offers SET ussdTimeoutMillis = 60000 WHERE ussdTimeoutMillis = 0")
    }
}