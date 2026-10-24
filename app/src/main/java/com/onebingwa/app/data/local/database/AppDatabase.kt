package com.onebingwa.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.onebingwa.app.customers.infrastructure.dao.CustomerDao
import com.onebingwa.app.customers.infrastructure.entity.CustomerEntity
import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotDao
import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotSessionDao
import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotEntity
import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotSessionEntity
import com.onebingwa.app.outbox.infrastructure.dao.OutboxDao
import com.onebingwa.app.outbox.infrastructure.entity.OutboxEventEntity
import com.onebingwa.app.transactions.infrastructure.dao.TransactionDao
import com.onebingwa.app.transactions.infrastructure.dao.TransactionHistoryDao
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity


@Database(
    entities = [
        CustomerEntity::class,
        TransactionEntity::class,
        TransactionHistoryEntity::class,
        EngageBotEntity::class,
        EngageBotSessionEntity::class,
        OutboxEventEntity::class,
    ],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionHistoryDao(): TransactionHistoryDao
    abstract fun engageBotDao(): EngageBotDao
    abstract fun engageBotSessionDao(): EngageBotSessionDao
    abstract fun outboxDao(): OutboxDao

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
