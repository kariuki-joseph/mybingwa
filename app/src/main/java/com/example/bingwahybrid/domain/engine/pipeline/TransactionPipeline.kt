package com.example.bingwahybrid.domain.engine.pipeline

import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.pipeline.handlers.BranchingHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.PreDialHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.TransactionStatusClassifier
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UssdDialingHandler
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionContext
import javax.inject.Inject

class TransactionPipeline @Inject constructor(
    preDialHandler: PreDialHandler,
    ussdDialingHandler: UssdDialingHandler,
    transactionStatusClassifier: TransactionStatusClassifier,
    branchingHandler: BranchingHandler
) {
    private val pipeline: HandlerChain = PipelineBuilder()
        .addSequential(preDialHandler)
        .addSequential(ussdDialingHandler)
        .addSequential(transactionStatusClassifier)
        .addSequential(branchingHandler)
        .build()

    suspend fun execute(transaction: Transaction): Transaction? {
        val context = TransactionContext(transaction)
        return pipeline.proceed(context)?.transaction
    }
}

private class PipelineBuilder {
    private val sequentialHandlers = mutableListOf<TransactionHandler>()
    private val parallelHandlers = mutableListOf<TransactionHandler>()

    fun addSequential(handler: TransactionHandler): PipelineBuilder {
        sequentialHandlers += handler
        return this
    }

    fun addParallel(handler: TransactionHandler): PipelineBuilder {
        parallelHandlers += handler
        return this
    }

    fun build(): HandlerChain {
        return HandlerChain(
            sequentialHandlers = sequentialHandlers,
            parallelHandlers = parallelHandlers
        )
    }
}