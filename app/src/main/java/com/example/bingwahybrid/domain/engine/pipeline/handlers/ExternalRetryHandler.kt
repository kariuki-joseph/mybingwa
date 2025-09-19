package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.utils.getTimeAfterMinutes
import com.example.bingwahybrid.domain.utils.isAlreadyRecommendedResponse
import com.example.bingwahybrid.domain.utils.isConnectionProblemResponse
import com.example.bingwahybrid.domain.utils.isOkoaJahaziFailureResponse
import com.example.bingwahybrid.domain.utils.isSQLResponseError
import com.example.bingwahybrid.domain.utils.isServiceUnavailableResponse
import com.example.bingwahybrid.domain.utils.isTryAgainLaterResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class ExternalRetryHandler @Inject constructor(
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
) : TransactionHandler {

    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {

        val excludedTransactionTypes = setOf(
            TransactionType.AIRTIME_BALANCE_CHECK,
            TransactionType.SUBSCRIPTION_RENEWAL
        )

        if (transaction.type in excludedTransactionTypes) {
            return transaction
        }

        val offer = transaction.offer ?: return transaction

        if (isBlockedDataOffer(transaction, transaction.responseMessage)) {
            return transaction.copy(status = TransactionStatus.FAILED)
        }

        if (isBlockedSmsOffer(transaction, transaction.responseMessage)) {
            return transaction.copy(status = TransactionStatus.FAILED)
        }

        // stop if max retries already reached
        if (transaction.externalRetries >= offer.numberOfRetries) {

            val updated = transaction.copy(
                status = TransactionStatus.FAILED,
                responseMessage = "Failed after ${transaction.externalRetries} retries. \n${transaction.responseMessage}"
            )

            updateTransactionUseCase(updated)

            return updated
        }

        // prepare incremented transaction for retries
        val incremented = transaction.copy(
            externalRetries = transaction.externalRetries + 1
        )

        if (isAlreadyRecommendedResponse(transaction.responseMessage)) {
            if (!offer.autoReschedule) {
                return transaction
            }

            val time = LocalTime.parse(
                offer.autoRescheduleRunTime,
                DateTimeFormatter.ofPattern("HH:mm")
            )
            val rescheduleDateTime = LocalDateTime.of(LocalDate.now().plusDays(1), time)
            val rescheduleMillis =
                rescheduleDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            return rescheduleTransactionUseCase(
                incremented,
                time = rescheduleMillis,
                reason = "Rescheduled. Customer has already been recommended this offer today",
                incrementExternalRetries = false
            )
        }

        if (isConnectionProblemResponse(transaction.responseMessage)) {
            if (!offer.autoRetry || !offer.autoRetryConnectionProblems) {
                return transaction
            }

            val retryTime = getTimeAfterMinutes(offer.retryIntervalMins)
            return rescheduleTransactionUseCase(
                incremented,
                time = retryTime,
                reason = "Rescheduled. Initial request failed due to connection problems",
                incrementExternalRetries = false
            )
        }

        if (isServiceUnavailableResponse(transaction.responseMessage)) {
            if (!offer.autoRetry) {
                return transaction
            }

            val retryTime = getTimeAfterMinutes(offer.retryIntervalMins)
            return rescheduleTransactionUseCase(
                incremented,
                time = retryTime,
                reason = "Rescheduled. Initial request failed due to service unavailable",
                incrementExternalRetries = false
            )
        }

        if (isTryAgainLaterResponse(transaction.responseMessage)) {
            if (!offer.autoRetry) {
                return transaction
            }

            val retryTime = getTimeAfterMinutes(offer.retryIntervalMins)
            return rescheduleTransactionUseCase(
                incremented,
                time = retryTime,
                incrementExternalRetries = false
            )
        }

        if (!offer.autoRetry) {
            return transaction
        }

        // default retry
        val retryTime = getTimeAfterMinutes(offer.retryIntervalMins)
        return rescheduleTransactionUseCase(
            incremented,
            time = retryTime,
            incrementExternalRetries = false
        )
    }

    private fun isBlockedDataOffer(trans: Transaction, response: String): Boolean {
        return isAlreadyRecommendedResponse(response) || isOkoaJahaziFailureResponse(response)
    }

    private fun isBlockedSmsOffer(trans: Transaction, response: String): Boolean {
        return isSQLResponseError(response)
    }
}