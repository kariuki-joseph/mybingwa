package com.onebingwa.app.ports.outbound

import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig

interface SuccessPatternStorePort {
    fun get(): SuccessPatternConfig?

    fun save(config: SuccessPatternConfig)

    fun clear()
}
