package com.onebingwa.app.successpatterns.application.service

import com.onebingwa.app.successpatterns.application.ports.inbound.ReconcileSuccessPatterns
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefreshSuccessPatternConfigHandler @Inject constructor(
    private val reconcile: ReconcileSuccessPatterns,
) : RefreshSuccessPatternConfig {
    override suspend fun execute() {
        reconcile.execute()
    }
}
