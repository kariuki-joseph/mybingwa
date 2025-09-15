package com.example.bingwahybrid.data.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.bingwahybrid.data.devices.repository.DeviceRepositoryImpl
import com.example.bingwahybrid.data.local.dao.AccountHealthDao
import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.dao.AuthorizedSenderDao
import com.example.bingwahybrid.data.local.dao.AutoReplyDao
import com.example.bingwahybrid.data.local.dao.CommissionRateDao
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.offers.dao.OfferDao
import com.example.bingwahybrid.data.offers.dao.OfferSettingDao
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.SiteLinkDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPackageDao
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.database.AppDatabase
import com.example.bingwahybrid.data.local.database.DatabaseInitializer
import com.example.bingwahybrid.data.local.preferences.SharedPrefsManager
import com.example.bingwahybrid.data.offers.repository.OfferRepositoryImpl
import com.example.bingwahybrid.data.offers.repository.OfferSettingRepositoryImpl
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.repository.AccessibilityRepositoryImpl
import com.example.bingwahybrid.data.repository.AccountHealthRepositoryImpl
import com.example.bingwahybrid.data.repository.AgentCommissionRepositoryImpl
import com.example.bingwahybrid.data.repository.AuthRepositoryImpl
import com.example.bingwahybrid.data.repository.AuthorizedSenderRepositoryImpl
import com.example.bingwahybrid.data.repository.AutoReplyRepositoryImpl
import com.example.bingwahybrid.data.repository.BalanceRepositoryImpl
import com.example.bingwahybrid.data.repository.CommissionRateRepositoryImpl
import com.example.bingwahybrid.data.repository.CustomerRepositoryImpl
import com.example.bingwahybrid.data.repository.DeviceSettingsRepositoryImpl
import com.example.bingwahybrid.data.repository.SettingsRepositoryImpl
import com.example.bingwahybrid.data.repository.StatisticsRepositoryImpl
import com.example.bingwahybrid.data.repository.SubscriptionPackageRepositoryImpl
import com.example.bingwahybrid.data.repository.SubscriptionPlanRepositoryImpl
import com.example.bingwahybrid.data.repository.TransactionRepositoryImpl
import com.example.bingwahybrid.data.repository.UssdStepsRepositoryImpl
import com.example.bingwahybrid.data.sitelink.repository.SiteLinkRepositoryImpl
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferSettingRepository
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.repository.AutoReplyRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.CommissionRateRepository
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.utils.Constants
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
            .fallbackToDestructiveMigration().addCallback(object : RoomDatabase.Callback() {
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

    // DAOs
    @Provides
    fun provideOfferDao(db: AppDatabase): OfferDao {
        return db.offerDao()
    }

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao {
        return db.transactionDao()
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

    // Repositories
    @Provides
    @Singleton
    fun provideOfferRepository(
        db: AppDatabase,
        apiService: ApiService,
        offerSettingRepository: OfferSettingRepository,
    ): OfferRepository {
        return OfferRepositoryImpl(db.offerDao(), apiService, offerSettingRepository)
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(
        db: AppDatabase,
        customerRepository: CustomerRepository,
        offerRepository: OfferRepository,
    ): TransactionRepository {
        return TransactionRepositoryImpl(
            db.transactionDao(),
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
    fun provideSubscriptionRepository(
        subscriptionPackageDao: SubscriptionPackageDao,
        apiService: ApiService,
    ): SubscriptionPackageRepository {
        return SubscriptionPackageRepositoryImpl(subscriptionPackageDao, apiService)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        agentDao: AgentDao,
        settingsRepository: SettingsRepository,
        apiService: ApiService,
    ): AuthRepository {
        return AuthRepositoryImpl(agentDao, settingsRepository, apiService)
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
    fun provideSubscriptionPlanRepository(
        apiService: ApiService,
        subscriptionPlanDao: SubscriptionPlanDao,
        settingsRepository: SettingsRepository,
        accountHealthRepository: AccountHealthRepository,
    ): SubscriptionPlanRepository {
        return SubscriptionPlanRepositoryImpl(
            apiService,
            subscriptionPlanDao,
            settingsRepository,
            accountHealthRepository
        )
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
        settingsRepository: SettingsRepository,
    ): AccountHealthRepository {
        return AccountHealthRepositoryImpl(accountHealthDao, settingsRepository)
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
    fun provideOfferSettingRepository(
        offerSettingDao: OfferSettingDao,
    ): OfferSettingRepository {
        return OfferSettingRepositoryImpl(offerSettingDao)
    }

    @Singleton
    @Provides
    fun provideDeviceRepository(
        settingsRepository: SettingsRepository,
        apiService: ApiService,
    ): DeviceRepository {
        return DeviceRepositoryImpl(settingsRepository, apiService)
    }

}
