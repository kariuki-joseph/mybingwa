package com.onebingwa.app.testutil.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.contacts.domain.repository.DeviceContactsRepository
import com.onebingwa.app.contacts.domain.repository.PhonebookSyncLedgerRepository
import com.onebingwa.app.contacts.infrastructure.PhonebookSyncLedgerRepositoryImpl
import com.onebingwa.app.contacts.infrastructure.di.ContactsBindsModule
import com.onebingwa.app.contacts.infrastructure.di.ContactsProvidesModule
import com.onebingwa.app.data.di.AppModule
import com.onebingwa.app.data.local.dao.PhonebookSyncLedgerDao
import com.onebingwa.app.data.local.database.AppDatabase
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import com.onebingwa.app.devices.domain.registry.repository.DeviceRepository
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.engagebot.domain.repository.EngageBotRepository
import com.onebingwa.app.engagebot.infrastructure.di.EngageBotModule
import com.onebingwa.app.offers.infrastructure.di.OffersModule
import com.onebingwa.app.ports.inbound.EngageBotSessionPort
import com.onebingwa.app.ports.inbound.OffersPort
import com.onebingwa.app.ports.outbound.OfferStorePort
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.subscriptions.domain.repository.SubscriptionRepository
import com.onebingwa.app.subscriptions.infrastructure.di.SubscriptionsModule
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.infrastructure.dao.TransactionDao
import com.onebingwa.app.transactions.infrastructure.dao.TransactionHistoryDao
import com.onebingwa.app.transactions.infrastructure.di.TransactionsModule
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [
        AppModule::class,
        SubscriptionsModule::class,
        OffersModule::class,
        TransactionsModule::class,
        EngageBotModule::class,
        ContactsBindsModule::class,
        ContactsProvidesModule::class,
        com.onebingwa.app.settings.infrastructure.di.SettingsModule::class,
    ],
)
object TestAppModule {

    @Provides
    @Singleton
    fun provideDatabase(app: Application): AppDatabase =
        Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .fallbackToDestructiveMigration()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) = Unit
            })
            .build()


    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideTransactionHistoryDao(db: AppDatabase): TransactionHistoryDao = db.transactionHistoryDao()
    @Provides fun providePhonebookSyncLedgerDao(db: AppDatabase): PhonebookSyncLedgerDao = db.phonebookSyncLedgerDao()

    @Provides @Singleton fun provideOngoingTransactionsRepository(): OngoingTransactionsRepository = TestFakes.ongoingTransactionsRepository
    @Provides @Singleton fun provideTransactionRepository(): TransactionRepository = TestFakes.transactionRepository
    @Provides @Singleton fun provideSettingsRepository(): SettingsRepository = TestFakes.settingsRepository
    @Provides @Singleton fun provideSubscriptionRepository(): SubscriptionRepository = TestFakes.subscriptionRepository
    @Provides @Singleton fun provideBalanceRepository(): BalanceRepository = TestFakes.balanceRepository
    @Provides @Singleton fun provideUssdStepsRepository(): UssdStepsRepository = TestFakes.ussdStepsRepository
    @Provides @Singleton fun provideAccessibilityRepository(): AccessibilityRepository = TestFakes.accessibilityRepository
    @Provides @Singleton fun provideDeviceRepository(): DeviceRepository = TestFakes.deviceRepository
    @Provides @Singleton fun provideCurrentDeviceRepository(): CurrentDeviceRepository = TestFakes.currentDeviceRepository
    @Provides @Singleton fun provideOfferStorePort(): OfferStorePort = TestFakes.offerRepository
    @Provides @Singleton fun provideOffersPort(): OffersPort = TestFakes.offersPort
    @Provides @Singleton fun provideEngageBotRepository(): EngageBotRepository = TestFakes.engageBotRepository
    @Provides @Singleton fun provideEngageBotSessionLifecycle(): EngageBotSessionLifecycle = TestFakes.engageBotSessionLifecycle
    @Provides @Singleton fun provideEngageBotSessionPort(): EngageBotSessionPort = TestFakes.engageBotSessionLifecycle
    @Provides @Singleton fun provideDeviceContactsRepository(): DeviceContactsRepository = TestFakes.deviceContactsRepository
    @Provides @Singleton fun providePhonebookSyncLedgerRepository(dao: PhonebookSyncLedgerDao): PhonebookSyncLedgerRepository =
        PhonebookSyncLedgerRepositoryImpl(dao)
}
