package com.onebingwa.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.onebingwa.app.data.engagebot.dao.EngageBotDao
import com.onebingwa.app.data.engagebot.dao.EngageBotSessionDao
import com.onebingwa.app.data.engagebot.entities.EngageBotEntity
import com.onebingwa.app.data.engagebot.entities.EngageBotSessionEntity
import com.onebingwa.app.data.local.converter.Converters
import com.onebingwa.app.data.local.dao.AccountHealthDao
import com.onebingwa.app.data.local.dao.AgentCommissionDao
import com.onebingwa.app.data.local.dao.AgentDao
import com.onebingwa.app.data.local.dao.AuthorizedSenderDao
import com.onebingwa.app.data.local.dao.AutoReplyDao
import com.onebingwa.app.data.local.dao.CommissionRateDao
import com.onebingwa.app.data.local.dao.CustomerDao
import com.onebingwa.app.data.local.dao.PhonebookSyncLedgerDao
import com.onebingwa.app.data.local.dao.PrefsDao
import com.onebingwa.app.data.local.dao.SiteLinkDao
import com.onebingwa.app.data.local.dao.SubscriptionPackageDao
import com.onebingwa.app.data.local.dao.SubscriptionPlanDao
import com.onebingwa.app.data.local.dao.TransactionDao
import com.onebingwa.app.data.local.dao.TransactionHistoryDao
import com.onebingwa.app.data.local.entity.AccountHealthEntity
import com.onebingwa.app.data.local.entity.AgentCommissionEntity
import com.onebingwa.app.data.local.entity.AgentEntity
import com.onebingwa.app.data.local.entity.AuthorizedSenderEntity
import com.onebingwa.app.data.local.entity.AutoReplyEntity
import com.onebingwa.app.data.local.entity.CommissionRateEntity
import com.onebingwa.app.data.local.entity.CustomerEntity
import com.onebingwa.app.data.local.entity.EnhancedAutoReplyEntity
import com.onebingwa.app.data.local.entity.PhonebookSyncLedgerEntity
import com.onebingwa.app.data.local.entity.PrefEntity
import com.onebingwa.app.data.local.entity.SiteLinkEntity
import com.onebingwa.app.data.local.entity.SubscriptionPackageEntity
import com.onebingwa.app.data.local.entity.SubscriptionPlanEntity
import com.onebingwa.app.data.local.entity.TransactionEntity
import com.onebingwa.app.data.local.entity.TransactionHistoryEntity
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import com.onebingwa.app.offers.infrastructure.dao.OfferSettingDao
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.offers.infrastructure.entity.OfferEntity
import com.onebingwa.app.offers.infrastructure.entity.OfferSettingEntity
import com.onebingwa.app.offers.infrastructure.entity.OfferTransitionRuleEntity
import com.onebingwa.app.data.statistics.dao.StatisticsDao
import com.onebingwa.app.data.statistics.entity.StatisticsEntity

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
    version = 3,
    exportSchema = true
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}