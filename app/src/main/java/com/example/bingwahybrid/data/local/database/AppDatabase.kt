package com.example.bingwahybrid.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.dao.AutoReplyDao
import com.example.bingwahybrid.data.local.dao.CommissionRateDao
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.local.dao.OfferDao
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.SiteLinkDao
import com.example.bingwahybrid.data.local.dao.SubscriptionDao
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.data.local.entity.AutoReplyEntity
import com.example.bingwahybrid.data.local.entity.CommissionRateEntity
import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.data.local.entity.OfferEntity
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.data.local.entity.SiteLinkEntity
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.domain.model.AutoReply

@Database(
    entities = [
        CustomerEntity::class,
        OfferEntity::class,
        TransactionEntity::class,
        PrefEntity::class,
        SubscriptionEntity::class,
        AgentEntity::class,
        CommissionRateEntity::class,
        AgentCommissionEntity::class,
        SiteLinkEntity::class,
        AutoReplyEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun offerDao(): OfferDao
    abstract fun transactionDao(): TransactionDao
    abstract fun prefDao(): PrefsDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun agentDao(): AgentDao
    abstract fun getCommissionRateDao(): CommissionRateDao
    abstract fun agentCommissionDao(): AgentCommissionDao
    abstract fun siteLinkDao(): SiteLinkDao
    abstract fun autoReplyDao(): AutoReplyDao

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