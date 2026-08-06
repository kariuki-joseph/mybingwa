package com.onebingwa.app.data.di

import com.onebingwa.app.data.contacts.DeviceContactsRepositoryImpl
import com.onebingwa.app.data.contacts.PhonebookSyncLedgerRepositoryImpl
import com.onebingwa.app.data.local.dao.PhonebookSyncLedgerDao
import com.onebingwa.app.data.local.database.AppDatabase
import com.onebingwa.app.domain.contacts.repository.DeviceContactsRepository
import com.onebingwa.app.domain.contacts.repository.PhonebookSyncLedgerRepository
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
