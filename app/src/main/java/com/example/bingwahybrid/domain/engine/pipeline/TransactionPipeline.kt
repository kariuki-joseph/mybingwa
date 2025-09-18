package com.example.bingwahybrid.domain.engine.pipeline

import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.pipeline.handlers.BranchingHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.PreDialHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UssdDialingHandler
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

class TransactionPipeline @Inject constructor(
    preDialHandler: PreDialHandler,
    ussdDialingHandler: UssdDialingHandler,
    branchingHandler: BranchingHandler
) {
    private val pipeline: HandlerChain = PipelineBuilder()
        .addSequential(preDialHandler)
        .addSequential(ussdDialingHandler)
        .addSequential(branchingHandler)
        .build()

    suspend fun execute(transaction: Transaction) {
        pipeline.proceed(transaction)
    }
}
