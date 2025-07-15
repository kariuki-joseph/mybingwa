package com.example.bingwahybrid.domain.di

import android.content.Context
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.repository.PaymentRepositoryImpl
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.repository.AutoReplyRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.CommissionRateRepository
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.DefaultAppControl
import com.example.bingwahybrid.domain.services.DefaultMessageExtractor
import com.example.bingwahybrid.domain.services.SiteLinkMessageExtractor
import com.example.bingwahybrid.domain.services.SmsProcessor
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.services.TillMessageExtractor
import com.example.bingwahybrid.domain.services.UssdAccessibilityService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import com.example.bingwahybrid.domain.usecase.ActivateSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.AddOfferUseCase
import com.example.bingwahybrid.domain.usecase.AddSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.usecase.AddSubscriptionUseCase
import com.example.bingwahybrid.domain.usecase.CreateSmsTransactionUseCase
import com.example.bingwahybrid.domain.usecase.CreateTransactionUseCase
import com.example.bingwahybrid.domain.usecase.DecrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.DeleteSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.usecase.DeleteSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.usecase.DialPausedTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.DialSkippedTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetAutoRepliesUseCase
import com.example.bingwahybrid.domain.usecase.GetCommissionForDatesUseCase
import com.example.bingwahybrid.domain.usecase.GetCommissionUseCase
import com.example.bingwahybrid.domain.usecase.GetCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.GetCustomersUseCase
import com.example.bingwahybrid.domain.usecase.GetLastTransactionForCustomerUseCase
import com.example.bingwahybrid.domain.usecase.GetOfferByPriceUseCase
import com.example.bingwahybrid.domain.usecase.GetOffersUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.GetSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.GetSubscriptionPlansUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionsForCustomerUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionsForPeriodUseCase
import com.example.bingwahybrid.domain.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.usecase.IncrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.LoginUserUseCase
import com.example.bingwahybrid.domain.usecase.LogoutUserUseCase
import com.example.bingwahybrid.domain.usecase.ObserveOffersUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.PermissionHandlerUseCase
import com.example.bingwahybrid.domain.usecase.ReadMpesaMessagesUseCase
import com.example.bingwahybrid.domain.usecase.RefreshCommissionRatesUseCase
import com.example.bingwahybrid.domain.usecase.RegisterUserUseCase
import com.example.bingwahybrid.domain.usecase.RequestSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.usecase.ResendEmailVerificationOtpUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.SendSmsUseCase
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import com.example.bingwahybrid.domain.usecase.UpdateAgentUseCase
import com.example.bingwahybrid.domain.usecase.UpdateSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.usecase.ValidateMessageUseCase
import com.example.bingwahybrid.domain.usecase.VerifyOtpUseCase
import com.example.bingwahybrid.domain.usecase.customer.DeleteCustomerUseCase
import com.example.bingwahybrid.domain.usecase.customer.SaveContactToPhoneBookUseCase
import com.example.bingwahybrid.domain.usecase.customer.UpdateCustomerInfoUseCase
import com.example.bingwahybrid.domain.usecase.portal.TransactionRelay
import com.example.bingwahybrid.domain.usecase.sitelink.SyncSiteLinkOffersUseCase
import com.example.bingwahybrid.domain.usecase.socket.ObserveWebsocketMessages
import com.example.bingwahybrid.domain.usecase.subscriptions.GetSubscriptionPackageUseCase
import com.example.bingwahybrid.domain.usecase.subscriptions.GetSubscriptionPackagesUseCase
import com.example.bingwahybrid.domain.usecase.validation.ValidateStartupUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    @Provides
    @Singleton
    @Named("mpesaMessageExtractor")
    fun provideMessageExtractor(): MessageExtractor {
        return DefaultMessageExtractor()
    }

    @Provides
    @Singleton
    @Named("tillMessageExtractor")
    fun provideTillMessageExtractor(): MessageExtractor {
        return TillMessageExtractor()
    }

    @Provides
    @Singleton
    @Named("siteLinkMessageExtractor")
    fun provideSiteLinkMessageExtractor(): MessageExtractor {
        return SiteLinkMessageExtractor()
    }


    @Provides
    @Singleton
    fun provideSmsProcessor(
        validateMessageUseCase: ValidateMessageUseCase,
        getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
        extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
        getOfferByPriceUseCase: GetOfferByPriceUseCase,
        createTransactionUseCase: CreateSmsTransactionUseCase,
        dialUssdUseCase: DialUssdUseCase,
        sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
        getLastTransactionForCustomerUseCase: GetLastTransactionForCustomerUseCase,
        appControl: AppControl,
        updateTransactionUseCase: UpdateTransactionUseCase,
        balanceRepository: BalanceRepository,
        saveContactToPhoneBookUseCase: SaveContactToPhoneBookUseCase,
        retryTransactionUseCase: RetryTransactionUseCase,
        transactionRelay: TransactionRelay,
    ): SmsProcessor {
        return SmsProcessor(
            validateMessageUseCase,
            getOrCreateCustomerUseCase,
            extractMessageDetailsUseCase,
            getOfferByPriceUseCase,
            createTransactionUseCase,
            dialUssdUseCase,
            sendAutoReplyMessageUseCase,
            getLastTransactionForCustomerUseCase,
            appControl,
            updateTransactionUseCase,
            balanceRepository,
            saveContactToPhoneBookUseCase,
            retryTransactionUseCase,
            transactionRelay
        )
    }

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
    fun provideAddOfferUseCase(offerRepository: OfferRepository): AddOfferUseCase {
        return AddOfferUseCase(offerRepository)
    }

    @Provides
    @Singleton
    fun provideObserveOffersUseCase(offerRepository: OfferRepository): ObserveOffersUseCase {
        return ObserveOffersUseCase(offerRepository)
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
    ): LoginUserUseCase {
        return LoginUserUseCase(authRepository, settingsRepository)
    }

    @Provides
    @Singleton
    fun provideVerifyOtpUseCase(
        settingsRepository: SettingsRepository,
        authRepository: AuthRepository,
    ): VerifyOtpUseCase {
        return VerifyOtpUseCase(settingsRepository, authRepository)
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
        authRepository: AuthRepository,
        siteLinkRepository: SiteLinkRepository,
        appControl: AppControl,
    ): LogoutUserUseCase {
        return LogoutUserUseCase(settingsRepository, authRepository, siteLinkRepository, appControl)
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
    fun provideExtractMessageDetailsUseCase(
        @Named("mpesaMessageExtractor") mpesaMessageExtractor: MessageExtractor,
        @Named("tillMessageExtractor") tillMessagesExtractor: MessageExtractor,
        @Named("siteLinkMessageExtractor") siteLinkMessageExtractor: MessageExtractor,
    ): ExtractMessageDetailsUseCase {
        return ExtractMessageDetailsUseCase(
            mpesaMessageExtractor,
            tillMessagesExtractor,
            siteLinkMessageExtractor
        )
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
    ): CreateSmsTransactionUseCase {
        return CreateSmsTransactionUseCase(transactionRepository, customerRepository)
    }

    @Provides
    @Singleton
    fun provideDialUssdUseCase(
        @ApplicationContext context: Context,
        permissionHandler: PermissionHandlerUseCase,
        transactionRepository: TransactionRepository,
        subscriptionPlanRepository: SubscriptionPlanRepository,
        updateTransactionUseCase: UpdateTransactionUseCase,
        settingsRepository: SettingsRepository,
        accessibilityRepository: AccessibilityRepository,
        deviceSettingsRepository: DeviceSettingsRepository,
        sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
    ): DialUssdUseCase {
        return DialUssdUseCase(
            context,
            permissionHandler,
            transactionRepository,
            subscriptionPlanRepository,
            updateTransactionUseCase,
            settingsRepository,
            accessibilityRepository,
            deviceSettingsRepository,
            sendAutoReplyMessageUseCase,
        )
    }

    @Provides
    @Singleton
    fun provideUssdAccessibilityService(): UssdAccessibilityService {
        return UssdAccessibilityService()
    }

    @Provides
    @Singleton
    fun provideGetOfferByPriceUseCase(offerRepository: OfferRepository): GetOfferByPriceUseCase {
        return GetOfferByPriceUseCase(offerRepository)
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
        transactionRelay: TransactionRelay
    ): CreateTransactionUseCase {
        return CreateTransactionUseCase(
            transactionRepository,
            customerRepository,
            transactionRelay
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
        transactionRelay: TransactionRelay,
    ): DeleteTransactionUseCase {
        return DeleteTransactionUseCase(context, transactionRepository, transactionRelay)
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
        statisticsRepository: StatisticsRepository,
        transactionRelay: TransactionRelay,
    ): UpdateTransactionUseCase {
        return UpdateTransactionUseCase(
            transactionRepository,
            statisticsRepository,
            transactionRelay
        )
    }

    @Provides
    @Singleton
    fun provideGetOffersUseCase(offerRepository: OfferRepository): GetOffersUseCase {
        return GetOffersUseCase(offerRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateAgentUseCase(authRepository: AuthRepository): UpdateAgentUseCase {
        return UpdateAgentUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideAddSiteLinkOfferUseCase(
        siteLinkRepository: SiteLinkRepository,
        offerRepository: OfferRepository,
    ): AddSiteLinkOfferUseCase {
        return AddSiteLinkOfferUseCase(siteLinkRepository, offerRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteSiteLinkOfferUseCase(
        siteLinkRepository: SiteLinkRepository,
        offerRepository: OfferRepository,
    ): DeleteSiteLinkOfferUseCase {
        return DeleteSiteLinkOfferUseCase(siteLinkRepository, offerRepository)
    }

    @Provides
    @Singleton
    fun provideGetSubscriptionPackagesUseCase(subscriptionPackageRepository: SubscriptionPackageRepository): GetSubscriptionPackagesUseCase {
        return GetSubscriptionPackagesUseCase(subscriptionPackageRepository)
    }

    @Provides
    @Singleton
    fun provideGetSubscriptionPlansUseCase(subscriptionPlanRepository: SubscriptionPlanRepository): GetSubscriptionPlansUseCase {
        return GetSubscriptionPlansUseCase(subscriptionPlanRepository)
    }

    @Provides
    @Singleton
    fun provideGetSubscriptionUseCase(subscriptionPackageRepository: SubscriptionPackageRepository): GetSubscriptionPackageUseCase {
        return GetSubscriptionPackageUseCase(subscriptionPackageRepository)
    }

    @Provides
    @Singleton
    fun provideObserveMessagesUseCase(socketService: SocketService): ObserveWebsocketMessages {
        return ObserveWebsocketMessages(socketService)
    }

    @Provides
    @Singleton
    fun provideAddSubscriptionUseCase(
        subscriptionPlanRepository: SubscriptionPlanRepository,
    ): AddSubscriptionUseCase {
        return AddSubscriptionUseCase(subscriptionPlanRepository)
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
        @ApplicationContext context: Context,
    ): RetryTransactionUseCase {
        return RetryTransactionUseCase(
            updateTransactionUseCase,
            dialUssdUseCase,
            transactionRepository,
            context
        )
    }

    @Provides
    @Singleton
    fun provideRescheduleTransactionUseCase(
        createTransactionUseCase: CreateTransactionUseCase,
        deleteTransactionUseCase: DeleteTransactionUseCase,
        dialUssdUseCase: DialUssdUseCase,
        transactionRepository: TransactionRepository,
        transactionRelay: TransactionRelay
    ): RescheduleTransactionUseCase {
        return RescheduleTransactionUseCase(
            createTransactionUseCase,
            deleteTransactionUseCase,
            dialUssdUseCase,
            transactionRepository,
            transactionRelay
        )
    }

    @Provides
    @Singleton
    fun provideDeleteSiteLinkUseCase(
        siteLinkRepository: SiteLinkRepository,
        offerRepository: OfferRepository,
    ): DeleteSiteLinkUseCase {
        return DeleteSiteLinkUseCase(siteLinkRepository, offerRepository)
    }

    @Provides
    @Singleton
    fun provideSyncSiteLinkOffersUseCase(
        siteLinkRepository: SiteLinkRepository,
        offerRepository: OfferRepository,
    ): SyncSiteLinkOffersUseCase {
        return SyncSiteLinkOffersUseCase(siteLinkRepository, offerRepository)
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
        dialUssdUseCase: DialUssdUseCase,
    ): DialSkippedTransactionsUseCase {
        return DialSkippedTransactionsUseCase(transactionRepository, dialUssdUseCase)
    }

    @Provides
    @Singleton
    fun provideAppControl(
        @ApplicationContext context: Context,
        settingsRepository: SettingsRepository,
        validateStartupUseCase: ValidateStartupUseCase,
        dialSkippedTransactionsUseCase: DialSkippedTransactionsUseCase,
        dialPausedTransactionsUseCase: DialPausedTransactionsUseCase,
        transactionRepository: TransactionRepository,
    ): AppControl {
        return DefaultAppControl(
            context,
            settingsRepository,
            validateStartupUseCase,
            dialSkippedTransactionsUseCase,
            dialPausedTransactionsUseCase,
            transactionRepository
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
    ): ValidateStartupUseCase {
        return ValidateStartupUseCase(deviceSettingsRepository)
    }

    @Provides
    @Singleton
    fun provideSaveContactToPhoneBookUseCase(
        customerRepository: CustomerRepository,
        settingsRepository: SettingsRepository,
        @ApplicationContext context: Context,
    ): SaveContactToPhoneBookUseCase {
        return SaveContactToPhoneBookUseCase(customerRepository, settingsRepository, context)
    }
}