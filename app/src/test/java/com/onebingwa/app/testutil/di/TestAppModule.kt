package com.onebingwa.app.testutil.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.onebingwa.app.data.contacts.PhonebookSyncLedgerRepositoryImpl
import com.onebingwa.app.data.customers.di.CustomersModule
import com.onebingwa.app.data.transactions.di.TransactionsModule
import com.onebingwa.app.data.customers.repository.DatabaseCustomerNamePolicy
import com.onebingwa.app.data.di.AppModule
import com.onebingwa.app.data.di.ContactsBindsModule
import com.onebingwa.app.data.di.ContactsProvidesModule
import com.onebingwa.app.data.di.EngageBotModule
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
import com.onebingwa.app.data.local.database.AppDatabase
import com.onebingwa.app.data.local.database.DatabaseInitializer
import com.onebingwa.app.data.local.preferences.EncryptedPreferencesManager
import com.onebingwa.app.data.local.preferences.SharedPrefsManager
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import com.onebingwa.app.offers.infrastructure.dao.OfferSettingDao
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.offers.infrastructure.di.OffersModule
import com.onebingwa.app.data.subscriptions.repository.SubscriptionJsonSerializer
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.contacts.repository.DeviceContactsRepository
import com.onebingwa.app.domain.contacts.repository.PhonebookSyncLedgerRepository
import com.onebingwa.app.domain.customers.repository.CustomerNamePolicy
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.devices.repository.CurrentDeviceRepository
import com.onebingwa.app.domain.devices.repository.DeviceRepository
import com.onebingwa.app.domain.devices.repository.LinkedDevicesRepository
import com.onebingwa.app.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.domain.engagebot.repository.EngageBotRepository
import com.onebingwa.app.domain.features.repository.FeaturePassRepository
import com.onebingwa.app.domain.features.repository.FeatureRepository
import com.onebingwa.app.offers.domain.port.inbound.OffersPort
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.offers.domain.port.outbound.OfferTransitionRulePort
import com.onebingwa.app.domain.settings.repository.AccessibilityRepository
import com.onebingwa.app.domain.account.repository.AccountHealthRepository
import com.onebingwa.app.domain.statistics.repository.AgentCommissionRepository
import com.onebingwa.app.domain.settings.repository.AuthorizedSenderRepository
import com.onebingwa.app.domain.settings.repository.AutoReplyRepository
import com.onebingwa.app.domain.statistics.repository.BalanceRepository
import com.onebingwa.app.domain.statistics.repository.CommissionRateRepository
import com.onebingwa.app.domain.settings.repository.DeviceSettingsRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.statistics.repository.StatisticsRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionPackageRepository
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.sitelink.repository.SiteLinkRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionRepository
import com.onebingwa.app.domain.ussd.repository.UssdStepsRepository
import com.onebingwa.app.testutil.TestFakes
import com.google.gson.Gson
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
        OffersModule::class,
        CustomersModule::class,
        TransactionsModule::class,
        EngageBotModule::class,
        ContactsBindsModule::class,
        ContactsProvidesModule::class,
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
    fun provideDatabaseInitializer(
        settingsRepository: SettingsRepository,
    ): DatabaseInitializer = DatabaseInitializer(settingsRepository)

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideSharedPrefsManager(@ApplicationContext context: Context): SharedPrefsManager =
        SharedPrefsManager(context)

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideEncryptedPreferencesManager(@ApplicationContext context: Context): EncryptedPreferencesManager =
        EncryptedPreferencesManager(context)

    @Provides
    @Singleton
    fun provideSubscriptionJsonSerializer(): SubscriptionJsonSerializer = SubscriptionJsonSerializer()

    @Provides
    @javax.inject.Named("unusedSubscriptionDao")
    fun provideUnusedSubscriptionDao(): Any? = null

    @Provides fun provideOfferDao(db: AppDatabase): OfferDao = db.offerDao()
    @Provides fun provideOfferTransitionRuleDao(db: AppDatabase): OfferTransitionRuleDao = db.offerTransitionRuleDao()
    @Provides fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideTransactionHistoryDao(db: AppDatabase): TransactionHistoryDao = db.transactionHistoryDao()
    @Provides fun provideCustomerDao(db: AppDatabase): CustomerDao = db.customerDao()
    @Provides fun provideSettingDao(db: AppDatabase): PrefsDao = db.prefDao()
    @Provides fun provideSubscriptionDao(db: AppDatabase): SubscriptionPackageDao = db.subscriptionPackageDao()
    @Provides fun provideAgentDao(db: AppDatabase): AgentDao = db.agentDao()
    @Provides fun provideCommissionRateDao(db: AppDatabase): CommissionRateDao = db.getCommissionRateDao()
    @Provides fun provideAgentCommissionDao(db: AppDatabase): AgentCommissionDao = db.agentCommissionDao()
    @Provides fun provideSiteLinkDao(db: AppDatabase): SiteLinkDao = db.siteLinkDao()
    @Provides fun provideAutoReplyDao(db: AppDatabase): AutoReplyDao = db.autoReplyDao()
    @Provides fun provideSubscriptionPlanDao(db: AppDatabase): SubscriptionPlanDao = db.subscriptionPlanDao()
    @Provides fun provideAccountHealthDao(db: AppDatabase): AccountHealthDao = db.accountHealthDao()
    @Provides fun provideAuthorizedSenderDao(db: AppDatabase): AuthorizedSenderDao = db.authorizedSenderDao()
    @Provides fun provideOfferSettingDao(db: AppDatabase): OfferSettingDao = db.offerSettingDao()
    @Provides fun providePhonebookSyncLedgerDao(db: AppDatabase): PhonebookSyncLedgerDao = db.phonebookSyncLedgerDao()

    @Provides @Singleton fun provideOngoingTransactionsRepository(): OngoingTransactionsRepository = TestFakes.ongoingTransactionsRepository
    @Provides @Singleton fun provideTransactionRepository(): TransactionRepository = TestFakes.transactionRepository
    @Provides @Singleton fun provideSettingsRepository(): SettingsRepository = TestFakes.settingsRepository
    @Provides @Singleton fun provideSubscriptionPackageRepository(): SubscriptionPackageRepository = TestFakes.subscriptionPackageRepository
    @Provides @Singleton fun provideSubscriptionRepository(): SubscriptionRepository = TestFakes.subscriptionRepository
    @Provides @Singleton fun provideAuthRepository(): AuthRepository = TestFakes.authRepository
    @Provides @Singleton fun provideCommissionRateRepository(): CommissionRateRepository = TestFakes.commissionRateRepository
    @Provides @Singleton fun provideSiteLinkRepository(): SiteLinkRepository = TestFakes.siteLinkRepository
    @Provides @Singleton fun provideAgentCommissionRepository(): AgentCommissionRepository = TestFakes.agentCommissionRepository
    @Provides @Singleton fun provideAutoReplyRepository(): AutoReplyRepository = TestFakes.autoReplyRepository
    @Provides @Singleton fun provideBalanceRepository(): BalanceRepository = TestFakes.balanceRepository
    @Provides @Singleton fun provideStatisticsRepository(): StatisticsRepository = TestFakes.statisticsRepository
    @Provides @Singleton fun provideUssdStepsRepository(): UssdStepsRepository = TestFakes.ussdStepsRepository
    @Provides @Singleton fun provideAccessibilityRepository(): AccessibilityRepository = TestFakes.accessibilityRepository
    @Provides @Singleton fun provideAccountHealthRepository(): AccountHealthRepository = TestFakes.accountHealthRepository
    @Provides @Singleton fun provideDeviceSettingsRepository(): DeviceSettingsRepository = TestFakes.deviceSettingsRepository
    @Provides @Singleton fun provideAuthorizedSenderRepository(): AuthorizedSenderRepository = TestFakes.authorizedSenderRepository
    @Provides @Singleton fun provideDeviceRepository(): DeviceRepository = TestFakes.deviceRepository
    @Provides @Singleton fun provideCurrentDeviceRepository(): CurrentDeviceRepository = TestFakes.currentDeviceRepository
    @Provides @Singleton fun provideFeatureRepository(): FeatureRepository = TestFakes.featureRepository
    @Provides @Singleton fun provideFeaturePassRepository(): FeaturePassRepository = TestFakes.featurePassRepository
    @Provides @Singleton fun provideTokenRepository(): TokenRepository = TestFakes.tokenRepository
    @Provides @Singleton fun provideLinkedDevicesRepository(): LinkedDevicesRepository = TestFakes.linkedDevicesRepository
    @Provides @Singleton fun provideCustomerRepository(): CustomerRepository = TestFakes.customerRepository
    @Provides @Singleton fun provideCustomerNamePolicy(): CustomerNamePolicy = DatabaseCustomerNamePolicy()
    @Provides @Singleton fun provideOfferStorePort(): OfferStorePort = TestFakes.offerRepository
    @Provides @Singleton fun provideOffersPort(): OffersPort = TestFakes.offersPort
    @Provides @Singleton fun provideOfferVerificationPort(): OfferVerificationPort = TestFakes.offerVerificationRepository
    @Provides @Singleton fun provideOfferTransitionRulePort(): OfferTransitionRulePort = TestFakes.offerTransitionRuleRepository
    @Provides @Singleton fun provideEngageBotRepository(): EngageBotRepository = TestFakes.engageBotRepository
    @Provides @Singleton fun provideEngageBotSessionLifecycle(): EngageBotSessionLifecycle = TestFakes.engageBotSessionLifecycle
    @Provides @Singleton fun provideDeviceContactsRepository(): DeviceContactsRepository = TestFakes.deviceContactsRepository
    @Provides @Singleton fun providePhonebookSyncLedgerRepository(dao: PhonebookSyncLedgerDao): PhonebookSyncLedgerRepository =
        PhonebookSyncLedgerRepositoryImpl(dao)
}
