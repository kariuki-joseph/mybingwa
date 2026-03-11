package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.sms.usecases.CreateSmsTransactionUseCase
import com.example.bingwahybrid.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.usecase.GetLastTransactionForCustomerUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.sms.usecases.ValidateMessageUseCase
import com.example.bingwahybrid.domain.usecase.customer.SaveContactToPhoneBookUseCase
import com.example.bingwahybrid.infrastructure.sms.processor.TransactionFlowCoordinator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TransactionProcessingModule {
    @Provides
    @Singleton
    fun provideTransactionFlowCoordinator(
        validateMessageUseCase: ValidateMessageUseCase,
        getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
        extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
        offerRepository: OfferRepository,
        createSmsTransactionUseCase: CreateSmsTransactionUseCase,
        dialUssdUseCase: DialUssdUseCase,
        sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
        getLastTransactionForCustomerUseCase: GetLastTransactionForCustomerUseCase,
        appControl: AppControl,
        updateTransactionUseCase: UpdateTransactionUseCase,
        balanceRepository: BalanceRepository,
        saveContactToPhoneBookUseCase: SaveContactToPhoneBookUseCase,
        retryTransactionUseCase: RetryTransactionUseCase
    ): TransactionFlowCoordinator {
        return TransactionFlowCoordinator(
            validateMessageUseCase,
            getOrCreateCustomerUseCase,
            extractMessageDetailsUseCase,
            offerRepository,
            createSmsTransactionUseCase,
            dialUssdUseCase,
            sendAutoReplyMessageUseCase,
            getLastTransactionForCustomerUseCase,
            appControl,
            updateTransactionUseCase,
            balanceRepository,
            saveContactToPhoneBookUseCase,
            retryTransactionUseCase
        )
    }


}