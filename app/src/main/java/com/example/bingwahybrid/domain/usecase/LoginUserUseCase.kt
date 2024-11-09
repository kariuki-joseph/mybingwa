package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, pin: String) {
        authRepository.loginUser(email, pin)
    }
}