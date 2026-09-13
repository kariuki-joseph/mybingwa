package com.onebingwa.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.onebingwa.app.data.local.dao.AgentDao
import com.onebingwa.app.data.local.dao.PhonebookSyncLedgerDao
import com.onebingwa.app.data.local.dao.PrefsDao
import com.onebingwa.app.data.local.entity.AgentEntity
import com.onebingwa.app.data.local.entity.PhonebookSyncLedgerEntity
import com.onebingwa.app.data.local.entity.PrefEntity
import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotDao
import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotSessionDao
import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotEntity
import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotSessionEntity
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import com.onebingwa.app.offers.infrastructure.dao.OfferSettingDao
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.offers.infrastructure.entity.OfferEntity
import com.onebingwa.app.offers.infrastructure.entity.OfferSettingEntity
import com.onebingwa.app.offers.infrastructure.entity.OfferTransitionRuleEntity
import com.onebingwa.app.transactions.infrastructure.dao.TransactionDao
import com.onebingwa.app.transactions.infrastructure.dao.TransactionHistoryDao
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity

@Database(
    entities = [
        PhonebookSyncLedgerEntity::class,
        OfferEntity::class,
        TransactionEntity::class,
        TransactionHistoryEntity::class,
        PrefEntity::class,
        AgentEntity::class,
        OfferSettingEntity::class,
        EngageBotEntity::class,
        EngageBotSessionEntity::class,
        OfferTransitionRuleEntity::class
    ],
    version = 12,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun phonebookSyncLedgerDao(): PhonebookSyncLedgerDao
    abstract fun offerDao(): OfferDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionHistoryDao(): TransactionHistoryDao
    abstract fun prefDao(): PrefsDao
    abstract fun agentDao(): AgentDao
    abstract fun offerSettingDao(): OfferSettingDao
    abstract fun engageBotDao(): EngageBotDao
    abstract fun engageBotSessionDao(): EngageBotSessionDao
    abstract fun offerTransitionRuleDao(): OfferTransitionRuleDao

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
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
