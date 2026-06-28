package com.example.bingwahybrid.data.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.example.bingwahybrid.data.auth.repository.AuthRepositoryImpl
import com.example.bingwahybrid.data.auth.repository.TokenRepositoryImpl
import com.example.bingwahybrid.data.devices.repository.CurrentDeviceRepositoryImpl
import com.example.bingwahybrid.data.devices.repository.DeviceRepositoryImpl
import com.example.bingwahybrid.data.devices.repository.LinkedDevicesRepositoryImpl
import com.example.bingwahybrid.data.features.repository.FeaturePassRepositoryImpl
import com.example.bingwahybrid.data.features.repository.FeatureRepositoryImpl
import com.example.bingwahybrid.data.local.dao.AccountHealthDao
import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.dao.AuthorizedSenderDao
import com.example.bingwahybrid.data.local.dao.AutoReplyDao
import com.example.bingwahybrid.data.local.dao.CommissionRateDao
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.SiteLinkDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPackageDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.dao.TransactionHistoryDao
import com.example.bingwahybrid.data.local.database.AppDatabase
import com.example.bingwahybrid.data.local.database.DatabaseInitializer
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.data.local.preferences.SecurePreferencesManager
import com.example.bingwahybrid.data.local.preferences.SharedPrefsManager
import com.example.bingwahybrid.data.offers.dao.OfferDao
import com.example.bingwahybrid.data.offers.dao.OfferSettingDao
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.repository.AccessibilityRepositoryImpl
import com.example.bingwahybrid.data.repository.AccountHealthRepositoryImpl
import com.example.bingwahybrid.data.repository.AgentCommissionRepositoryImpl
import com.example.bingwahybrid.data.repository.AuthorizedSenderRepositoryImpl
import com.example.bingwahybrid.data.repository.AutoReplyRepositoryImpl
import com.example.bingwahybrid.data.repository.BalanceRepositoryImpl
import com.example.bingwahybrid.data.repository.CommissionRateRepositoryImpl
import com.example.bingwahybrid.data.customers.repository.CustomerRepositoryImpl
import com.example.bingwahybrid.data.offers.dao.OfferTransitionRuleDao
import com.example.bingwahybrid.data.repository.DeviceSettingsRepositoryImpl
import com.example.bingwahybrid.data.repository.SettingsRepositoryImpl
import com.example.bingwahybrid.data.repository.StatisticsRepositoryImpl
import com.example.bingwahybrid.data.repository.SubscriptionPackageRepositoryImpl
import com.example.bingwahybrid.data.repository.TransactionRepositoryImpl
import com.example.bingwahybrid.data.ussd.repository.UssdStepsRepositoryImpl
import com.example.bingwahybrid.data.sitelink.repository.SiteLinkRepositoryImpl
import com.example.bingwahybrid.data.subscriptions.repository.SubscriptionJsonSerializer
import com.example.bingwahybrid.data.subscriptions.repository.SubscriptionRepositoryImpl
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.devices.repository.CurrentDeviceRepository
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.features.repository.FeaturePassRepository
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.repository.AutoReplyRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.CommissionRateRepository
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.ussd.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.security.PublicKeyProvider
import com.example.bingwahybrid.domain.security.SignatureVerifier
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.infrastructure.security.JwtParser
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(app, AppDatabase::class.java, Constants.DATABASE_NAME)
            .fallbackToDestructiveMigration(false).addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                }
            }).build()
    }

    @Provides
    @Singleton
    fun provideDatabaseInitializer(
        settingsRepository: SettingsRepository,
        offerRepository: OfferRepository,
        autoReplyRepository: AutoReplyRepository,
    ): DatabaseInitializer {
        return DatabaseInitializer(
            settingsRepository,
            offerRepository,
            autoReplyRepository,
        )
    }

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob())

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideSharedPrefsManager(@ApplicationContext context: Context): SharedPrefsManager {
        return SharedPrefsManager(context)
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

    @Provides
    @Singleton
    fun provideEncryptedPreferencesManager(
        @ApplicationContext context: Context
    ): EncryptedPreferencesManager {
        return EncryptedPreferencesManager(context)
    }

    @Provides
    @Singleton
    fun provideSubscriptionJsonSerializer(): SubscriptionJsonSerializer {
        return SubscriptionJsonSerializer()
    }

    @Provides
    @javax.inject.Named("unusedSubscriptionDao")
    fun provideUnusedSubscriptionDao(): Any? = null

    // DAOs
    @Provides
    fun provideOfferDao(db: AppDatabase): OfferDao {
        return db.offerDao()
    }

    @Provides
    fun provideOfferTransitionRuleDao(db: AppDatabase): OfferTransitionRuleDao {
        return db.offerTransitionRuleDao()
    }

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao {
        return db.transactionDao()
    }

    @Provides
    fun provideTransactionHistoryDao(db: AppDatabase): TransactionHistoryDao {
        return db.transactionHistoryDao()
    }

    @Provides
    fun provideCustomerDao(db: AppDatabase): CustomerDao {
        return db.customerDao()
    }

    @Provides
    fun provideSettingDao(db: AppDatabase): PrefsDao {
        return db.prefDao()
    }

    @Provides
    fun provideSubscriptionDao(db: AppDatabase): SubscriptionPackageDao {
        return db.subscriptionPackageDao()
    }

    @Provides
    fun provideAgentDao(db: AppDatabase): AgentDao {
        return db.agentDao()
    }

    @Provides
    fun provideCommissionRateDao(db: AppDatabase): CommissionRateDao {
        return db.getCommissionRateDao()
    }

    @Provides
    fun provideAgentCommissionDao(db: AppDatabase): AgentCommissionDao {
        return db.agentCommissionDao()
    }

    @Provides
    fun provideSiteLinkDao(db: AppDatabase): SiteLinkDao {
        return db.siteLinkDao()
    }

    @Provides
    fun provideAutoReplyDao(db: AppDatabase): AutoReplyDao {
        return db.autoReplyDao()
    }

    @Provides
    fun provideSubscriptionPlanDao(db: AppDatabase): SubscriptionPlanDao {
        return db.subscriptionPlanDao()
    }

    @Provides
    fun provideAccountHealthDao(db: AppDatabase): AccountHealthDao {
        return db.accountHealthDao()
    }

    @Provides
    fun provideAuthorizedSenderDao(db: AppDatabase): AuthorizedSenderDao {
        return db.authorizedSenderDao()
    }

    @Provides
    fun provideOfferSettingDao(db: AppDatabase): OfferSettingDao {
        return db.offerSettingDao()
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao,
        transactionHistoryDao: TransactionHistoryDao,
        customerRepository: CustomerRepository,
        offerRepository: OfferRepository
    ): TransactionRepository {
        return TransactionRepositoryImpl(
            transactionDao,
            transactionHistoryDao,
            customerRepository,
            offerRepository
        )
    }

    @Provides
    @Singleton
    fun provideCustomerRepository(db: AppDatabase): CustomerRepository {
        return CustomerRepositoryImpl(db.customerDao())
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(
        sharedPrefsManager: SharedPrefsManager,
        prefsDao: PrefsDao,
    ): SettingsRepository {
        return SettingsRepositoryImpl(sharedPrefsManager, prefsDao)
    }

    @Provides
    @Singleton
    fun provideSubscriptionPackageRepository(
        subscriptionPackageDao: SubscriptionPackageDao,
        apiService: ApiService,
    ): SubscriptionPackageRepository {
        return SubscriptionPackageRepositoryImpl(subscriptionPackageDao, apiService)
    }

    @Provides
    @Singleton
    fun provideSubscriptionRepository(
        apiService: ApiService,
        settingsRepository: SettingsRepository,
        encryptedPrefsManager: EncryptedPreferencesManager,
        jsonSerializer: SubscriptionJsonSerializer,
        signatureVerifier: SignatureVerifier,
        deviceIdProvider: DeviceIdProvider,
        publicKeyProvider: PublicKeyProvider,
        subscriptionPlanDao: SubscriptionPlanDao,
    ): SubscriptionRepository {
        return SubscriptionRepositoryImpl(
            apiService,
            settingsRepository,
            encryptedPrefsManager,
            jsonSerializer,
            signatureVerifier,
            deviceIdProvider,
            publicKeyProvider,
            subscriptionPlanDao
        )
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        agentDao: AgentDao,
        settingsRepository: SettingsRepository,
        apiService: ApiService,
        tokenRepository: TokenRepository,
        jwtParser: JwtParser
    ): AuthRepository {
        return AuthRepositoryImpl(
            agentDao,
            settingsRepository,
            apiService,
            tokenRepository,
            jwtParser
        )
    }

    @Provides
    @Singleton
    fun provideCommissionRateRepository(
        commissionRateDao: CommissionRateDao,
        apiService: ApiService,
    ): CommissionRateRepository {
        return CommissionRateRepositoryImpl(commissionRateDao, apiService)
    }

    @Provides
    @Singleton
    fun provideSiteLinkRepository(
        siteLinkDao: SiteLinkDao,
        apiService: ApiService,
    ): SiteLinkRepository {
        return SiteLinkRepositoryImpl(siteLinkDao, apiService)
    }

    @Provides
    @Singleton
    fun provideAgentCommissionRepository(
        agentCommissionDao: AgentCommissionDao,
    ): AgentCommissionRepository {
        return AgentCommissionRepositoryImpl(agentCommissionDao)
    }

    @Provides
    @Singleton
    fun provideAutoReplyRepository(autoReplyDao: AutoReplyDao): AutoReplyRepository {
        return AutoReplyRepositoryImpl(autoReplyDao)
    }

    @Provides
    @Singleton
    fun provideBalanceRepository(
        applicationScope: CoroutineScope,
        settingsRepository: SettingsRepository,
        authRepository: AuthRepository,
        dialUssdUseCase: DialUssdUseCase,
        observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
        getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    ): BalanceRepository {
        return BalanceRepositoryImpl(
            applicationScope,
            settingsRepository,
            authRepository,
            dialUssdUseCase,
            observeTransactionStatusUseCase,
            getOrCreateCustomerUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideStatisticsRepository(
        db: AppDatabase,
    ): StatisticsRepository {
        return StatisticsRepositoryImpl(db.statisticsDao())
    }

    @Provides
    @Singleton
    fun provideUssdStepsRepository(): UssdStepsRepository {
        return UssdStepsRepositoryImpl()
    }

    @Provides
    @Singleton
    fun provideAccessibilityRepository(
        settingsRepository: SettingsRepository,
    ): AccessibilityRepository {
        return AccessibilityRepositoryImpl(settingsRepository)
    }

    @Provides
    fun provideAccountHealthRepository(
        accountHealthDao: AccountHealthDao,
    ): AccountHealthRepository {
        return AccountHealthRepositoryImpl(accountHealthDao)
    }

    @Provides
    fun provideDeviceSettingsRepository(@ApplicationContext context: Context): DeviceSettingsRepository {
        return DeviceSettingsRepositoryImpl(context.contentResolver)
    }

    @Singleton
    @Provides
    fun provideAuthorizedSenderRepository(
        authorizedSenderDao: AuthorizedSenderDao,
    ): AuthorizedSenderRepository {
        return AuthorizedSenderRepositoryImpl(authorizedSenderDao)
    }

    @Singleton
    @Provides
    fun provideDeviceRepository(
        apiService: ApiService,
        securePreferencesManager: SecurePreferencesManager
    ): DeviceRepository {
        return DeviceRepositoryImpl(
            apiService,
            securePreferencesManager
        )
    }

    @Provides
    @Singleton
    fun provideCurrentDeviceRepository(): CurrentDeviceRepository {
        return CurrentDeviceRepositoryImpl()
    }

    @Provides
    @Singleton
    fun provideFeatureRepository(
        apiService: ApiService,
        securePreferencesManager: SecurePreferencesManager,
        gson: Gson
    ): FeatureRepository {
        return FeatureRepositoryImpl(apiService, securePreferencesManager, gson)
    }

    @Provides
    @Singleton
    fun provideFeaturePassRepository(
        apiService: ApiService
    ): FeaturePassRepository {
        return FeaturePassRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideTokenRepository(
        prefsManager: EncryptedPreferencesManager
    ): TokenRepository {
        return TokenRepositoryImpl(prefsManager)
    }

    @Provides
    @Singleton
    fun provideLinkedDevicesRepository(
        securePreferencesManager: SecurePreferencesManager,
        gson: Gson
    ): LinkedDevicesRepository {
        return LinkedDevicesRepositoryImpl(
            gson,
            securePreferencesManager,
        )
    }
}
