package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.PrefsRepository
import javax.inject.Inject

class ChangePinUseCase @Inject constructor(
    private val prefsRepository: PrefsRepository
) {
    suspend operator fun invoke(newPin: String) {
        prefsRepository.savePin(newPin)
    }
}