package com.example.bingwahybrid.data.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.bingwahybrid.data.local.database.AppDatabase
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.local.dao.OfferDao
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.SubscriptionDao
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.preferences.SharedPrefsManager
import com.example.bingwahybrid.data.repository.AuthRepository
import com.example.bingwahybrid.data.repository.AuthRepositoryImpl
import com.example.bingwahybrid.data.repository.CustomerRepository
import com.example.bingwahybrid.data.repository.CustomerRepositoryImpl
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.data.repository.OfferRepositoryImpl
import com.example.bingwahybrid.data.repository.PrefsRepository
import com.example.bingwahybrid.data.repository.PrefsRepositoryImpl
import com.example.bingwahybrid.data.repository.SubscriptionRepository
import com.example.bingwahybrid.data.repository.SubscriptionRepositoryImpl
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.data.repository.TransactionRepositoryImpl
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.services.DefaultCustomerService
import com.example.bingwahybrid.domain.services.DefaultMessageExtractor
import com.example.bingwahybrid.domain.services.DefaultMessageValidator
import com.example.bingwahybrid.domain.services.DefaultTransactionService
import com.example.bingwahybrid.domain.services.SmsProcessor
import com.example.bingwahybrid.domain.services.UssdInterface
import com.example.bingwahybrid.domain.services.UssdProcessor
import com.example.bingwahybrid.domain.services.interfaces.CustomerService
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import com.example.bingwahybrid.domain.services.interfaces.MessageValidator
import com.example.bingwahybrid.domain.services.interfaces.TransactionService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(app, AppDatabase::class.java, "app_database")
            .fallbackToDestructiveMigration()
            .build()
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
    fun provideSubscriptionDao(db: AppDatabase): SubscriptionDao {
        return db.subscriptionDao()
    }

    @Provides
    fun provideAgentDao(db: AppDatabase): AgentDao {
        return db.agentDao()
    }


    // Repositories
    @Provides
    @Singleton
    fun provideOfferRepository(db: AppDatabase): OfferRepository {
        return OfferRepositoryImpl(db.offerDao())
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(db: AppDatabase): TransactionRepository {
        return TransactionRepositoryImpl(db.transactionDao())
    }

    @Provides
    @Singleton
    fun provideCustomerRepository(db: AppDatabase): CustomerRepository {
        return CustomerRepositoryImpl(db.customerDao())
    }

    @Provides
    @Singleton
    fun providePrefsRepository(sharedPrefsManager: SharedPrefsManager, prefsDao: PrefsDao): PrefsRepository {
        return PrefsRepositoryImpl(sharedPrefsManager, prefsDao)
    }

    @Provides
    @Singleton
    fun provideSubscriptionRepository(subscriptionDao: SubscriptionDao): SubscriptionRepository {
        return SubscriptionRepositoryImpl(subscriptionDao)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        agentDao: AgentDao,
        prefsRepository: PrefsRepository,
        apiService: ApiService
    ): AuthRepository {
        return AuthRepositoryImpl(agentDao, prefsRepository, apiService)
    }


    // USSD Interface
    @Provides
    @Singleton
    fun provideUssdInterface(
        @ApplicationContext context: Context,
        prefsRepository: PrefsRepository,
    ): UssdInterface {
        return UssdProcessor(
            context,
            prefsRepository
        )
    }

    @Provides
    @Singleton
    fun provideMessageValidator(): MessageValidator {
        return DefaultMessageValidator()
    }

    @Provides
    @Singleton
    fun provideMessageExtractor(): MessageExtractor {
        return DefaultMessageExtractor()
    }

    @Provides
    @Singleton
    fun provideCustomerService(customerRepository: CustomerRepository): CustomerService {
        return DefaultCustomerService(customerRepository)
    }

    @Provides
    @Singleton
    fun provideTransactionService(transactionRepository: TransactionRepository): TransactionService {
        return DefaultTransactionService(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideSmsProcessor(
        messageValidator: MessageValidator,
        messageExtractor: MessageExtractor,
        customerService: CustomerService,
        transactionService: TransactionService,
        offerRepository: OfferRepository,
        ussdInterface: UssdInterface,
    ): SmsProcessor {
        return SmsProcessor(
            messageValidator,
            messageExtractor,
            customerService,
            transactionService,
            offerRepository,
            ussdInterface
        )
    }
}