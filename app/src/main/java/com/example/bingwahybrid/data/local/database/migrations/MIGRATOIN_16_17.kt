package com.example.bingwahybrid.data.local.database.migrations

import androidx.room.RenameColumn
import androidx.room.migration.AutoMigrationSpec


@RenameColumn(
    tableName = "transactions",
    fromColumnName = "retries",
    toColumnName = "internalRetries"
)
class MIGRATOIN_16_17 : AutoMigrationSpec