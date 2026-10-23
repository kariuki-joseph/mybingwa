package com.onebingwa.app.transactions.application.service

import android.util.Log
import com.onebingwa.app.customers.domain.repository.CustomerRepository
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.enums.InputKey
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferSettings
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.worker.infrastructure.dto.AssignedJobDto
import com.onebingwa.app.worker.infrastructure.dto.ClaimedUssdStepDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ExecuteAssignedJob"

@Singleton
class ExecuteAssignedJob @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val activeJobLease: ActiveJobLeasePort,
) {
    suspend fun execute(assigned: AssignedJobDto) {
        val commandId = assigned.commandId.trim()
        require(commandId.isNotEmpty()) { "commandId is required" }
        require(assigned.fencingToken > 0) { "fencingToken is required" }

        val spec = assigned.job
        val offerCode = spec.offerCode?.trim().orEmpty()
        require(offerCode.isNotEmpty()) { "offerCode is required on claimed job" }
        val ussdCode = spec.ussdCode?.trim().orEmpty()
        require(ussdCode.isNotEmpty()) { "ussdCode is required on claimed job" }
        val namespace = spec.clusterId?.trim().orEmpty()
        require(namespace.isNotEmpty()) { "clusterId/namespace is required on claimed job" }
        val phone = spec.recipient?.trim().orEmpty()
        require(phone.isNotEmpty()) { "recipient is required on claimed job" }
        require(spec.ussdSteps.isNotEmpty()) { "ussdSteps snapshot is required on claimed job" }

        val steps = spec.ussdSteps.mapNotNull { it.toOfferStepOrNull() }
        if (steps.isEmpty()) {
            throw IllegalStateException("Claimed ussdSteps could not be mapped for commandId=$commandId")
        }

        val offer = Offer.reconstitute(
            id = UUID.nameUUIDFromBytes("$namespace:$offerCode".toByteArray()),
            namespace = namespace,
            ussdCode = ussdCode,
            code = offerCode,
            version = 0,
            steps = steps,
            settings = OfferSettings(
                ussdTimeoutSeconds = assigned.jobTimeoutSeconds
                    .takeIf { it in OfferSettings.MIN_USSD_TIMEOUT_SECONDS..OfferSettings.MAX_USSD_TIMEOUT_SECONDS },
            ),
        )

        val customer = customerRepository.getOrCreate(phone = phone)
        val transaction = Transaction.create(
            namespace = namespace,
            type = TransactionType.TILL,
            offer = offer,
            customer = customer,
        )
        createTransactionUseCase(transaction)
        activeJobLease.bindLocalTransaction(transaction.id)
        Log.i(TAG, "Dialing claimed job commandId=$commandId offerCode=$offerCode steps=${steps.size}")
        withContext(Dispatchers.Main) {
            dialUssdUseCase(transaction)
        }
    }
}

internal fun ClaimedUssdStepDto.toOfferStepOrNull(): OfferStep? {
    val stepType = StepType.fromString(type) ?: return null
    return OfferStep.reconstitute(
        type = stepType,
        pattern = pattern,
        inputMode = InputMode.fromString(inputMode),
        inputValue = inputValue,
        inputKey = InputKey.fromString(inputKey),
        tags = tags,
    )
}
