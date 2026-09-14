package com.onebingwa.app.offers.infrastructure.mapper

import com.onebingwa.app.offers.infrastructure.entity.OfferEntity
import com.onebingwa.app.offers.infrastructure.entity.OfferTransitionRuleEntity
import com.onebingwa.app.offers.infrastructure.response.ApiOfferVerificationInfo
import com.onebingwa.app.offers.infrastructure.response.ApiOfferStep
import com.onebingwa.app.worker.infrastructure.dto.WorkerGroupOfferItemDto
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.LocalOffer
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.offers.domain.model.OfferTransitionRule
import java.util.UUID

fun OfferEntity.toDomain(): Offer {
    return Offer.reconstitute(
        id = this.id,
        namespace = this.namespace,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoRetryConnectionProblems = this.autoRetryConnectionProblems,
        autoRetry = this.autoRetry,
        numberOfRetries = this.numberOfRetries,
        retryIntervalMins = this.retryIntervalMins,
        ussdTimeoutMillis = this.ussdTimeoutMillis,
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
        autoRetryConnectionProblems = this.autoRetryConnectionProblems,
        autoRetry = this.autoRetry,
        numberOfRetries = this.numberOfRetries,
        retryIntervalMins = this.retryIntervalMins,
        ussdTimeoutMillis = this.ussdTimeoutMillis,
        strictMode = this.strictMode,
        completionMessage = this.completionMessage,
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
    val resolvedNamespace = this.clusterId?.takeIf { it.isNotBlank() }
        ?: this.namespace?.takeIf { it.isNotBlank() }
        ?: fallbackNamespace
    val offer = Offer.reconstitute(
        id = offerId,
        name = "",
        ussdCode = this.ussdCode,
        price = 0,
        type = OfferType.DATA,
        namespace = resolvedNamespace,
    )
    val verificationInfo = OfferVerificationInfo.reconstitute(
        offerId = offerId,
        code = this.code,
        version = 0,
        maxPagination = 5,
        steps = this.steps.map { it.toDomain() },
        namespace = resolvedNamespace,
    )
    return Pair(offer, verificationInfo)
}

fun WorkerGroupOfferItemDto.toLocalOffer(namespace: String): LocalOffer {
    return LocalOffer(
        id = UUID.fromString(id),
        ussdCode = ussdCode,
        steps = steps.map { it.toDomain() },
        namespace = namespace,
    )
}

fun LocalOffer.toVerifiedPair(): Pair<Offer, OfferVerificationInfo> {
    val offer = Offer.reconstitute(
        id = id,
        name = "",
        ussdCode = ussdCode,
        price = 0,
        type = OfferType.DATA,
        namespace = namespace,
    )
    val verification = OfferVerificationInfo.reconstitute(
        offerId = id,
        code = "",
        version = 0,
        maxPagination = 5,
        steps = steps,
        namespace = namespace,
    )
    return Pair(offer, verification)
}

fun ApiOfferVerificationInfo.toLocalOffer(fallbackNamespace: String = ""): LocalOffer {
    val catalogId = this.offerId?.takeIf { it.isNotBlank() } ?: this.id
    val resolvedNamespace = this.clusterId?.takeIf { it.isNotBlank() }
        ?: this.namespace?.takeIf { it.isNotBlank() }
        ?: fallbackNamespace
    return LocalOffer(
        id = UUID.fromString(catalogId),
        ussdCode = this.ussdCode,
        steps = this.steps.map { it.toDomain() },
        namespace = resolvedNamespace,
    )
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
