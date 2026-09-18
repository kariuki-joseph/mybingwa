package com.onebingwa.app.successpatterns.application.ports.outbound

import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig

interface SuccessPatternConfigRepository {
    fun get(): SuccessPatternConfig?
    fun save(config: SuccessPatternConfig)
    fun clear()
}