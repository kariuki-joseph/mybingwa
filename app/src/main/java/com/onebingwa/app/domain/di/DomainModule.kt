package com.onebingwa.app.domain.di

import android.content.Context
import com.onebingwa.app.applifecycle.domain.AndroidAppRuntimeServices
import com.onebingwa.app.applifecycle.domain.AppRuntimeServices
import com.onebingwa.app.applifecycle.domain.DefaultAppControl
import com.onebingwa.app.applifecycle.domain.UserUnlockChecker
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.applifecycle.domain.usecase.ValidateStartupUseCase
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.messaging.domain.usecase.SendSmsUseCase
import com.onebingwa.app.settings.domain.repository.DeviceSettingsRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.sim.domain.SimCardService
import com.onebingwa.app.sms.domain.usecases.CreateSmsTransactionUseCase
import com.onebingwa.app.sms.domain.usecases.ReadMpesaMessagesUseCase
import com.onebingwa.app.sms.domain.usecases.ValidateMessageUseCase
import com.onebingwa.app.subscriptions.domain.usecase.SubscriptionIdFetcherUseCase
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.DialPausedTransactionsUseCase
import com.onebingwa.app.transactions.domain.usecases.DialSkippedTransactionsUseCase
import com.onebingwa.app.transactions.domain.usecases.GetLastTransactionForCustomerUseCase
import com.onebingwa.app.transactions.domain.usecases.GetTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.GetTransactionsForPeriodUseCase
import com.onebingwa.app.transactions.domain.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.transactions.domain.usecases.ObserveTransactionsUseCase
import com.onebingwa.app.transactions.domain.usecases.RescheduleTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.RetryTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.transactions.engine.FormatUssdUseCase
import com.onebingwa.app.transactions.engine.advanced.UssdAccessibilityService
import com.onebingwa.app.transactions.engine.validation.PermissionHandlerUseCase
import com.onebingwa.app.transactions.engine.validation.TransactionValidator
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {
    @Provides
    @Singleton
    fun provideObserveTransactionsUseCase(
        transactionRepository: TransactionRepository,
    ): ObserveTransactionsUseCase {
        return ObserveTransactionsUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideValidateMessageUseCase(): ValidateMessageUseCase {
        return ValidateMessageUseCase()
    }

    @Provides
    @Singleton
    fun provideCreateSmsTransactionUseCase(
        transactionRepository: TransactionRepository,
    ): CreateSmsTransactionUseCase {
        return CreateSmsTransactionUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideDialUssdUseCase(
        @ApplicationContext context: Context,
        validators: Set<@JvmSuppressWildcards TransactionValidator>,
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        updateTransactionUseCase: UpdateTransactionUseCase,
        workerCredentials: WorkerCredentialPort,
    ): DialUssdUseCase {
        return DialUssdUseCase(
            context = context,
            validators = validators,
            transactionRepository = transactionRepository,
            ongoingTransactionsRepository = ongoingTransactionsRepository,
            updateTransactionUseCase = updateTransactionUseCase,
            workerCredentials = workerCredentials,
        )
    }

    @Provides
    @Singleton
    fun provideUssdAccessibilityService(): UssdAccessibilityService {
        return UssdAccessibilityService()
    }

    @Provides
    @Singleton
    fun providePermissionHandlerUseCase(@ApplicationContext context: Context): PermissionHandlerUseCase {
        return PermissionHandlerUseCase(context)
    }

    @Provides
    @Singleton
    fun provideSubscriptionIdFetcherUseCase(
        @ApplicationContext context: Context,
        settingsRepository: SettingsRepository,
        simCardService: SimCardService,
    ): SubscriptionIdFetcherUseCase {
        return SubscriptionIdFetcherUseCase(context, settingsRepository, simCardService)
    }

    @Provides
    @Singleton
    fun provideFormatUssdUseCase(): FormatUssdUseCase {
        return FormatUssdUseCase()
    }

    @Provides
    @Singleton
    fun provideCreateTransactionUseCase(
        transactionRepository: TransactionRepository,
    ): CreateTransactionUseCase {
        return CreateTransactionUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideGetTransactionsForPeriodUseCase(transactionRepository: TransactionRepository): GetTransactionsForPeriodUseCase {
        return GetTransactionsForPeriodUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteTransactionUseCase(
        @ApplicationContext context: Context,
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
    ): DeleteTransactionUseCase {
        return DeleteTransactionUseCase(
            context,
            transactionRepository,
            ongoingTransactionsRepository,
        )
    }

    @Provides
    @Singleton
    fun provideGetTransactionUseCase(transactionRepository: TransactionRepository): GetTransactionUseCase {
        return GetTransactionUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateTransactionUseCase(
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        transitionPolicy: TransactionStatusTransitionPolicy,
        airtimeDiff: AirtimeBalanceDiff,
    ): UpdateTransactionUseCase {
        return UpdateTransactionUseCase(
            transactionRepository,
            ongoingTransactionsRepository,
            transitionPolicy,
            airtimeDiff,
        )
    }

    @Provides
    @Singleton
    fun provideSendSmsUseCase(
        @ApplicationContext context: Context,
        subscriptionIdFetcherUseCase: SubscriptionIdFetcherUseCase,
    ): SendSmsUseCase {
        return SendSmsUseCase(context, subscriptionIdFetcherUseCase)
    }

    @Provides
    @Singleton
    fun provideGetLastTransactionForCustomerUseCase(transactionRepository: TransactionRepository): GetLastTransactionForCustomerUseCase {
        return GetLastTransactionForCustomerUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideRetryTransactionUseCase(
        updateTransactionUseCase: UpdateTransactionUseCase,
        dialUssdUseCase: DialUssdUseCase,
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        @ApplicationContext context: Context,
    ): RetryTransactionUseCase {
        return RetryTransactionUseCase(
            updateTransactionUseCase,
            dialUssdUseCase,
            transactionRepository,
            ongoingTransactionsRepository,
            context,
        )
    }

    @Provides
    @Singleton
    fun provideRescheduleTransactionUseCase(
        @ApplicationContext context: Context,
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        updateTransactionUseCase: UpdateTransactionUseCase,
        dialUssdUseCase: DialUssdUseCase,
    ): RescheduleTransactionUseCase {
        return RescheduleTransactionUseCase(
            context,
            transactionRepository,
            ongoingTransactionsRepository,
            updateTransactionUseCase,
            dialUssdUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideDialPausedTransactionsUseCase(
        transactionRepository: TransactionRepository,
        dialUssdUseCase: DialUssdUseCase,
    ): DialPausedTransactionsUseCase {
        return DialPausedTransactionsUseCase(transactionRepository, dialUssdUseCase)
    }

    @Provides
    @Singleton
    fun provideDialSkippedTransactionsUseCase(
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        dialUssdUseCase: DialUssdUseCase,
    ): DialSkippedTransactionsUseCase {
        return DialSkippedTransactionsUseCase(
            transactionRepository,
            ongoingTransactionsRepository,
            dialUssdUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideAppControl(
        settingsRepository: SettingsRepository,
        validateStartupUseCase: ValidateStartupUseCase,
    ): AppControl {
        return DefaultAppControl(
            settingsRepository, validateStartupUseCase
        )
    }

    @Provides
    @Singleton
    fun provideAppRuntimeServices(
        impl: AndroidAppRuntimeServices,
    ): AppRuntimeServices = impl

    @Provides
    @Singleton
    fun provideUserUnlockChecker(
        @ApplicationContext context: Context,
    ): UserUnlockChecker = UserUnlockChecker.from(context)

    @Provides
    @Singleton
    fun provideObserveTransactionStatusUseCase(
        transactionRepository: TransactionRepository,
    ): ObserveTransactionStatusUseCase {
        return ObserveTransactionStatusUseCase(transactionRepository)
    }

    @Provides
    fun provideReadMpesaMessagesUseCase(
        @ApplicationContext context: Context,
        subscriptionIdFetcherUseCase: SubscriptionIdFetcherUseCase,
    ): ReadMpesaMessagesUseCase {
        return ReadMpesaMessagesUseCase(context, subscriptionIdFetcherUseCase)
    }

    @Provides
    fun provideValidateStartupUseCase(
        deviceSettingsRepository: DeviceSettingsRepository,
    ): ValidateStartupUseCase {
        return ValidateStartupUseCase(deviceSettingsRepository)
    }
}
