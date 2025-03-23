package com.example.bingwahybrid.domain.di

import com.example.bingwahybrid.presentation.viewmodel.SharedTransactionViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ViewModelModule {
    @Provides
    @Singleton
    fun provideSharedTransactionViewModel(): SharedTransactionViewModel {
        return SharedTransactionViewModel()
    }
}