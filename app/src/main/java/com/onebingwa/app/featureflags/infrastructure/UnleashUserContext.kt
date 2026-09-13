package com.onebingwa.app.featureflags.infrastructure

import com.onebingwa.app.ports.inbound.DevicesPort
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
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
                val namespaces = memberships.toList().map { it.namespace }.distinct()
                val unleashContext = UnleashContext.newBuilder().apply {
                    device?.deviceId?.let { userId(it) }
                    if (namespaces.isNotEmpty()) addProperty("groups", namespaces.joinToString(","))
                }.build()
                unleash.setContext(unleashContext)
            }
        }
    }
}
