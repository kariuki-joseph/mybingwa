package com.onebingwa.app.data.customers.di

import com.onebingwa.app.data.customers.repository.CustomerRepositoryImpl
import com.onebingwa.app.data.customers.repository.DatabaseCustomerNamePolicy
import com.onebingwa.app.domain.customers.repository.CustomerNamePolicy
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CustomersModule {
    @Singleton
    @Binds
    abstract fun bindCustomerRepository(
        impl: CustomerRepositoryImpl
    ): CustomerRepository

    @Singleton
    @Binds
    abstract fun bindCustomerNamePolicy(
        impl: DatabaseCustomerNamePolicy
    ): CustomerNamePolicy
}