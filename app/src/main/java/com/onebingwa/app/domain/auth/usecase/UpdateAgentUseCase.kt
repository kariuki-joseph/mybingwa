package com.onebingwa.app.domain.auth.usecase

import android.util.Log
import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.auth.repository.AuthRepository
import javax.inject.Inject

private const val TAG = "UpdateAgentUseCase"

class UpdateAgentUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(agent: Agent){
        try {
            authRepository.updateAgentRemote(agent)
            authRepository.saveAgent(agent)
        } catch (e: Exception){
            Log.e(TAG, e.message.toString())
            e.printStackTrace()
            throw e
        }
    }
}