package com.onebingwa.app.offers.infrastructure.mapper

import com.onebingwa.app.offers.domain.enums.InputKey
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferSettings
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.offers.infrastructure.dto.StoredOfferDto
import com.onebingwa.app.offers.infrastructure.dto.StoredOfferSettingsDto
import com.onebingwa.app.offers.infrastructure.dto.StoredOfferStepDto
import com.onebingwa.app.offers.infrastructure.response.ApiOfferStep
import com.onebingwa.app.worker.infrastructure.dto.ClusterOfferDto
import com.onebingwa.app.worker.infrastructure.dto.ClusterOfferSettingsDto
import java.util.UUID
import kotlin.math.roundToInt

fun ApiOfferStep.toDomain(): OfferStep {
    return OfferStep.create(
        type = StepType.fromString(this.type) ?: StepType.SELECT,
        pattern = this.pattern,
        inputMode = this.inputMode?.let { InputMode.fromString(it) },
        inputValue = this.inputValue,
        inputKey = InputKey.fromString(this.inputKey),
        tags = this.tags.orEmpty(),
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
        settings = settings.toDomain(),
    )
}

fun ClusterOfferSettingsDto?.toDomain(): OfferSettings =
    OfferSettings(ussdTimeoutSeconds = this?.ussdTimeoutSeconds.toUssdTimeoutSecondsOrNull())

/** Worker offer settings allow 5–300 seconds. Anything else is treated as unset. */
internal fun Double?.toUssdTimeoutSecondsOrNull(): Int? {
    val value = this ?: return null
    if (!value.isFinite()) return null
    val seconds = value.roundToInt()
    if (seconds !in OfferSettings.MIN_USSD_TIMEOUT_SECONDS..OfferSettings.MAX_USSD_TIMEOUT_SECONDS) {
        return null
    }
    return seconds
}

fun Offer.toStoredDto(): StoredOfferDto = StoredOfferDto(
    id = id.toString(),
    namespace = namespace,
    ussdCode = ussdCode,
    code = code,
    version = version,
    steps = steps.map { it.toStoredDto() },
    settings = settings.toStoredDto(),
)

fun OfferSettings.toStoredDto(): StoredOfferSettingsDto = StoredOfferSettingsDto(
    ussdTimeoutSeconds = ussdTimeoutSeconds,
    numberOfRetries = numberOfRetries,
)

fun StoredOfferSettingsDto?.toDomain(legacyRetries: Int? = null): OfferSettings {
    val seconds = this?.ussdTimeoutSeconds
        ?.takeIf { it in OfferSettings.MIN_USSD_TIMEOUT_SECONDS..OfferSettings.MAX_USSD_TIMEOUT_SECONDS }
    val retries = (this?.numberOfRetries ?: legacyRetries ?: 0).coerceAtLeast(0)
    return OfferSettings(
        ussdTimeoutSeconds = seconds,
        numberOfRetries = retries,
    )
}

fun StoredOfferDto.toDomain(): Offer? {
    val offerId = runCatching { UUID.fromString(id) }.getOrNull() ?: return null
    return Offer.reconstitute(
        id = offerId,
        namespace = namespace,
        ussdCode = ussdCode,
        code = code,
        version = version,
        steps = steps.mapNotNull { it.toDomainOrNull() },
        settings = settings.toDomain(legacyRetries = numberOfRetries),
    )
}

fun OfferStep.toStoredDto(): StoredOfferStepDto = StoredOfferStepDto(
    type = type.name,
    pattern = pattern,
    inputMode = inputMode?.name,
    inputValue = inputValue,
    inputKey = inputKey?.rawValue,
    tags = tags,
)

fun StoredOfferStepDto.toDomainOrNull(): OfferStep? {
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
