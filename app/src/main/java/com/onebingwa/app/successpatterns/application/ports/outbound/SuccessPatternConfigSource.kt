package com.onebingwa.app.successpatterns.application.ports.outbound

interface SuccessPatternConfigSource {
    suspend fun fetch(ifNoneMatch: String? = null): SuccessPatternFetchResult
}
