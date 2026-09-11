package com.onebingwa.app.domain.di

import android.content.Context
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.subscriptions.repository.PaymentRepositoryImpl
import com.onebingwa.app.domain.app_lifecycle.AndroidAppRuntimeServices
import com.onebingwa.app.domain.app_lifecycle.AppRuntimeServices
import com.onebingwa.app.domain.app_lifecycle.DefaultAppControl
import com.onebingwa.app.domain.app_lifecycle.UserUnlockChecker
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.auth.usecase.LoginUserUseCase
import com.onebingwa.app.domain.auth.usecase.LogoutUserUseCase
import com.onebingwa.app.domain.auth.usecase.RegisterUserUseCase
import com.onebingwa.app.domain.auth.usecase.ResendEmailVerificationOtpUseCase
import com.onebingwa.app.domain.auth.usecase.UpdateAgentUseCase
import com.onebingwa.app.domain.auth.usecase.VerifyOtpUseCase
import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import com.onebingwa.app.domain.engine.FormatUssdUseCase
import com.onebingwa.app.domain.engine.advanced.UssdAccessibilityService
import com.onebingwa.app.domain.engine.validation.TransactionValidator
import com.onebingwa.app.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.onebingwa.app.domain.messaging.usecase.SendSmsUseCase
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.domain.portal.TransactionRelay
import com.onebingwa.app.domain.statistics.repository.AgentCommissionRepository
import com.onebingwa.app.domain.settings.repository.AuthorizedSenderRepository
import com.onebingwa.app.domain.settings.repository.AutoReplyRepository
import com.onebingwa.app.domain.statistics.repository.CommissionRateRepository
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.settings.repository.DeviceSettingsRepository
import com.onebingwa.app.domain.transactions.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.subscriptions.repository.PaymentRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.statistics.repository.StatisticsRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionPackageRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.services.ConnectIdScheduler
import com.onebingwa.app.domain.sitelink.repository.SiteLinkRepository
import com.onebingwa.app.domain.sitelink.usecase.DeleteSiteLinkOfferUseCase
import com.onebingwa.app.domain.sitelink.usecase.DeleteSiteLinkUseCase
import com.onebingwa.app.domain.sitelink.usecase.GetSiteLinkUseCase
import com.onebingwa.app.domain.sitelink.usecase.RequestSiteLinkUseCase
import com.onebingwa.app.domain.sitelink.usecase.UpdateSiteLinkUseCase
import com.onebingwa.app.domain.sms.usecases.CreateSmsTransactionUseCase
import com.onebingwa.app.domain.sms.usecases.ReadMpesaMessagesUseCase
import com.onebingwa.app.domain.sms.usecases.ValidateMessageUseCase
import com.onebingwa.app.domain.socket.SocketService
import com.onebingwa.app.domain.statistics.usecase.GetCommissionForDatesUseCase
import com.onebingwa.app.domain.statistics.usecase.IncrementAgentCommissionUseCase
import com.onebingwa.app.domain.statistics.usecase.IncrementCustomerBalanceUseCase
import com.onebingwa.app.domain.usecase.ActivateSiteLinkUseCase
import com.onebingwa.app.domain.transactions.usecases.CreateTransactionUseCase
import com.onebingwa.app.domain.customers.usecases.DecrementCustomerBalanceUseCase
import com.onebingwa.app.domain.transactions.usecases.DeleteTransactionUseCase
import com.onebingwa.app.domain.transactions.usecases.DialPausedTransactionsUseCase
import com.onebingwa.app.domain.transactions.usecases.DialSkippedTransactionsUseCase
import com.onebingwa.app.domain.usecase.GetAutoRepliesUseCase
import com.onebingwa.app.domain.usecase.GetCommissionUseCase
import com.onebingwa.app.domain.customers.usecases.GetCustomerBalanceUseCase
import com.onebingwa.app.domain.customers.usecases.GetCustomersUseCase
import com.onebingwa.app.domain.transactions.usecases.GetLastTransactionForCustomerUseCase
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.transactions.usecases.GetTransactionUseCase
import com.onebingwa.app.domain.customers.usecases.GetTransactionsForCustomerUseCase
import com.onebingwa.app.domain.transactions.usecases.GetTransactionsForPeriodUseCase
import com.onebingwa.app.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.domain.transactions.usecases.ObserveTransactionsUseCase
import com.onebingwa.app.domain.usecase.PermissionHandlerUseCase
import com.onebingwa.app.domain.usecase.RefreshCommissionRatesUseCase
import com.onebingwa.app.domain.transactions.usecases.RescheduleTransactionUseCase
import com.onebingwa.app.domain.transactions.usecases.RetryTransactionUseCase
import com.onebingwa.app.sim.domain.SimCardService
import com.onebingwa.app.domain.usecase.SubscriptionIdFetcherUseCase
import com.onebingwa.app.domain.transactions.usecases.UpdateTransactionUseCase
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.domain.usecase.customer.DeleteCustomerUseCase
import com.onebingwa.app.domain.usecase.customer.UpdateCustomerInfoUseCase
import com.onebingwa.app.domain.usecase.subscriptions.GetSubscriptionPackageUseCase
import com.onebingwa.app.domain.usecase.subscriptions.GetSubscriptionPackagesUseCase
import com.onebingwa.app.domain.validation.usecase.ValidateStartupUseCase
import com.onebingwa.app.infrastructure.messaging.FcmTokenRegistrationHelper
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
        centrifugoPort: CentrifugoPort,
    ): LogoutUserUseCase {
        return LogoutUserUseCase(
            settingsRepository,
            tokenRepository,
            authRepository,
            socketService,
            appControl,
            centrifugoPort,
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
        authorizedSenderRepository: AuthorizedSenderRepository,
    ): ValidateMessageUseCase {
        return ValidateMessageUseCase(authorizedSenderRepository)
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
        airtimeDiff: AirtimeBalanceDiff,
    ): UpdateTransactionUseCase {
        return UpdateTransactionUseCase(
            transactionRepository,
            ongoingTransactionsRepository,
            statisticsRepository,
            transactionRelay,
            transitionPolicy,
            airtimeDiff,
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
        offerRepository: OfferStorePort,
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
        workerCredentials: WorkerCredentialPort,
    ): SendAutoReplyMessageUseCase {
        return SendAutoReplyMessageUseCase(
            autoReplyRepository,
            sendSmsUseCase,
            workerCredentials,
        )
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