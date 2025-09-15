package com.example.bingwahybrid.data.local.database.migrations

import androidx.room.DeleteColumn
import androidx.room.migration.AutoMigrationSpec

@DeleteColumn.Entries(
    DeleteColumn(tableName = "offers", columnName = "isSiteLinked")
)
class MIGRATION_14_15 : AutoMigrationSpec