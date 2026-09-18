package com.onebingwa.app.successpatterns.application.service

import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefreshSuccessPatternConfigHandler @Inject constructor(
    private val sync: SyncSuccessPatternConfig,
) : RefreshSuccessPatternConfig {
    override suspend fun execute() {
        sync.execute()
    }
}
