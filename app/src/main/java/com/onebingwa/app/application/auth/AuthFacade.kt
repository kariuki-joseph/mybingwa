package com.onebingwa.app.application.auth

import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.auth.usecase.LoginCoordinator
import com.onebingwa.app.domain.auth.usecase.LogoutUserUseCase
import com.onebingwa.app.domain.auth.usecase.RegisterUserUseCase
import com.onebingwa.app.domain.auth.usecase.ResendEmailVerificationOtpUseCase
import com.onebingwa.app.domain.auth.usecase.VerifyOtpUseCase
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Application-layer entry point for registration and login.
 * Intended for non-UI adapters (e.g. WebSocket) to drive auth use cases.
 */
@Singleton
class AuthFacade @Inject constructor(
    private val registerUserUseCase: RegisterUserUseCase,
    private val loginCoordinator: LoginCoordinator,
    private val logoutUserUseCase: LogoutUserUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val resendEmailVerificationOtpUseCase: ResendEmailVerificationOtpUseCase,
    private val authRepository: AuthRepository,
) {
    val agent: StateFlow<Agent?> = authRepository.agent

    suspend fun register(
        firstName: String,
        lastName: String,
        phoneNumber: String,
        email: String,
        pin: String = "1234",
    ) {
        val agent = Agent(
            id = UUID.randomUUID(),
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            email = email,
            pin = pin,
        )
        registerUserUseCase(agent)
    }

    suspend fun login(email: String, pin: String) {
        loginCoordinator(email, pin)
    }

    suspend fun logout() {
        logoutUserUseCase()
    }

    suspend fun verifyOtp(otp: String) {
        verifyOtpUseCase(otp)
    }

    suspend fun resendOtp(email: String) {
        resendEmailVerificationOtpUseCase(email)
    }

    suspend fun getLoggedInAgent(): Agent {
        return authRepository.getLoggedInAgent()
    }
}
