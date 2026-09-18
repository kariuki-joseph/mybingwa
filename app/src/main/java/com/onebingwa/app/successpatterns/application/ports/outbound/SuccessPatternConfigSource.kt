package com.onebingwa.app.successpatterns.application.ports.outbound

import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig

interface SuccessPatternConfigSource {
    suspend fun fetch(): SuccessPatternConfig
}