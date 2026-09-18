package com.onebingwa.app.successpatterns.infrastructure.mapper

import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternItemDto

fun SuccessPatternConfigDto.toDomain(): SuccessPatternConfig =
    SuccessPatternConfig.create(
        version = version,
        patterns = patterns.map { it.toDomain() },
    )

fun SuccessPatternItemDto.toDomain(): SuccessPattern =
    SuccessPattern(
        id = id,
        regex = regex,
        enabled = enabled,
        priority = priority,
        offerCodes = offerCodes.orEmpty(),
    )