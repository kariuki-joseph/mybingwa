package com.example.bingwahybrid.domain.di

import android.content.Context
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.subscriptions.repository.PaymentRepositoryImpl
import com.example.bingwahybrid.domain.app_lifecycle.AppLifecycleManager
import com.example.bingwahybrid.domain.app_lifecycle.DefaultAppControl
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.auth.usecase.LoginUserUseCase
import com.example.bingwahybrid.domain.auth.usecase.LogoutUserUseCase
import com.example.bingwahybrid.domain.auth.usecase.RegisterUserUseCase
import com.example.bingwahybrid.domain.auth.usecase.ResendEmailVerificationOtpUseCase
import com.example.bingwahybrid.domain.auth.usecase.UpdateAgentUseCase
import com.example.bingwahybrid.domain.auth.usecase.VerifyOtpUseCase
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.engine.advanced.UssdAccessibilityService
import com.example.bingwahybrid.domain.engine.validation.TransactionValidator
import com.example.bingwahybrid.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.messaging.usecase.SendSmsUseCase
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.statistics.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.settings.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.settings.repository.AutoReplyRepository
import com.example.bingwahybrid.domain.statistics.repository.CommissionRateRepository
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.settings.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.transactions.guards.TransactionStatusTransitionPolicy
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.subscriptions.repository.PaymentRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.statistics.repository.StatisticsRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.services.ConnectIdScheduler
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.sitelink.usecase.DeleteSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.DeleteSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.GetSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.RequestSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.UpdateSiteLinkUseCase
import com.example.bingwahybrid.domain.sms.usecases.CreateSmsTransactionUseCase
import com.example.bingwahybrid.domain.sms.usecases.ReadMpesaMessagesUseCase
import com.example.bingwahybrid.domain.sms.usecases.ValidateMessageUseCase
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.statistics.usecase.GetCommissionForDatesUseCase
import com.example.bingwahybrid.domain.statistics.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.statistics.usecase.IncrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.ActivateSiteLinkUseCase
import com.example.bingwahybrid.domain.transactions.usecases.CreateTransactionUseCase
import com.example.bingwahybrid.domain.customers.usecases.DecrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.transactions.usecases.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.DialPausedTransactionsUseCase
import com.example.bingwahybrid.domain.transactions.usecases.DialSkippedTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.GetAutoRepliesUseCase
import com.example.bingwahybrid.domain.usecase.GetCommissionUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetCustomerBalanceUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetCustomersUseCase
import com.example.bingwahybrid.domain.transactions.usecases.GetLastTransactionForCustomerUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.transactions.usecases.GetTransactionUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetTransactionsForCustomerUseCase
import com.example.bingwahybrid.domain.transactions.usecases.GetTransactionsForPeriodUseCase
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.PermissionHandlerUseCase
import com.example.bingwahybrid.domain.usecase.RefreshCommissionRatesUseCase
import com.example.bingwahybrid.domain.transactions.usecases.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.usecase.customer.DeleteCustomerUseCase
import com.example.bingwahybrid.domain.usecase.customer.UpdateCustomerInfoUseCase
import com.example.bingwahybrid.domain.usecase.subscriptions.GetSubscriptionPackageUseCase
import com.example.bingwahybrid.domain.usecase.subscriptions.GetSubscriptionPackagesUseCase
import com.example.bingwahybrid.domain.validation.usecase.ValidateStartupUseCase
import com.example.bingwahybrid.infrastructure.messaging.FcmTokenRegistrationHelper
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
    fun providePaymentRepository(
        apiService: ApiService,
        settingsRepository: SettingsRepository,
    ): PaymentRepository {
        return PaymentRepositoryImpl(apiService, settingsRepository)
    }

    @Provides
    @Singleton
    fun provideRegisterUserUseCase(authRepository: AuthRepository): RegisterUserUseCase {
        return RegisterUserUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideLoginUserUseCase(
        authRepository: AuthRepository,
        settingsRepository: SettingsRepository,
        tokenRepository: TokenRepository,
        socketService: SocketService,
        connectIdScheduler: ConnectIdScheduler,
        fcmTokenRegistrationHelper: FcmTokenRegistrationHelper
    ): LoginUserUseCase {
        return LoginUserUseCase(
            authRepository,
            settingsRepository,
            tokenRepository,
            socketService,
            connectIdScheduler,
            fcmTokenRegistrationHelper
        )
    }

    @Provides
    @Singleton
    fun provideVerifyOtpUseCase(
        settingsRepository: SettingsRepository,
        authRepository: AuthRepository,
        connectIdScheduler: ConnectIdScheduler,
        tokenRepository: TokenRepository
    ): VerifyOtpUseCase {
        return VerifyOtpUseCase(
            settingsRepository,
            authRepository,
            connectIdScheduler,
            tokenRepository
        )
    }

    @Provides
    @Singleton
    fun provideResendEmailVerificationOtpUseCase(authRepository: AuthRepository): ResendEmailVerificationOtpUseCase {
        return ResendEmailVerificationOtpUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideLogoutUserUseCase(
        settingsRepository: SettingsRepository,
        tokenRepository: TokenRepository,
        authRepository: AuthRepository,
        socketService: SocketService,
        appControl: AppControl,
    ): LogoutUserUseCase {
        return LogoutUserUseCase(
            settingsRepository,
            tokenRepository,
            authRepository,
            socketService,
            appControl,
        )
    }

    @Provides
    @Singleton
    fun provideObserveTransactionsUseCase(
        transactionRepository: TransactionRepository,
    ): ObserveTransactionsUseCase {
        return ObserveTransactionsUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideValidateMessageUseCase(
        settingsRepository: SettingsRepository,
        authorizedSenderRepository: AuthorizedSenderRepository,
    ): ValidateMessageUseCase {
        return ValidateMessageUseCase(settingsRepository, authorizedSenderRepository)
    }

    @Provides
    @Singleton
    fun provideGetOrCreateCustomerUseCase(customerRepository: CustomerRepository): GetOrCreateCustomerUseCase {
        return GetOrCreateCustomerUseCase(customerRepository)
    }

    @Provides
    @Singleton
    fun provideCreateSmsTransactionUseCase(
        transactionRepository: TransactionRepository,
        customerRepository: CustomerRepository,
        transactionRelay: TransactionRelay
    ): CreateSmsTransactionUseCase {
        return CreateSmsTransactionUseCase(
            transactionRepository,
            customerRepository,
            transactionRelay
        )
    }

    @Provides
    @Singleton
    fun provideDialUssdUseCase(
        @ApplicationContext context: Context,
        validators: Set<@JvmSuppressWildcards TransactionValidator>,
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        updateTransactionUseCase: UpdateTransactionUseCase
    ): DialUssdUseCase {
        return DialUssdUseCase(
            context = context,
            validators = validators,
            transactionRepository = transactionRepository,
            ongoingTransactionsRepository = ongoingTransactionsRepository,
            updateTransactionUseCase = updateTransactionUseCase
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
    ): SubscriptionIdFetcherUseCase {
        return SubscriptionIdFetcherUseCase(context, settingsRepository)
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
        customerRepository: CustomerRepository,
        transactionRelay: TransactionRelay,
    ): CreateTransactionUseCase {
        return CreateTransactionUseCase(
            transactionRepository, customerRepository, transactionRelay
        )
    }

    @Provides
    @Singleton
    fun provideDecrementCustomerBalanceUseCase(customerRepository: CustomerRepository): DecrementCustomerBalanceUseCase {
        return DecrementCustomerBalanceUseCase(customerRepository)
    }

    @Provides
    @Singleton
    fun provideIncrementCustomerBalanceUseCase(customerRepository: CustomerRepository): IncrementCustomerBalanceUseCase {
        return IncrementCustomerBalanceUseCase(customerRepository)
    }

    @Provides
    @Singleton
    fun provideGetCustomerBalanceUseCase(customerRepository: CustomerRepository): GetCustomerBalanceUseCase {
        return GetCustomerBalanceUseCase(customerRepository)
    }

    @Provides
    @Singleton
    fun provideGetCommissionUseCase(commissionRateRepository: CommissionRateRepository): GetCommissionUseCase {
        return GetCommissionUseCase(commissionRateRepository)
    }

    @Provides
    @Singleton
    fun provideRefreshCommissionRatesUseCase(commissionRateRepository: CommissionRateRepository): RefreshCommissionRatesUseCase {
        return RefreshCommissionRatesUseCase(commissionRateRepository)
    }

    @Provides
    @Singleton
    fun provideGetCommissionTodayUseCase(agentCommissionRateRepository: AgentCommissionRepository): GetCommissionForDatesUseCase {
        return GetCommissionForDatesUseCase(agentCommissionRateRepository)
    }

    @Provides
    @Singleton
    fun provideRequestSiteLinkUseCase(siteLinkRepository: SiteLinkRepository): RequestSiteLinkUseCase {
        return RequestSiteLinkUseCase(siteLinkRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateSiteLinkUseCase(siteLinkRepository: SiteLinkRepository): UpdateSiteLinkUseCase {
        return UpdateSiteLinkUseCase(siteLinkRepository)
    }

    @Provides
    @Singleton
    fun provideGetSiteLinkUseCase(siteLinkRepository: SiteLinkRepository): GetSiteLinkUseCase {
        return GetSiteLinkUseCase(siteLinkRepository)
    }

    @Provides
    @Singleton
    fun provideGetTransactionsForPeriodUseCase(transactionRepository: TransactionRepository): GetTransactionsForPeriodUseCase {
        return GetTransactionsForPeriodUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideGetTransactionsForCustomerUseCase(transactionRepository: TransactionRepository): GetTransactionsForCustomerUseCase {
        return GetTransactionsForCustomerUseCase(transactionRepository)
    }

    @Provides
    @Singleton
    fun provideGetCustomersUseCase(customerRepository: CustomerRepository): GetCustomersUseCase {
        return GetCustomersUseCase(customerRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteTransactionUseCase(
        @ApplicationContext context: Context,
        transactionRepository: TransactionRepository,
        ongoingTransactionsRepository: OngoingTransactionsRepository,
        transactionRelay: TransactionRelay,
    ): DeleteTransactionUseCase {
        return DeleteTransactionUseCase(
            context,
            transactionRepository,
            ongoingTransactionsRepository,
            transactionRelay,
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
        statisticsRepository: StatisticsRepository,
        transactionRelay: TransactionRelay,
        transitionPolicy: TransactionStatusTransitionPolicy,
    ): UpdateTransactionUseCase {
        return UpdateTransactionUseCase(
            transactionRepository,
            ongoingTransactionsRepository,
            statisticsRepository,
            transactionRelay,
            transitionPolicy,
        )
    }

    @Provides
    @Singleton
    fun provideUpdateAgentUseCase(authRepository: AuthRepository): UpdateAgentUseCase {
        return UpdateAgentUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteSiteLinkOfferUseCase(
        offerRepository: OfferRepository,
    ): DeleteSiteLinkOfferUseCase {
        return DeleteSiteLinkOfferUseCase(offerRepository)
    }

    @Provides
    @Singleton
    fun provideGetSubscriptionPackagesUseCase(subscriptionPackageRepository: SubscriptionPackageRepository): GetSubscriptionPackagesUseCase {
        return GetSubscriptionPackagesUseCase(subscriptionPackageRepository)
    }

    @Provides
    @Singleton
    fun provideGetSubscriptionUseCase(subscriptionPackageRepository: SubscriptionPackageRepository): GetSubscriptionPackageUseCase {
        return GetSubscriptionPackageUseCase(subscriptionPackageRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateCustomerInfoUseCase(customerRepository: CustomerRepository): UpdateCustomerInfoUseCase {
        return UpdateCustomerInfoUseCase(customerRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteCustomerUseCase(
        customerRepository: CustomerRepository,
        transactionRepository: TransactionRepository,
    ): DeleteCustomerUseCase {
        return DeleteCustomerUseCase(customerRepository, transactionRepository)
    }

    @Provides
    @Singleton
    fun provideActivateSiteLinkUseCase(
        siteLinkRepository: SiteLinkRepository,
    ): ActivateSiteLinkUseCase {
        return ActivateSiteLinkUseCase(siteLinkRepository)
    }

    @Provides
    @Singleton
    fun provideIncrementAgentCommissionUseCase(
        agentCommissionRepository: AgentCommissionRepository,
    ): IncrementAgentCommissionUseCase {
        return IncrementAgentCommissionUseCase(agentCommissionRepository)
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
    fun provideSendAutoReplyMessageUseCase(
        autoReplyRepository: AutoReplyRepository,
        sendSmsUseCase: SendSmsUseCase,
    ): SendAutoReplyMessageUseCase {
        return SendAutoReplyMessageUseCase(autoReplyRepository, sendSmsUseCase)
    }

    @Provides
    @Singleton
    fun provideGetAutoRepliesUseCase(
        autoReplyRepository: AutoReplyRepository,
    ): GetAutoRepliesUseCase {
        return GetAutoRepliesUseCase(autoReplyRepository)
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
        transactionRelay: TransactionRelay,
    ): RescheduleTransactionUseCase {
        return RescheduleTransactionUseCase(
            context,
            transactionRepository,
            ongoingTransactionsRepository,
            updateTransactionUseCase,
            dialUssdUseCase,
            transactionRelay,
        )
    }

    @Provides
    @Singleton
    fun provideDeleteSiteLinkUseCase(
        siteLinkRepository: SiteLinkRepository,
    ): DeleteSiteLinkUseCase {
        return DeleteSiteLinkUseCase(siteLinkRepository)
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
        tokenRepository: TokenRepository
    ): ValidateStartupUseCase {
        return ValidateStartupUseCase(deviceSettingsRepository, tokenRepository)
    }
}