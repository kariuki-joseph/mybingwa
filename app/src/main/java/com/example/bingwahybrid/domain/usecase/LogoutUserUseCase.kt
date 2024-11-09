package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.AuthRepository
import javax.inject.Inject

class LogoutUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() {
        authRepository.logoutUser()
    }
}