package com.onebingwa.app.successpatterns.infrastructure.mapper

import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternItemDto

fun SuccessPatternConfigDto.toDomain(): SuccessPatternConfig =
    SuccessPatternConfig(
        version = version,
        updatedAt = updatedAt,
        patterns = patterns.map { it.toDomain() },
    )

fun SuccessPatternItemDto.toDomain(): SuccessPattern =
    SuccessPattern(
        id = id,
        regex = regex,
        enabled = enabled,
        priority = priority,
        offerCodes = offerCodes,
    )

fun SuccessPatternConfig.toDto(): SuccessPatternConfigDto =
    SuccessPatternConfigDto(
        version = version,
        updatedAt = updatedAt,
        patterns = patterns.map { it.toDto() },
    )

fun SuccessPattern.toDto(): SuccessPatternItemDto =
    SuccessPatternItemDto(
        id = id,
        regex = regex,
        enabled = enabled,
        priority = priority,
        offerCodes = offerCodes,
    )
