package com.onebingwa.app.ports.outbound

import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig

interface SuccessPatternRemotePort {
    suspend fun fetchConfig(): SuccessPatternConfig
}
