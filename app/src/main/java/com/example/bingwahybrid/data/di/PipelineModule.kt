package com.example.bingwahybrid.data.di

import android.content.Context
import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.engine.pipeline.TransactionPipeline
import com.example.bingwahybrid.domain.engine.pipeline.chains.FailureChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.TimeoutChain
import com.example.bingwahybrid.domain.engine.pipeline.handlers.AgentCommissionHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.BranchingHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.PreDialHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.RescheduleHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.ResetRetriesHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.RetryHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.TimeoutHandler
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
        settingsRepository: SettingsRepository,
    ): PreDialHandler =
        PreDialHandler(updateTransactionUseCase, settingsRepository)

    @Provides
    @Singleton
    fun provideUssdDialingHandler(
        @ApplicationContext context: Context,
        settingsRepository: SettingsRepository,
        subscriptionIdFetcher: SubscriptionIdFetcherUseCase,
        formatUssdUseCase: FormatUssdUseCase,
        ussdSessionManager: UssdSessionManager,
        ussdStepsRepository: UssdStepsRepository,
    ): UssdDialingHandler = UssdDialingHandler(
        context = context,
        settingsRepository = settingsRepository,
        subscriptionIdFetcher = subscriptionIdFetcher,
        formatUssdUseCase = formatUssdUseCase,
        ussdSessionManager = ussdSessionManager,
        ussdStepsRepository = ussdStepsRepository
    )

    @Provides
    @Singleton
    fun provideTransactionPipeline(
        preDialHandler: PreDialHandler,
        ussdDialingHandler: UssdDialingHandler,
        branchingHandler: BranchingHandler,
    ): TransactionPipeline =
        TransactionPipeline(preDialHandler, ussdDialingHandler, branchingHandler)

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
    ): SuccessChain =
        SuccessChain(
            updateTransactionHandler,
            successAutoReplyHandler,
            agentCommissionHandler
        )

    // ----------- Failure Chain -----------
    @Provides
    @Singleton
    fun provideRescheduleHandler(
        rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    ): RescheduleHandler = RescheduleHandler(rescheduleTransactionUseCase)


    @Provides
    @Singleton
    fun provideResetRetriesHandler(
        transactionRepository: TransactionRepository,
    ): ResetRetriesHandler = ResetRetriesHandler(transactionRepository)

    @Provides
    @Singleton
    fun provideFailureChain(
        updateTransactionHandler: UpdateTransactionHandler,
        rescheduleHandler: RescheduleHandler,
        autoReplyHandler: AutoReplyHandler,
        resetRetriesHandler: ResetRetriesHandler,
    ): FailureChain =
        FailureChain(
            updateTransactionHandler,
            rescheduleHandler,
            autoReplyHandler,
            resetRetriesHandler
        )
    // ----------- Timeout Chain -----------

    @Provides
    @Singleton
    fun provideTimeoutHandler(
        updateTransactionUseCase: UpdateTransactionUseCase,
        transactionRepository: TransactionRepository,
    ): TimeoutHandler =
        TimeoutHandler(updateTransactionUseCase, transactionRepository)

    @Provides
    @Singleton
    fun provideTimeoutChain(
        timeoutHandler: TimeoutHandler,
        rescheduleHandler: RescheduleHandler,
        autoReplyHandler: AutoReplyHandler,
    ): TimeoutChain = TimeoutChain(timeoutHandler, rescheduleHandler, autoReplyHandler)


    @Provides
    @Singleton
    fun provideRetryHandler(
        transactionRepository: TransactionRepository,
    ): RetryHandler = RetryHandler(transactionRepository)

    @Singleton
    @Provides
    fun provideBranchingHandler(
        successChain: SuccessChain,
        failureChain: FailureChain,
    ): BranchingHandler = BranchingHandler(
        successChain = successChain,
        failureChain = failureChain
    )
}
