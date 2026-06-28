package com.example.bingwahybrid.data.offers.mappers

import com.example.bingwahybrid.data.offers.entity.OfferEntity
import com.example.bingwahybrid.data.offers.entity.OfferTransitionRuleEntity
import com.example.bingwahybrid.data.offers.response.ApiOffer
import com.example.bingwahybrid.data.offers.response.ApiOfferVerificationInfo
import com.example.bingwahybrid.data.offers.response.ApiVerifiedOfferStep
import com.example.bingwahybrid.data.sitelink.response.OfferRemote
import com.example.bingwahybrid.domain.offers.enums.InputMode
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.enums.StepType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.model.OfferVerificationInfo
import com.example.bingwahybrid.domain.offers.model.VerifiedOfferStep
import com.example.bingwahybrid.domain.offers.workflows.model.OfferTransitionRule
import java.util.UUID

fun OfferEntity.toDomain(): Offer {
    return Offer(
        id = this.id,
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

fun ApiVerifiedOfferStep.toDomain(): VerifiedOfferStep {
    return VerifiedOfferStep(
        type = StepType.valueOf(this.type),
        pattern = this.pattern,
        inputMode = this.inputMode?.let { InputMode.valueOf(it) },
        inputValue = this.inputValue,
        inputKey = this.inputKey
    )
}

fun ApiOfferVerificationInfo.toDomain(): Pair<Offer, OfferVerificationInfo> {
    val offerId = UUID.fromString(this.id)
    val offer = Offer(
        id = offerId,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = OfferType.valueOf(this.type),
        isVerified = true,
    )
    val verificationInfo = OfferVerificationInfo(
        offerId = offerId,
        code = this.code,
        version = this.version,
        maxPagination = this.maxPagination,
        steps = this.steps.map { it.toDomain() }
    )
    return Pair(offer, verificationInfo)
}

fun OfferTransitionRule.toEntity(): OfferTransitionRuleEntity {
    return OfferTransitionRuleEntity(
        id = this.id,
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
        sourceOfferId = this.sourceOfferId,
        sourceTransactionStatus = this.transactionStatus,
        nextOfferId = this.nextOfferId,
        priority = this.priority,
        requireTopUp = this.requireTopUp,
        topUpMessage = this.topUpMessage,
    )
}