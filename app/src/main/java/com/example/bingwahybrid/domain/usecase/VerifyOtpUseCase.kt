package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(otp: String) {
        authRepository.verifyOtp(otp)
    }
}