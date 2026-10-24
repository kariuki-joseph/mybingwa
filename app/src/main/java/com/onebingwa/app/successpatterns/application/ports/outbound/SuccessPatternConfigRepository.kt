package com.onebingwa.app.successpatterns.application.ports.outbound

import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig

interface SuccessPatternConfigRepository {
    fun get(): SuccessPatternConfig?
    fun getEtag(): String?
    fun save(config: SuccessPatternConfig, etag: String? = null)
    fun clear()
}
