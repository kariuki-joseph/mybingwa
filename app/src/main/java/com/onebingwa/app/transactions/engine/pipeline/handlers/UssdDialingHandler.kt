package com.onebingwa.app.transactions.engine.pipeline.handlers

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
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.engine.utils.CustomUssdResponseCallback
import com.onebingwa.app.transactions.engine.utils.UssdUtils
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.subscriptions.domain.usecase.SubscriptionIdFetcherUseCase
import com.onebingwa.app.successpatterns.application.ports.inbound.ClassifyUssdSuccess
import com.onebingwa.app.transactions.ussd.domain.enums.UssdSessionState
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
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
    private val ussdSessionManager: UssdSessionManager,
    private val ussdStepsRepository: UssdStepsRepository,
    private val classifyUssdSuccess: ClassifyUssdSuccess,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        val transaction = context.transaction

        if (transaction.status != TransactionStatus.PROCESSING) {
            return context
        }

        val expressModeTransactions = emptySet<TransactionType>()

        return if (transaction.type in expressModeTransactions) {
            handleExpressMode(context)
        } else {
            when (settingsRepository.processingMode.value) {
                ProcessingMode.EXPRESS -> handleExpressMode(context)
                ProcessingMode.ADVANCED -> handleAdvancedMode(context)
                else -> handleAdvancedMode(context)
            }
        }
    }

    @SuppressLint("MissingPermission", "NewApi")
    private suspend fun handleExpressMode(
        context: TransactionContext,
    ): TransactionContext {
        val ussdCode = context.ussdCode ?: return context.copy(
            transaction = context.transaction.copy(
                status = TransactionStatus.FAILED,
                responseMessage = "USSD code is missing",
            ),
        )

        val subscriptionId = subscriptionIdFetcher.getUssdSubscriptionId(null)
        val tm = this.context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val simManager: TelephonyManager = tm.createForSubscriptionId(subscriptionId)

        val offerCode = context.transaction.offer?.code

        return suspendCancellableCoroutine { cont ->
            val callback = CustomUssdResponseCallback(
                transaction = context.transaction,
                offerCode = offerCode,
                classifyUssdSuccess = classifyUssdSuccess,
                onSuccess = { trans, response ->
                    val updated = trans.copy(
                        status = TransactionStatus.SUCCESS,
                        responseMessage = response,
                    )
                    if (cont.isActive) cont.resume(context.copy(transaction = updated))
                },
                onFailure = { trans, _, response ->
                    val updated = trans.copy(
                        status = TransactionStatus.FAILED,
                        responseMessage = response,
                    )
                    if (cont.isActive) cont.resume(context.copy(transaction = updated))
                },
            )

            simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))

            cont.invokeOnCancellation {}
        }
    }

    private suspend fun handleAdvancedMode(
        context: TransactionContext,
    ): TransactionContext {
        val ussdCode = context.ussdCode ?: return context.copy(
            transaction = context.transaction.copy(
                status = TransactionStatus.FAILED,
                responseMessage = "USSD code is missing",
            ),
        )

        val phoneAccountHandle = subscriptionIdFetcher.getUssdPhoneAccountHandle(null)
        val sessionState = multiStepUssd(ussdCode, phoneAccountHandle).await()

        val updatedTransaction = when (sessionState) {
            is UssdSessionState.Success -> {
                context.transaction.copy(
                    status = TransactionStatus.SUCCESS,
                    responseMessage = sessionState.response,
                )
            }

            is UssdSessionState.Failure -> {
                if (sessionState.reason == LostLeaseAbandonPort.MESSAGE) {
                    // Abandon already purged the txn from the UI; do not paint FAILED.
                    return context.copy(
                        stopPipeline = true,
                        stopReason = LostLeaseAbandonPort.MESSAGE,
                    )
                }
                context.transaction.copy(
                    status = TransactionStatus.FAILED,
                    responseMessage = sessionState.reason,
                )
            }

            else -> context.transaction.copy(
                status = TransactionStatus.FAILED,
                responseMessage = "USSD session ended without a result",
            )
        }

        return context.copy(transaction = updatedTransaction)
    }

    private fun multiStepUssd(
        ussdCode: String,
        phoneAccountHandle: PhoneAccountHandle,
    ): Deferred<UssdSessionState> {
        val steps = UssdUtils.extractSteps(ussdCode)
        Log.d(TAG, "USSD code steps (${steps.size}) in order for $ussdCode:")
        steps.forEachIndexed { index, step ->
            Log.d(TAG, "  [$index] $step")
        }
        ussdStepsRepository.addSteps(steps.drop(1))

        val firstStep = UssdUtils.formatFirstStep(steps.first())
        val encodedFirstStep = Uri.encode(firstStep)

        val ussdIntent = Intent(Intent.ACTION_CALL).apply {
            data = "tel:$encodedFirstStep".toUri()
            putExtra("android.telecom.extra.PHONE_ACCOUNT_HANDLE", phoneAccountHandle)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        context.startActivity(ussdIntent)

        return ussdSessionManager.waitForCompletion()
    }
}