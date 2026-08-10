package com.onebingwa.app.successpatterns.domain.port.outbound

import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig

interface SuccessPatternRemotePort {
    suspend fun fetchConfig(): SuccessPatternConfig
}
