package com.example.bingwahybrid.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.bingwahybrid.data.AppDatabase
import com.example.bingwahybrid.data.dao.CustomerDao
import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.dao.PrefsDao
import com.example.bingwahybrid.data.dao.TransactionDao
import com.example.bingwahybrid.data.preferences.SharedPrefsManager
import com.example.bingwahybrid.data.repository.CustomerRepository
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.data.repository.PrefsRepository
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.services.SmsListener
import com.example.bingwahybrid.services.SmsProcessor
import com.example.bingwahybrid.services.UssdInterface
import com.example.bingwahybrid.services.UssdProcessor
import com.example.bingwahybrid.ui.viewmodel.SmsViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(app: Application) : AppDatabase {
        return Room.databaseBuilder(app, AppDatabase::class.java, "app_database")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideContext(app: Application): Context {
        return app.applicationContext
    }


    @Provides
    @Singleton
    fun provideSharedPrefsManager(context: Context): SharedPrefsManager {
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

    // Repositories
    @Provides
    @Singleton
    fun provideOfferRepository(db: AppDatabase): OfferRepository {
        return OfferRepository(db.offerDao())
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(db: AppDatabase): TransactionRepository {
        return TransactionRepository(db.transactionDao())
    }

    @Provides
    @Singleton
    fun provideCustomerRepository(db: AppDatabase): CustomerRepository {
        return CustomerRepository(db.customerDao())
    }

    @Provides
    @Singleton
    fun providesSettingRepository(db: AppDatabase, sharedPrefsManager: SharedPrefsManager): PrefsRepository {
        return PrefsRepository(db.prefDao(), sharedPrefsManager)
    }

    // Sms Listener
    @Provides
    @Singleton
    fun provideSmsListener(transactionRepository: TransactionRepository): SmsListener {
        return SmsViewModel(transactionRepository)
    }


    @Provides
    @Singleton
    fun provideSmsProcessor(
        customerRepository: CustomerRepository,
        offerRepository: OfferRepository,
        transactionRepository: TransactionRepository,
        smsListener: SmsListener,
        ussdInterface: UssdInterface
    ): SmsProcessor {
        return SmsProcessor(
            customerRepository,
            offerRepository,
            transactionRepository,
            smsListener,
            ussdInterface
        )
    }

    // USSD Interface
    @Provides
    @Singleton
    fun provideUssdInterface(context: Context, transactionRepository: TransactionRepository): UssdInterface {
        return UssdProcessor(context, transactionRepository)
    }
}