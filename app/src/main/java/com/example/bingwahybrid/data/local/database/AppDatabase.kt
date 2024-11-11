package com.example.bingwahybrid.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.dao.CommissionRateDao
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.local.dao.OfferDao
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.ScheduledTransactionDao
import com.example.bingwahybrid.data.local.dao.SubscriptionDao
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.data.local.entity.CommissionRateEntity
import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.data.local.entity.OfferEntity
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.data.local.entity.ScheduledTransactionEntity
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.data.local.entity.TransactionEntity

@Database(
    entities = [
        CustomerEntity::class,
        OfferEntity::class,
        TransactionEntity::class,
        PrefEntity::class,
        SubscriptionEntity::class,
        AgentEntity::class,
        ScheduledTransactionEntity::class,
        CommissionRateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun offerDao(): OfferDao
    abstract fun transactionDao(): TransactionDao
    abstract fun scheduledTransactionDao(): ScheduledTransactionDao
    abstract fun prefDao(): PrefsDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun agentDao(): AgentDao
    abstract fun getCommissionRateDao(): CommissionRateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}