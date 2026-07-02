package com.example.bingwahybrid.data.local.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.bingwahybrid.data.engagebot.dao.EngageBotDao
import com.example.bingwahybrid.data.engagebot.dao.EngageBotSessionDao
import com.example.bingwahybrid.data.engagebot.entities.EngageBotEntity
import com.example.bingwahybrid.data.engagebot.entities.EngageBotSessionEntity
import com.example.bingwahybrid.data.local.converter.Converters
import com.example.bingwahybrid.data.local.dao.AccountHealthDao
import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.dao.AuthorizedSenderDao
import com.example.bingwahybrid.data.local.dao.AutoReplyDao
import com.example.bingwahybrid.data.local.dao.CommissionRateDao
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.local.dao.PhonebookSyncLedgerDao
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.SiteLinkDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPackageDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.dao.TransactionHistoryDao
import com.example.bingwahybrid.data.local.database.migrations.MIGRATION_14_15
import com.example.bingwahybrid.data.local.database.migrations.MIGRATION_19_20
import com.example.bingwahybrid.data.local.database.migrations.MIGRATION_9_11
import com.example.bingwahybrid.data.local.database.migrations.MIGRATOIN_16_17
import com.example.bingwahybrid.data.local.entity.AccountHealthEntity
import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.data.local.entity.AuthorizedSenderEntity
import com.example.bingwahybrid.data.local.entity.AutoReplyEntity
import com.example.bingwahybrid.data.local.entity.CommissionRateEntity
import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.data.local.entity.EnhancedAutoReplyEntity
import com.example.bingwahybrid.data.local.entity.PhonebookSyncLedgerEntity
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.data.local.entity.SiteLinkEntity
import com.example.bingwahybrid.data.local.entity.SubscriptionPackageEntity
import com.example.bingwahybrid.data.local.entity.SubscriptionPlanEntity
import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.data.local.entity.TransactionHistoryEntity
import com.example.bingwahybrid.data.offers.dao.OfferDao
import com.example.bingwahybrid.data.offers.dao.OfferSettingDao
import com.example.bingwahybrid.data.offers.dao.OfferTransitionRuleDao
import com.example.bingwahybrid.data.offers.entity.OfferEntity
import com.example.bingwahybrid.data.offers.entity.OfferSettingEntity
import com.example.bingwahybrid.data.offers.entity.OfferTransitionRuleEntity
import com.example.bingwahybrid.data.statistics.dao.StatisticsDao
import com.example.bingwahybrid.data.statistics.entity.StatisticsEntity

@Database(
    entities = [
        CustomerEntity::class,
        PhonebookSyncLedgerEntity::class,
        OfferEntity::class,
        TransactionEntity::class,
        TransactionHistoryEntity::class,
        PrefEntity::class,
        SubscriptionPackageEntity::class,
        AgentEntity::class,
        CommissionRateEntity::class,
        AgentCommissionEntity::class,
        SiteLinkEntity::class,
        AutoReplyEntity::class,
        SubscriptionPlanEntity::class,
        StatisticsEntity::class,
        AccountHealthEntity::class,
        EnhancedAutoReplyEntity::class,
        AuthorizedSenderEntity::class,
        OfferSettingEntity::class,
        EngageBotEntity::class,
        EngageBotSessionEntity::class,
        OfferTransitionRuleEntity::class
    ],
    version = 32,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2), // StatisticsEntity
        AutoMigration(from = 2, to = 3), // Account Health
        AutoMigration(from = 3, to = 4), // Soft delete transactions
        AutoMigration(from = 4, to = 5), // Auto-save contacts
        AutoMigration(from = 5, to = 6), // Toggle Auto-Reschedule offers
        AutoMigration(from = 6, to = 7), // Toggle Auto-Reschedule offers(corrected)
        AutoMigration(from = 7, to = 8), // Add BlackList Customers
        AutoMigration(from = 8, to = 9), // Add Enhanced Auto Replies, Authorized Senders
        AutoMigration(
            from = 9,
            to = 11,
            spec = MIGRATION_9_11::class
        ),
        AutoMigration(from = 11, to = 12), // Add Offer Settings
        AutoMigration(from = 12, to = 13), // Add lastSynced to TransactionEntity
        AutoMigration(from = 13, to = 14), // Add username to SiteLinkEntity
        AutoMigration(
            from = 14,
            to = 15,
            spec = MIGRATION_14_15::class,
        ), // Add autoRetry and numberOfRetries to OfferEntity
        AutoMigration(
            from = 15,
            to = 16
        ), // Add AutoRetry connection problems directly to entity
        AutoMigration(
            from = 16,
            to = 17,
            spec = MIGRATOIN_16_17::class
        ),
        AutoMigration(
            from = 17,
            to = 18
        ), // make nullable number of auto-retries nullable in the entity
        AutoMigration(
            from = 18,
            to = 19
        ), // make most fields in OfferEntity nullable
        AutoMigration(
            from = 19,
            to = 20,
            spec = MIGRATION_19_20::class
        ), // fix: update defaults for offers
        AutoMigration(
            from = 20,
            to = 21,
        ), // set retry interval default to 1 min
        AutoMigration(
            from = 21,
            to = 22,
        ), // add isDirty field to OfferEntity
        AutoMigration(
            from = 22,
            to = 23,
        ), //  engage bot and engage bot session
        AutoMigration(
            from = 23,
            to = 24
        ), // added isVerified column to offers
        AutoMigration(
            from = 24,
            to = 25
        ), // Added strictMode per offer
        AutoMigration(
            from = 25,
            to = 26
        ), // Sync contacts with phoneBook
        AutoMigration(
            from = 26,
            to = 27
        ), // added OfferTransitionRules
        AutoMigration(
            from = 27,
            to = 28,
        ),
        AutoMigration(
            from = 28,
            to = 29,
        ), // added completionMessage per offer
        AutoMigration(
            from = 29,
            to = 30,
        ), // composite index on transactions (customerId, status, time)
        AutoMigration(
            from = 30,
            to = 31,
        ), // composite index on transaction_history (transactionId, offerId, status)
        AutoMigration(
            from = 31,
            to = 32
        ) // drop duplicate transactionId indexing on transaction_history
    ]
)

@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun phonebookSyncLedgerDao(): PhonebookSyncLedgerDao
    abstract fun offerDao(): OfferDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionHistoryDao(): TransactionHistoryDao
    abstract fun prefDao(): PrefsDao
    abstract fun subscriptionPackageDao(): SubscriptionPackageDao
    abstract fun agentDao(): AgentDao
    abstract fun getCommissionRateDao(): CommissionRateDao
    abstract fun agentCommissionDao(): AgentCommissionDao
    abstract fun siteLinkDao(): SiteLinkDao
    abstract fun autoReplyDao(): AutoReplyDao
    abstract fun subscriptionPlanDao(): SubscriptionPlanDao
    abstract fun statisticsDao(): StatisticsDao
    abstract fun accountHealthDao(): AccountHealthDao
    abstract fun authorizedSenderDao(): AuthorizedSenderDao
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
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}