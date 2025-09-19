package com.example.bingwahybrid.domain.engine.pipeline

import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain

class PipelineBuilder {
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
