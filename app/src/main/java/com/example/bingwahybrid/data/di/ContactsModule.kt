package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.data.contacts.DeviceContactsRepositoryImpl
import com.example.bingwahybrid.data.contacts.PhonebookSyncLedgerRepositoryImpl
import com.example.bingwahybrid.data.local.dao.PhonebookSyncLedgerDao
import com.example.bingwahybrid.data.local.database.AppDatabase
import com.example.bingwahybrid.domain.contacts.repository.DeviceContactsRepository
import com.example.bingwahybrid.domain.contacts.repository.PhonebookSyncLedgerRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ContactsBindsModule {
    @Binds
    @Singleton
    abstract fun bindDeviceContactsRepository(impl: DeviceContactsRepositoryImpl): DeviceContactsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object ContactsProvidesModule {
    @Provides
    @Singleton
    fun providePhonebookSyncLedgerDao(db: AppDatabase): PhonebookSyncLedgerDao =
        db.phonebookSyncLedgerDao()

    @Provides
    @Singleton
    fun providePhonebookSyncLedgerRepository(
        dao: PhonebookSyncLedgerDao,
    ): PhonebookSyncLedgerRepository = PhonebookSyncLedgerRepositoryImpl(dao)
}
