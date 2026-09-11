package com.onebingwa.app.offers.infrastructure.mapper

import com.onebingwa.app.offers.infrastructure.entity.OfferEntity
import com.onebingwa.app.offers.infrastructure.entity.OfferTransitionRuleEntity
import com.onebingwa.app.offers.infrastructure.response.ApiOffer
import com.onebingwa.app.offers.infrastructure.response.ApiOfferVerificationInfo
import com.onebingwa.app.offers.infrastructure.response.ApiOfferStep
import com.onebingwa.app.data.sitelink.response.OfferRemote
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.offers.domain.model.OfferTransitionRule
import java.util.UUID

fun OfferEntity.toDomain(): Offer {
    return Offer(
        id = this.id,
        namespace = this.namespace,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoReschedule = this.autoReschedule ?: false,
        autoRescheduleRunTime = this.autoRescheduleRunTime ?: "00:01",
        autoRetryConnectionProblems = this.autoRetryConnectionProblems,
        autoRetry = this.autoRetry,
        numberOfRetries = this.numberOfRetries,
        retryIntervalMins = this.retryIntervalMins,
        ussdTimeoutMillis = this.ussdTimeoutMillis,
        isActive = this.isActive,
        isVerified = this.isVerified,
        isDirty = this.isDirty,
        strictMode = this.strictMode,
        completionMessage = this.completionMessage,
    )
}

fun Offer.toEntity(): OfferEntity {
    return OfferEntity(
        id = this.id,
        namespace = this.namespace,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoReschedule = this.autoReschedule,
        autoRescheduleRunTime = this.autoRescheduleRunTime,
        autoRetryConnectionProblems = this.autoRetryConnectionProblems,
        autoRetry = this.autoRetry,
        numberOfRetries = this.numberOfRetries,
        retryIntervalMins = this.retryIntervalMins,
        ussdTimeoutMillis = this.ussdTimeoutMillis,
        isActive = this.isActive,
        isVerified = this.isVerified,
        isDirty = this.isDirty,
        strictMode = this.strictMode,
        completionMessage = this.completionMessage,
    )
}

fun ApiOffer.toDomain(): Offer {
    return Offer(
        id = UUID.fromString(this.id),
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoReschedule = this.autoReschedule,
        isActive = this.isActive,
        relayDevice = this.relayDevice
    )
}

fun OfferRemote.toDomain(): Offer {
    return Offer(
        id = UUID.fromString(this.id),
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoReschedule = this.autoReschedule,
        isActive = this.isActive,
        relayDevice = this.relayDevice
    )
}

fun ApiOfferStep.toDomain(): OfferStep {
    return OfferStep(
        type = StepType.valueOf(this.type),
        pattern = this.pattern,
        inputMode = this.inputMode?.let { InputMode.valueOf(it) },
        inputValue = this.inputValue,
        inputKey = this.inputKey
    )
}

fun ApiOfferVerificationInfo.toDomain(fallbackNamespace: String = ""): Pair<Offer, OfferVerificationInfo> {
    val catalogId = this.offerId?.takeIf { it.isNotBlank() } ?: this.id
    val offerId = UUID.fromString(catalogId)
    val resolvedNamespace = this.namespace?.takeIf { it.isNotBlank() } ?: fallbackNamespace
    val offer = Offer(
        id = offerId,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price.toInt(),
        type = OfferType.valueOf(this.type),
        isVerified = true,
        namespace = resolvedNamespace,
    )
    val verificationInfo = OfferVerificationInfo(
        offerId = offerId,
        code = this.code,
        version = this.version,
        maxPagination = this.maxPagination,
        steps = this.steps.map { it.toDomain() },
        namespace = resolvedNamespace,
    )
    return Pair(offer, verificationInfo)
}

fun OfferTransitionRule.toEntity(): OfferTransitionRuleEntity {
    return OfferTransitionRuleEntity(
        id = this.id,
        namespace = this.namespace,
        sourceOfferId = this.sourceOfferId,
        transactionStatus = this.sourceTransactionStatus,
        nextOfferId = this.nextOfferId,
        priority = this.priority,
        requireTopUp = this.requireTopUp,
        topUpMessage = this.topUpMessage,
    )
}

fun OfferTransitionRuleEntity.toDomain(): OfferTransitionRule {
    return OfferTransitionRule(
        id = this.id,
        namespace = this.namespace,
        sourceOfferId = this.sourceOfferId,
        sourceTransactionStatus = this.transactionStatus,
        nextOfferId = this.nextOfferId,
        priority = this.priority,
        requireTopUp = this.requireTopUp,
        topUpMessage = this.topUpMessage,
    )
}