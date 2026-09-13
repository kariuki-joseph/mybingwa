package com.onebingwa.app.data.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.airtime.infrastructure.repository.BalanceRepositoryImpl
import com.onebingwa.app.data.local.dao.PrefsDao
import com.onebingwa.app.data.local.database.AppDatabase
import com.onebingwa.app.data.local.database.DatabaseInitializer
import com.onebingwa.app.data.local.database.MIGRATION_1_2
import com.onebingwa.app.data.local.database.MIGRATION_2_3
import com.onebingwa.app.data.local.database.MIGRATION_3_4
import com.onebingwa.app.data.local.database.MIGRATION_4_5
import com.onebingwa.app.data.local.database.MIGRATION_5_6
import com.onebingwa.app.data.local.database.MIGRATION_6_7
import com.onebingwa.app.data.local.database.MIGRATION_7_8
import com.onebingwa.app.data.local.database.MIGRATION_8_9
import com.onebingwa.app.data.local.database.MIGRATION_9_10
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import com.onebingwa.app.devices.domain.registry.repository.DeviceRepository
import com.onebingwa.app.devices.infrastructure.registry.repository.CurrentDeviceRepositoryImpl
import com.onebingwa.app.devices.infrastructure.registry.repository.DeviceRepositoryImpl
import com.onebingwa.app.domain.utils.Constants
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import com.onebingwa.app.offers.infrastructure.dao.OfferSettingDao
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.DeviceSettingsRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.settings.infrastructure.repository.AccessibilityRepositoryImpl
import com.onebingwa.app.settings.infrastructure.repository.DeviceSettingsRepositoryImpl
import com.onebingwa.app.settings.infrastructure.repository.SettingsRepositoryImpl
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.transactions.infrastructure.dao.TransactionDao
import com.onebingwa.app.transactions.infrastructure.dao.TransactionHistoryDao
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import com.onebingwa.app.transactions.ussd.infrastructure.repository.UssdStepsRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(app, AppDatabase::class.java, Constants.DATABASE_NAME)
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideDatabaseInitializer(
        settingsRepository: SettingsRepository,
    ): DatabaseInitializer {
        return DatabaseInitializer(settingsRepository)
    }

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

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
    fun provideSettingDao(db: AppDatabase): PrefsDao {
        return db.prefDao()
    }

    @Provides
    fun provideOfferSettingDao(db: AppDatabase): OfferSettingDao {
        return db.offerSettingDao()
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(
        prefsDao: PrefsDao,
    ): SettingsRepository {
        return SettingsRepositoryImpl(prefsDao)
    }

    @Provides
    @Singleton
    fun provideBalanceRepository(
        applicationScope: CoroutineScope,
        settingsRepository: SettingsRepository,
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        createTransactionUseCase: CreateTransactionUseCase,
        updateTransactionUseCase: UpdateTransactionUseCase,
        dialUssdUseCase: DialUssdUseCase,
        observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
    ): BalanceRepository {
        return BalanceRepositoryImpl(
            applicationScope,
            settingsRepository,
            transactionRepository,
            ongoingTransactionsRepository,
            createTransactionUseCase,
            updateTransactionUseCase,
            dialUssdUseCase,
            observeTransactionStatusUseCase,
        )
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
    fun provideDeviceSettingsRepository(@ApplicationContext context: Context): DeviceSettingsRepository {
        return DeviceSettingsRepositoryImpl(context.contentResolver)
    }

    @Singleton
    @Provides
    fun provideDeviceRepository(
        securePreferencesManager: SecurePreferencesManager
    ): DeviceRepository {
        return DeviceRepositoryImpl(securePreferencesManager)
    }

    @Provides
    @Singleton
    fun provideCurrentDeviceRepository(): CurrentDeviceRepository {
        return CurrentDeviceRepositoryImpl()
    }
}
