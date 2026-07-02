package com.example.bingwahybrid.testutil.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.bingwahybrid.data.contacts.PhonebookSyncLedgerRepositoryImpl
import com.example.bingwahybrid.data.customers.di.CustomersModule
import com.example.bingwahybrid.data.transactions.di.TransactionsModule
import com.example.bingwahybrid.data.customers.repository.DatabaseCustomerNamePolicy
import com.example.bingwahybrid.data.di.AppModule
import com.example.bingwahybrid.data.di.ContactsBindsModule
import com.example.bingwahybrid.data.di.ContactsProvidesModule
import com.example.bingwahybrid.data.di.EngageBotModule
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
import com.example.bingwahybrid.data.local.database.AppDatabase
import com.example.bingwahybrid.data.local.database.DatabaseInitializer
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.data.local.preferences.SharedPrefsManager
import com.example.bingwahybrid.data.offers.dao.OfferDao
import com.example.bingwahybrid.data.offers.dao.OfferSettingDao
import com.example.bingwahybrid.data.offers.dao.OfferTransitionRuleDao
import com.example.bingwahybrid.data.offers.di.OfferModule
import com.example.bingwahybrid.data.subscriptions.repository.SubscriptionJsonSerializer
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.contacts.repository.DeviceContactsRepository
import com.example.bingwahybrid.domain.contacts.repository.PhonebookSyncLedgerRepository
import com.example.bingwahybrid.domain.customers.repository.CustomerNamePolicy
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.devices.repository.CurrentDeviceRepository
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.features.repository.FeaturePassRepository
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import com.example.bingwahybrid.domain.offers.workflows.repository.OfferTransitionRuleRepository
import com.example.bingwahybrid.domain.settings.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.account.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.statistics.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.settings.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.settings.repository.AutoReplyRepository
import com.example.bingwahybrid.domain.statistics.repository.BalanceRepository
import com.example.bingwahybrid.domain.statistics.repository.CommissionRateRepository
import com.example.bingwahybrid.domain.settings.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.statistics.repository.StatisticsRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.ussd.repository.UssdStepsRepository
import com.example.bingwahybrid.testutil.TestFakes
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [
        AppModule::class,
        OfferModule::class,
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
        offerRepository: OfferRepository,
        autoReplyRepository: AutoReplyRepository,
    ): DatabaseInitializer = DatabaseInitializer(settingsRepository, offerRepository, autoReplyRepository)

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob())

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
    @Provides @Singleton fun provideOfferRepository(): OfferRepository = TestFakes.offerRepository
    @Provides @Singleton fun provideOfferVerificationRepository(): OfferVerificationRepository = TestFakes.offerVerificationRepository
    @Provides @Singleton fun provideOfferTransitionRuleRepository(): OfferTransitionRuleRepository = TestFakes.offerTransitionRuleRepository
    @Provides @Singleton fun provideEngageBotRepository(): EngageBotRepository = TestFakes.engageBotRepository
    @Provides @Singleton fun provideEngageBotSessionLifecycle(): EngageBotSessionLifecycle = TestFakes.engageBotSessionLifecycle
    @Provides @Singleton fun provideDeviceContactsRepository(): DeviceContactsRepository = TestFakes.deviceContactsRepository
    @Provides @Singleton fun providePhonebookSyncLedgerRepository(dao: PhonebookSyncLedgerDao): PhonebookSyncLedgerRepository =
        PhonebookSyncLedgerRepositoryImpl(dao)
}
