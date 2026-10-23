package com.onebingwa.app.customers.infrastructure.di

import com.onebingwa.app.customers.domain.repository.CustomerRepository
import com.onebingwa.app.customers.infrastructure.dao.CustomerDao
import com.onebingwa.app.customers.infrastructure.repository.CustomerRepositoryImpl
import com.onebingwa.app.data.local.database.AppDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CustomersModule {
    companion object {
        @Provides
        @Singleton
        fun provideCustomerDao(db: AppDatabase): CustomerDao = db.customerDao()
    }

    @Binds
    @Singleton
    abstract fun bindCustomerRepository(impl: CustomerRepositoryImpl): CustomerRepository
}
