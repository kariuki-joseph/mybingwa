package com.example.bingwahybrid.infrastructure.engagebot.lifecycle

import android.content.Context
import android.util.Log
import com.example.bingwahybrid.data.engagebot.dao.EngageBotSessionDao
import com.example.bingwahybrid.data.engagebot.lifecycle.RoomEngageBotSessionLifecycle
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.engagebot.enums.SessionTerminationReason
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionContext
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.messaging.usecase.SendSmsUseCase
import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.utils.epochMillisTodayAt
import com.example.bingwahybrid.domain.utils.epochMillisTomorrowAt
import com.example.bingwahybrid.domain.utils.formatAmPm
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import com.example.bingwahybrid.infrastructure.engagebot.workers.managers.EngageBotTimeoutWorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "BingwaEngageBotSessionLifecycle"

@Singleton
class BingwaEngageBotSessionLifecycle @Inject constructor(
    engageBotSessionDao: EngageBotSessionDao,
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val engageBotRepository: EngageBotRepository,
    private val sendSmsUseCase: SendSmsUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
) : RoomEngageBotSessionLifecycle(engageBotSessionDao) {

    override fun extractAlternativeNumberFromMessage(message: String): String? {
        val regex = Regex("""(?:\+254|254|0)[17][\d\s.-]{8,12}""")
        val match = regex.find(message) ?: return null
        val rawPhone = match.value.replace(Regex("[\\s.-]"), "")
        val localPhone = when {
            rawPhone.startsWith("+254") -> "0" + rawPhone.drop(4)
            rawPhone.startsWith("254") -> "0" + rawPhone.drop(3)
            rawPhone.startsWith("0") -> rawPhone
            else -> return null
        }
        return if (localPhone.length == 10) localPhone else null
    }

    override suspend fun onInboundMessageFailed(error: Exception) {
        Log.e(TAG, "Failed to process engage bot reply: ${error.message}", error)
    }

    override suspend fun loadActiveSession(customer: Customer): EngageBotSession? {
        val entity = engageBotSessionDao.getActiveSession(customer.engageBotSessionId())
            ?: return null

        val transaction = transactionRepository.getTransactionById(
            UUID.fromString(entity.transactionId),
        ) ?: return null

        val sessionCustomer = getOrCreateCustomerUseCase(
            entity.customerId,
            entity.customerId,
        )

        return EngageBotSession(
            customer = sessionCustomer,
            transaction = transaction,
            isActive = entity.isActive,
            invalidAttemptCount = entity.invalidAttemptCount,
            lastInteractionTime = entity.lastInteractionTime,
        )
    }

    override suspend fun onSessionStarted(ctx: EngageBotSessionContext) {
        val transaction = ctx.transaction
        val customer = ctx.customer

        EngageBotTimeoutWorkManager.scheduleTimeoutWorker(context, transaction.id)

        try {
            val values = AutoReplyPlaceHolder.buildValueMapFromCustomer(customer)
            val message =
                AutoReplyPlaceHolder.renderTemplate(EngageBotDefaults.ENGAGE_MESSAGE, values)

            sendSmsUseCase(customer.phone, message)
        } catch (e: Exception) {
            Log.e(TAG, "Error in onSessionStarted: ${e.message}", e)
        }
    }

    override suspend fun onOrphanedSessionTimeout(transaction: Transaction) {
        try {
            Log.d(TAG, "Handling Orphaned Session Timout")
            handleTimeout(transaction)
        } catch (e: Exception) {
            Log.e(TAG, "Error in onOrphanedSessionTimeout: ${e.message}")
        }
    }

    override suspend fun onInvalidInput(
        ctx: EngageBotSessionContext,
        currentAttempt: Int,
        maxAttempts: Int,
    ) {
        try {
            val transaction = ctx.transaction
            val customer = ctx.customer
            val engageBot = engageBotRepository.getEngageBot()
            val invalidInputMessage = engageBot.invalidInputResponse.ifEmpty {
                EngageBotDefaults.INVALID_INPUT_RESPONSE
            }

            val message = if (currentAttempt < maxAttempts) {
                "$invalidInputMessage Attempt $currentAttempt of $maxAttempts."
            } else {
                resolveEndWithRescheduleOrFail(
                    transaction = transaction,
                    baseMessage =
                        "Session auto-closed. You have exceeded the maximum number of invalid attempts.",
                    failureMessage =
                        "Failed: Maximum invalid attempts exceeded on EngageBot. Customer has been recommended this offer today",
                    rescheduleReason =
                        "Rescheduled. Maximum invalid attempts on EngageBot. Customer has been recommended this offer today",
                )
            }

            sendSmsUseCase(customer.phone, message)
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
        }
    }

    override suspend fun onAlternativeNumberReceived(
        ctx: EngageBotSessionContext,
        alternativeNumber: String,
    ) {
        try {
            val originalTransaction = ctx.transaction
            val originalCustomer = ctx.customer

            val formattedAlternativeNumber = formatPhoneToTenDigits(alternativeNumber)
            val alternativeCustomer = getOrCreateCustomerUseCase(
                formattedAlternativeNumber,
                formattedAlternativeNumber,
            )

            val engageBot = engageBotRepository.getEngageBot()
            val successResponse = engageBot.successResponse

            var alternativeCustomerValues =
                AutoReplyPlaceHolder.buildValueMapFromCustomer(alternativeCustomer)
            if (alternativeCustomer.name == alternativeCustomer.phone) {
                alternativeCustomerValues = alternativeCustomerValues.toMutableMap().apply {
                    put("first_name", "")
                }
            }

            val messageToSend =
                AutoReplyPlaceHolder.renderTemplate(successResponse, alternativeCustomerValues)

            sendSmsUseCase(originalCustomer.phone, messageToSend)

            val updatedTransaction =
                transactionRepository.swapCustomer(originalTransaction, alternativeCustomer)

            retryTransactionUseCase(updatedTransaction)
        } catch (e: Exception) {
            Log.e(TAG, "Error processing alternative number: ${e.message}", e)
        }
    }

    override suspend fun onSessionEnding(
        ctx: EngageBotSessionContext,
        reason: SessionTerminationReason,
    ) {
        try {
            when (reason) {
                SessionTerminationReason.TIMEOUT -> handleTimeout(ctx.transaction)
                SessionTerminationReason.MULTIPLE_SESSIONS -> handleMultipleSessions(ctx.transaction)
                else -> Unit
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in onSessionEnding ($reason): ${e.message}", e)
        }
    }

    override suspend fun onSessionEnded(ctx: EngageBotSessionContext) {
        Log.d(TAG, "Engagebot Session Ended")
    }

    private suspend fun handleTimeout(transaction: Transaction) {

        val engageBot = engageBotRepository.getEngageBot()
        val timeoutMessage = engageBot.sessionTimeoutResponse.ifEmpty {
            EngageBotDefaults.SESSION_TIMEOUT_RESPONSE
        }

        Log.d(TAG, "Handling timeout for my engage bot")

        val message = resolveEndWithRescheduleOrFail(
            transaction = transaction,
            baseMessage = timeoutMessage,
            failureMessage =
                "Failed: EngageBot session timed out. Customer has been recommended this offer today",
            rescheduleReason =
                "Rescheduled. EngageBot session timed out. Customer has already been recommended this offer today",
            rescheduleHintSeparator = ". ",
        )

        sendSmsUseCase(transaction.customer.phone, message)
    }

    private suspend fun handleMultipleSessions(transaction: Transaction) {
        val message = resolveEndWithRescheduleOrFail(
            transaction = transaction,
            baseMessage = "Multiple sessions. Auto-closing the previous session.",
            failureMessage =
                "Failed: New EngageBot session started. Customer has been recommended this offer today",
            rescheduleReason =
                "Rescheduled. New EngageBot session started for the customer. Customer had been recommended this offer today",
            offerLabel = "Your previous offer",
        )

        sendSmsUseCase(transaction.customer.phone, message)
    }

    private suspend fun resolveEndWithRescheduleOrFail(
        transaction: Transaction,
        baseMessage: String,
        failureMessage: String,
        rescheduleReason: String,
        rescheduleHintSeparator: String = " ",
        offerLabel: String = "Your offer",
    ): String {
        val freshTransaction = transactionRepository.getTransactionById(transaction.id)
            ?: return baseMessage

        if (freshTransaction.status != TransactionStatus.ENGAGE_BOT_ACTIVE) {
            return baseMessage
        }

        val offer = freshTransaction.offer
        if (offer == null || !offer.autoReschedule) {
            updateTransactionUseCase(
                freshTransaction.copy(
                    status = TransactionStatus.FAILED_ALREADY_RECOMMENDED,
                    responseMessage = failureMessage,
                ),
            )
            return baseMessage
        }

        rescheduleTransactionUseCase(
            freshTransaction,
            time = epochMillisTomorrowAt(offer.autoRescheduleRunTime),
            reason = rescheduleReason,
            incrementExternalRetries = false,
        )

        return appendAutoRescheduleHint(
            baseMessage,
            offer.autoRescheduleRunTime,
            offerLabel,
            rescheduleHintSeparator,
        )
    }

    private fun appendAutoRescheduleHint(
        message: String,
        clockTime: String?,
        offerLabel: String,
        separator: String,
    ): String {
        if (clockTime.isNullOrBlank()) return message
        val displayTime = formatAmPm(clockTime)
        return "$message$separator$offerLabel will be processed tomorrow at $displayTime."
    }
}
