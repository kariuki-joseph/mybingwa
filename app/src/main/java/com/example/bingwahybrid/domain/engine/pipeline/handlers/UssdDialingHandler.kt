package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.telecom.PhoneAccountHandle
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.net.toUri
import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.utils.CustomUssdResponseCallback
import com.example.bingwahybrid.domain.engine.utils.UssdUtils
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.enums.UssdSessionState
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

private const val TAG = "UssdDialingHandler"

class UssdDialingHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val subscriptionIdFetcher: SubscriptionIdFetcherUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val ussdSessionManager: UssdSessionManager,
    private val ussdStepsRepository: UssdStepsRepository,
) : TransactionHandler {

    override suspend fun handle(
        transaction: Transaction,
        chain: HandlerChain,
    ): Transaction? {
        val ussdCode = formatUssdUseCase(
            transaction.offer?.ussdCode ?: "",
            transaction.customer.phone,
            transaction.amount
        )

        return if (transaction.type in setOf(
                TransactionType.AIRTIME_BALANCE_CHECK,
                TransactionType.SUBSCRIPTION_RENEWAL
            )
        ) {
            handleExpressMode(transaction, ussdCode)
        } else {
            when (settingsRepository.processingMode.value) {
                ProcessingMode.ADVANCED -> handleAdvancedMode(transaction, ussdCode)
                else -> handleExpressMode(transaction, ussdCode)
            }
        }
    }

    @SuppressLint("MissingPermission", "NewApi")
    private suspend fun handleExpressMode(
        transaction: Transaction,
        ussdCode: String,
    ): Transaction? {

        val subscriptionId = subscriptionIdFetcher.getUssdSubscriptionId()
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val simManager: TelephonyManager = tm.createForSubscriptionId(subscriptionId)

        return suspendCancellableCoroutine { cont ->
            val callback = CustomUssdResponseCallback(
                transaction,
                onSuccess = { trans, response ->
                    val updated = trans.copy(
                        status = TransactionStatus.SUCCESS,
                        responseMessage = response
                    )

                    Log.d(TAG, "USSD Success: $response")
                    if (cont.isActive) cont.resume(updated) // return updated transaction
                },
                onFailure = { trans, _, response ->
                    val updated = trans.copy(
                        status = TransactionStatus.FAILED,
                        responseMessage = response
                    )

                    Log.d(TAG, "USSD Failure: $response")
                    if (cont.isActive) cont.resume(updated) // return updated transaction
                }
            )

            simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))

            cont.invokeOnCancellation {
                Log.d(
                    TAG,
                    "Express mode coroutine was cancelled for transaction: ${transaction.id}"
                )
            }
        }
    }

    private suspend fun handleAdvancedMode(
        transaction: Transaction,
        ussdCode: String,
    ): Transaction? {
        val phoneAccountHandle = subscriptionIdFetcher.getUssdPhoneAccountHandle()
        val sessionState = multiStepUssd(ussdCode, phoneAccountHandle).await()

        val updated = when (sessionState) {
            is UssdSessionState.Success -> {
                transaction.copy(
                    status = TransactionStatus.SUCCESS,
                    responseMessage = sessionState.response
                ).also {
                    Log.d(TAG, "USSD Success: ${sessionState.response}")
                }
            }

            is UssdSessionState.Failure -> {
                transaction.copy(
                    status = TransactionStatus.FAILED,
                    responseMessage = sessionState.reason
                ).also {
                    Log.d(TAG, "USSD Failure: ${sessionState.reason}")
                }
            }

            else -> transaction
        }

        // reset advanced USSD session state regardless of outcome
        ussdStepsRepository.clearSteps()
        ussdSessionManager.resetSession()

        return updated
    }

    private fun multiStepUssd(
        ussdCode: String,
        phoneAccountHandle: PhoneAccountHandle,
    ): Deferred<UssdSessionState> {
        val steps = UssdUtils.extractSteps(ussdCode)
        ussdStepsRepository.addSteps(steps.drop(1))

        val firstStep = UssdUtils.formatFirstStep(steps.first())
        val encodedFirstStep = Uri.encode(firstStep)

        ussdSessionManager.resetSession()

        val ussdIntent = Intent(Intent.ACTION_CALL).apply {
            data = "tel:$encodedFirstStep".toUri()
            putExtra("android.telecom.extra.PHONE_ACCOUNT_HANDLE", phoneAccountHandle)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        context.startActivity(ussdIntent)

        return ussdSessionManager.waitForCompletion()
    }
}