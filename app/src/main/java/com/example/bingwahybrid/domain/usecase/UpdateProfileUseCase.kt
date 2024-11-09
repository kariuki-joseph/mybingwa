package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.AuthRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(fullName: String, phoneNumber: String, email: String, pin: String) {
        authRepository.updateProfile(fullName, phoneNumber, email, pin)
    }
}