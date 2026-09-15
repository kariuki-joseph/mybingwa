package com.onebingwa.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.onebingwa.app.data.local.dao.PhonebookSyncLedgerDao
import com.onebingwa.app.data.local.entity.PhonebookSyncLedgerEntity
import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotDao
import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotSessionDao
import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotEntity
import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotSessionEntity
import com.onebingwa.app.transactions.infrastructure.dao.TransactionDao
import com.onebingwa.app.transactions.infrastructure.dao.TransactionHistoryDao
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity

@Database(
    entities = [
        PhonebookSyncLedgerEntity::class,
        TransactionEntity::class,
        TransactionHistoryEntity::class,
        EngageBotEntity::class,
        EngageBotSessionEntity::class,
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun phonebookSyncLedgerDao(): PhonebookSyncLedgerDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionHistoryDao(): TransactionHistoryDao
    abstract fun engageBotDao(): EngageBotDao
    abstract fun engageBotSessionDao(): EngageBotSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
