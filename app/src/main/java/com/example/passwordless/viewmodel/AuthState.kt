package com.example.passwordless.viewmodel

sealed class AuthStep {
    object Login : AuthStep()
    data class Otp(val email: String) : AuthStep()
    data class Session(val email: String, val startTime: Long) : AuthStep()
}

data class AuthUiState(
    val step: AuthStep = AuthStep.Login,
    val isLoading: Boolean = false,
    val error: String? = null,
    val otpMessage: String? = null // For demo purposes, to show the generated OTP
)