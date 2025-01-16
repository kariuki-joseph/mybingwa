package com.example.bingwahybrid.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.dao.AutoReplyDao
import com.example.bingwahybrid.data.local.dao.CommissionRateDao
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.local.dao.OfferDao
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.SiteLinkDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPackageDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.data.local.entity.AutoReplyEntity
import com.example.bingwahybrid.data.local.entity.CommissionRateEntity
import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.data.local.entity.OfferEntity
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.data.local.entity.SiteLinkEntity
import com.example.bingwahybrid.data.local.entity.SubscriptionPackageEntity
import com.example.bingwahybrid.data.local.entity.SubscriptionPlanEntity
import com.example.bingwahybrid.data.local.entity.TransactionEntity

@Database(
    entities = [
        CustomerEntity::class,
        OfferEntity::class,
        TransactionEntity::class,
        PrefEntity::class,
        SubscriptionPackageEntity::class,
        AgentEntity::class,
        CommissionRateEntity::class,
        AgentCommissionEntity::class,
        SiteLinkEntity::class,
        AutoReplyEntity::class,
        SubscriptionPlanEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun offerDao(): OfferDao
    abstract fun transactionDao(): TransactionDao
    abstract fun prefDao(): PrefsDao
    abstract fun subscriptionPackageDao(): SubscriptionPackageDao
    abstract fun agentDao(): AgentDao
    abstract fun getCommissionRateDao(): CommissionRateDao
    abstract fun agentCommissionDao(): AgentCommissionDao
    abstract fun siteLinkDao(): SiteLinkDao
    abstract fun autoReplyDao(): AutoReplyDao
    abstract fun subscriptionPlanDao(): SubscriptionPlanDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE TransactionEntity ADD COLUMN retries INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}