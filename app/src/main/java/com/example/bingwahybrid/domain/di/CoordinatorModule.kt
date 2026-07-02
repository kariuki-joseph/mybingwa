package com.example.bingwahybrid.domain.di

import com.example.bingwahybrid.domain.subscriptions.repository.PaymentRepository
import com.example.bingwahybrid.domain.auth.usecase.LoginCoordinator
import com.example.bingwahybrid.domain.auth.usecase.LoginUserUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CoordinatorModule {
    @Provides
    @Singleton
    fun provideLoginCoordinator(
        loginUserUseCase: LoginUserUseCase,
        paymentRepository: PaymentRepository
    ): LoginCoordinator {
        return LoginCoordinator(
            loginUserUseCase,
            paymentRepository
        )
    }
}