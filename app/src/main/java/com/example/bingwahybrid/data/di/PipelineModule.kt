package com.example.bingwahybrid.data.di

import android.content.Context
import com.example.bingwahybrid.domain.engagebot.usecase.StartEngageBotForTransactionUseCase
import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.engine.pipeline.TransactionPipeline
import com.example.bingwahybrid.domain.engine.pipeline.chains.AlreadyRecommendedChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.ExternalRetryChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.FailureChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.InternalRetryChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.TimeoutChain
import com.example.bingwahybrid.domain.engine.pipeline.handlers.AgentCommissionHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.AlreadyRecommendedHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.BranchingHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.ExternalRetryHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.InternalRetryHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.PreDialHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.TimeoutHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.TransactionStatusClassifier
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UpdateTransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UssdDialingHandler
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.statistics.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PipelineModule {

    // ----------- Core Pipeline -----------

    @Provides
    @Singleton
    fun providePreDialHandler(
        updateTransactionUseCase: UpdateTransactionUseCase,
        formatUssdUseCase: FormatUssdUseCase,
        ussdSessionManager: UssdSessionManager
    ): PreDialHandler =
        PreDialHandler(updateTransactionUseCase, formatUssdUseCase, ussdSessionManager)

    @Provides
    @Singleton
    fun provideUssdDialingHandler(
        @ApplicationContext context: Context,
        settingsRepository: SettingsRepository,
        subscriptionIdFetcher: SubscriptionIdFetcherUseCase,
        ussdSessionManager: UssdSessionManager,
        ussdStepsRepository: UssdStepsRepository,
    ): UssdDialingHandler = UssdDialingHandler(
        context = context,
        settingsRepository = settingsRepository,
        subscriptionIdFetcher = subscriptionIdFetcher,
        ussdSessionManager = ussdSessionManager,
        ussdStepsRepository = ussdStepsRepository
    )

    @Provides
    @Singleton
    fun provideTransactionPipeline(
        preDialHandler: PreDialHandler,
        ussdDialingHandler: UssdDialingHandler,
        transactionStatusClassifier: TransactionStatusClassifier,
        branchingHandler: BranchingHandler,
    ): TransactionPipeline = TransactionPipeline(
        preDialHandler, ussdDialingHandler, transactionStatusClassifier, branchingHandler
    )

    @Provides
    @Singleton
    fun provideUpdateTransactionHandler(
        updateTransactionUseCase: UpdateTransactionUseCase,
    ): UpdateTransactionHandler = UpdateTransactionHandler(updateTransactionUseCase)
    // ----------- Success Chain -----------

    @Provides
    @Singleton
    fun provideAgentCommissionHandler(
        incrementAgentCommissionUseCase: IncrementAgentCommissionUseCase,
    ): AgentCommissionHandler = AgentCommissionHandler(incrementAgentCommissionUseCase)

    @Provides
    @Singleton
    fun provideAutoReplyHandler(
        sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
    ): AutoReplyHandler = AutoReplyHandler(sendAutoReplyMessageUseCase)


    @Provides
    @Singleton
    fun provideSuccessChain(
        updateTransactionHandler: UpdateTransactionHandler,
        successAutoReplyHandler: AutoReplyHandler,
        agentCommissionHandler: AgentCommissionHandler,
    ): SuccessChain = SuccessChain(
        updateTransactionHandler, successAutoReplyHandler, agentCommissionHandler
    )

    // ----------- Failure Chain -----------

    @Provides
    @Singleton
    fun provideInternalRetryHandler(
        transactionRepository: TransactionRepository,
        settingsRepository: SettingsRepository
    ): InternalRetryHandler = InternalRetryHandler(transactionRepository, settingsRepository)

    @Provides
    @Singleton
    fun provideExternalRetryHandler(
        rescheduleTransactionUseCase: RescheduleTransactionUseCase,
        updateTransactionUseCase: UpdateTransactionUseCase
    ): ExternalRetryHandler =
        ExternalRetryHandler(rescheduleTransactionUseCase, updateTransactionUseCase)


    @Provides
    @Singleton
    fun provideFailureChain(
        updateTransactionHandler: UpdateTransactionHandler,
        autoReplyHandler: AutoReplyHandler,
    ): FailureChain = FailureChain(
        updateTransactionHandler, autoReplyHandler
    )
    // ----------- Timeout Chain -----------

    @Provides
    @Singleton
    fun provideInternalRetryChain(
        internalRetryHandler: InternalRetryHandler,
    ): InternalRetryChain = InternalRetryChain(internalRetryHandler)

    @Provides
    @Singleton
    fun provideExternalRetryChain(
        externalRetryHandler: ExternalRetryHandler,
        autoReplyHandler: AutoReplyHandler,
    ): ExternalRetryChain = ExternalRetryChain(externalRetryHandler, autoReplyHandler)

    @Provides
    @Singleton
    fun provideTimeoutHandler(
        updateTransactionUseCase: UpdateTransactionUseCase,
        settingsRepository: SettingsRepository,
        ussdStepsRepository: UssdStepsRepository,
        ussdSessionManager: UssdSessionManager,
    ): TimeoutHandler = TimeoutHandler(
        updateTransactionUseCase, settingsRepository, ussdStepsRepository, ussdSessionManager
    )

    @Provides
    @Singleton
    fun provideTimeoutChain(
        timeoutHandler: TimeoutHandler,
        externalRetryHandler: ExternalRetryHandler,
        autoReplyHandler: AutoReplyHandler,
    ): TimeoutChain = TimeoutChain(timeoutHandler, externalRetryHandler, autoReplyHandler)

    @Provides
    @Singleton
    fun provideAlreadyRecommendedChain(
        alreadyRecommendedHandler: AlreadyRecommendedHandler,
        autoReplyHandler: AutoReplyHandler,
    ): AlreadyRecommendedChain =
        AlreadyRecommendedChain(alreadyRecommendedHandler, autoReplyHandler)

    @Singleton
    @Provides
    fun provideBranchingHandler(
        successChain: SuccessChain,
        failureChain: FailureChain,
        internalRetryChain: InternalRetryChain,
        externalRetryChain: ExternalRetryChain,
        alreadyRecommendedChain: AlreadyRecommendedChain,
    ): BranchingHandler = BranchingHandler(
        successChain = successChain,
        failureChain = failureChain,
        internalRetryChain = internalRetryChain,
        externalRetryChain = externalRetryChain,
        alreadyRecommendedChain = alreadyRecommendedChain
    )

    @Provides
    @Singleton
    fun provideTransactionStatusClassifier(): TransactionStatusClassifier =
        TransactionStatusClassifier()


    @Provides
    @Singleton
    fun provideAlreadyRecommendedHandler(
        rescheduleTransactionUseCase: RescheduleTransactionUseCase,
        updateTransactionUseCase: UpdateTransactionUseCase,
        startEngageBotForTransactionUseCase: StartEngageBotForTransactionUseCase
    ): AlreadyRecommendedHandler =
        AlreadyRecommendedHandler(
            rescheduleTransactionUseCase,
            updateTransactionUseCase,
            startEngageBotForTransactionUseCase
        )
}
