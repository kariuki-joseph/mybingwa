package com.onebingwa.app.featureflags.infrastructure

import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import io.getunleash.android.Unleash
import io.getunleash.android.data.UnleashContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnleashUserContext @Inject constructor(
    private val unleash: Unleash,
    private val workerCredentials: WorkerCredentialPort,
    private val devicesPort: DevicesPort,
    private val applicationScope: CoroutineScope,
) {
    fun start() {
        applicationScope.launch {
            combine(
                workerCredentials.observeMemberships(),
                devicesPort.observeCurrentDevice(),
            ) { memberships, device ->
                memberships to device
            }.collect { (memberships, device) ->
                val groups = memberships.map { it.groupId }.distinct()
                val unleashContext = UnleashContext.newBuilder().apply {
                    device?.deviceId?.toString()?.let { userId(it) }
                    if (groups.isNotEmpty()) addProperty("groups", groups.joinToString(","))
                }.build()
                unleash.setContext(unleashContext)
            }
        }
    }
}
