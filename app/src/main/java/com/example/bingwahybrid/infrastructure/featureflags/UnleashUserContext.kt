package com.example.bingwahybrid.infrastructure.featureflags

import com.example.bingwahybrid.domain.auth.repository.AuthRepository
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
    private val authRepository: AuthRepository,
    private val applicationScope: CoroutineScope,
) {
    fun start() {
        applicationScope.launch {
            combine(authRepository.agent, authRepository.currentUserGroups) { agent, groups ->
                agent to groups
            }.collect { (agent, groups) ->
                val unleashContext = UnleashContext.newBuilder().apply {
                    agent?.let { userId(it.id.toString()) }
                    agent?.email?.takeIf { it.isNotBlank() }?.let { addProperty("email", it) }
                    if (groups.isNotEmpty()) addProperty("groups", groups.joinToString(","))
                }.build()
                unleash.setContext(unleashContext)
            }
        }
    }
}