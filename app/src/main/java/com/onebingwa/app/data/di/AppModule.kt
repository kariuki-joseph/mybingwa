package com.onebingwa.app.data.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.onebingwa.app.data.auth.repository.AuthRepositoryImpl
import com.onebingwa.app.data.auth.repository.TokenRepositoryImpl
import com.onebingwa.app.data.devices.repository.CurrentDeviceRepositoryImpl
import com.onebingwa.app.data.devices.repository.DeviceRepositoryImpl
import com.onebingwa.app.data.devices.repository.LinkedDevicesRepositoryImpl
import com.onebingwa.app.data.features.repository.FeaturePassRepositoryImpl
import com.onebingwa.app.data.features.repository.FeatureRepositoryImpl
import com.onebingwa.app.data.local.dao.AccountHealthDao
import com.onebingwa.app.data.local.dao.AgentCommissionDao
import com.onebingwa.app.data.local.dao.AgentDao
import com.onebingwa.app.data.local.dao.AuthorizedSenderDao
import com.onebingwa.app.data.local.dao.AutoReplyDao
import com.onebingwa.app.data.local.dao.CommissionRateDao
import com.onebingwa.app.data.local.dao.CustomerDao
import com.onebingwa.app.data.local.dao.PrefsDao
import com.onebingwa.app.data.local.dao.SiteLinkDao
import com.onebingwa.app.data.local.dao.SubscriptionPackageDao
import com.onebingwa.app.data.local.dao.SubscriptionPlanDao
import com.onebingwa.app.data.local.dao.TransactionDao
import com.onebingwa.app.data.local.dao.TransactionHistoryDao
import com.onebingwa.app.data.local.database.AppDatabase
import com.onebingwa.app.data.local.database.DatabaseInitializer
import com.onebingwa.app.data.local.preferences.EncryptedPreferencesManager
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.data.local.preferences.SharedPrefsManager
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import com.onebingwa.app.offers.infrastructure.dao.OfferSettingDao
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.settings.repository.AccessibilityRepositoryImpl
import com.onebingwa.app.data.account.repository.AccountHealthRepositoryImpl
import com.onebingwa.app.data.statistics.repository.AgentCommissionRepositoryImpl
import com.onebingwa.app.data.settings.repository.AuthorizedSenderRepositoryImpl
import com.onebingwa.app.data.settings.repository.AutoReplyRepositoryImpl
import com.onebingwa.app.data.statistics.repository.BalanceRepositoryImpl
import com.onebingwa.app.data.statistics.repository.CommissionRateRepositoryImpl
import com.onebingwa.app.data.customers.repository.CustomerRepositoryImpl
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.data.settings.repository.DeviceSettingsRepositoryImpl
import com.onebingwa.app.data.settings.repository.SettingsRepositoryImpl
import com.onebingwa.app.data.statistics.repository.StatisticsRepositoryImpl
import com.onebingwa.app.data.subscriptions.repository.SubscriptionPackageRepositoryImpl
import com.onebingwa.app.data.ussd.repository.UssdStepsRepositoryImpl
import com.onebingwa.app.data.sitelink.repository.SiteLinkRepositoryImpl
import com.onebingwa.app.data.subscriptions.repository.SubscriptionJsonSerializer
import com.onebingwa.app.data.subscriptions.repository.SubscriptionRepositoryImpl
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.devices.repository.CurrentDeviceRepository
import com.onebingwa.app.domain.devices.repository.DeviceRepository
import com.onebingwa.app.domain.devices.repository.LinkedDevicesRepository
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.features.repository.FeaturePassRepository
import com.onebingwa.app.domain.features.repository.FeatureRepository
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.domain.settings.repository.AccessibilityRepository
import com.onebingwa.app.domain.account.repository.AccountHealthRepository
import com.onebingwa.app.domain.statistics.repository.AgentCommissionRepository
import com.onebingwa.app.domain.settings.repository.AuthorizedSenderRepository
import com.onebingwa.app.domain.settings.repository.AutoReplyRepository
import com.onebingwa.app.domain.statistics.repository.BalanceRepository
import com.onebingwa.app.domain.statistics.repository.CommissionRateRepository
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.settings.repository.DeviceSettingsRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.statistics.repository.StatisticsRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionPackageRepository
import com.onebingwa.app.domain.ussd.repository.UssdStepsRepository
import com.onebingwa.app.domain.security.DeviceIdProvider
import com.onebingwa.app.domain.security.PublicKeyProvider
import com.onebingwa.app.domain.security.SignatureVerifier
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.sitelink.repository.SiteLinkRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionRepository
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.domain.utils.Constants
import com.onebingwa.app.infrastructure.security.JwtParser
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
            .build()
    }

    @Provides
    @Singleton
    fun provideDatabaseInitializer(
        settingsRepository: SettingsRepository,
        offerRepository: OfferStorePort,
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
