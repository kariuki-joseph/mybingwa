package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.FailureChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

class BranchingHandler @Inject constructor (
    private val successChain: SuccessChain,
    private val failureChain: FailureChain
) : TransactionHandler {

    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        return when (transaction.status) {
            TransactionStatus.SUCCESS -> successChain.proceed(transaction)
            TransactionStatus.FAILED -> failureChain.proceed(transaction)
            else -> chain.proceed(transaction)
        }
    }
}
