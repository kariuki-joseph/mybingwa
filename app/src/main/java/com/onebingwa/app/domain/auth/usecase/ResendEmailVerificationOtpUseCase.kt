package com.onebingwa.app.domain.auth.usecase

import com.onebingwa.app.domain.auth.repository.AuthRepository
import javax.inject.Inject

class ResendEmailVerificationOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String) {
        authRepository.sendOtp(email)
    }
}