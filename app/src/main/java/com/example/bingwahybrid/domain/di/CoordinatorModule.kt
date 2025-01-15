package com.example.bingwahybrid.domain.di

import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.usecase.LoginCoordinator
import com.example.bingwahybrid.domain.usecase.LoginUserUseCase
import com.example.bingwahybrid.domain.usecase.UpdateSiteLinkUseCase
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
        updateSiteLinkUseCase: UpdateSiteLinkUseCase,
        siteLinkRepository: SiteLinkRepository,
        offerRepository: OfferRepository,
        paymentRepository: PaymentRepository
    ): LoginCoordinator {
        return LoginCoordinator(
            loginUserUseCase,
            updateSiteLinkUseCase,
            siteLinkRepository,
            offerRepository,
            paymentRepository
        )
    }
}