package com.onebingwa.app.successpatterns.application.ports.outbound

import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig

sealed interface SuccessPatternFetchResult {
    data class Updated(
        val config: SuccessPatternConfig,
        val etag: String?,
    ) : SuccessPatternFetchResult

    data object NotModified : SuccessPatternFetchResult
}
