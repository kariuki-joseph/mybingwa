package com.onebingwa.app.offers.infrastructure.mapper

import com.onebingwa.app.offers.domain.enums.InputKey
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.offers.infrastructure.dto.StoredOfferDto
import com.onebingwa.app.offers.infrastructure.dto.StoredOfferStepDto
import com.onebingwa.app.offers.infrastructure.response.ApiOfferStep
import com.onebingwa.app.worker.infrastructure.dto.ClusterOfferDto
import java.util.UUID

fun ApiOfferStep.toDomain(): OfferStep {
    return OfferStep.create(
        type = StepType.fromString(this.type) ?: StepType.SELECT,
        pattern = this.pattern,
        inputMode = this.inputMode?.let { InputMode.fromString(it) },
        inputValue = this.inputValue,
        inputKey = InputKey.fromString(this.inputKey),
    )
}

fun ClusterOfferDto.toDomain(namespace: String): Offer {
    val offerId = runCatching { UUID.fromString(id) }.getOrElse {
        throw IllegalArgumentException("Offer id is required")
    }
    val resolvedCode = code?.trim()?.takeIf { it.isNotEmpty() }
        ?: throw IllegalArgumentException("Offer code is required")
    return Offer.reconstitute(
        id = offerId,
        namespace = namespace,
        ussdCode = ussdCode,
        code = resolvedCode,
        version = version,
        steps = steps.map { it.toDomain() },
        autoRetry = false,
        numberOfRetries = 0,
    )
}

fun Offer.toStoredDto(): StoredOfferDto = StoredOfferDto(
    id = id.toString(),
    namespace = namespace,
    ussdCode = ussdCode,
    code = code,
    version = version,
    steps = steps.map { it.toStoredDto() },
    autoRetry = autoRetry,
    numberOfRetries = numberOfRetries,
)

fun StoredOfferDto.toDomain(): Offer? {
    val offerId = runCatching { UUID.fromString(id) }.getOrNull() ?: return null
    return Offer.reconstitute(
        id = offerId,
        namespace = namespace,
        ussdCode = ussdCode,
        code = code,
        version = version,
        steps = steps.mapNotNull { it.toDomainOrNull() },
        autoRetry = autoRetry,
        numberOfRetries = numberOfRetries,
    )
}

fun OfferStep.toStoredDto(): StoredOfferStepDto = StoredOfferStepDto(
    type = type.name,
    pattern = pattern,
    inputMode = inputMode?.name,
    inputValue = inputValue,
    inputKey = inputKey?.rawValue,
)

fun StoredOfferStepDto.toDomainOrNull(): OfferStep? {
    val stepType = StepType.fromString(type) ?: return null
    return OfferStep.reconstitute(
        type = stepType,
        pattern = pattern,
        inputMode = InputMode.fromString(inputMode),
        inputValue = inputValue,
        inputKey = InputKey.fromString(inputKey),
    )
}
