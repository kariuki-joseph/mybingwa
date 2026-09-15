package com.onebingwa.app.data.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.airtime.infrastructure.repository.BalanceRepositoryImpl
import com.onebingwa.app.data.local.database.AppDatabase
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import com.onebingwa.app.devices.domain.registry.repository.DeviceRepository
import com.onebingwa.app.devices.infrastructure.registry.repository.CurrentDeviceRepositoryImpl
import com.onebingwa.app.devices.infrastructure.registry.repository.DeviceRepositoryImpl
import com.onebingwa.app.domain.utils.Constants
import com.onebingwa.app.settings.domain.repository.SettingsRepository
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
            .fallbackToDestructiveMigration()
            .build()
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
    fun provideTransactionDao(db: AppDatabase): TransactionDao {
        return db.transactionDao()
    }

    @Provides
    fun provideTransactionHistoryDao(db: AppDatabase): TransactionHistoryDao {
        return db.transactionHistoryDao()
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
