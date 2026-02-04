package com.example.passwordless.viewmodel

import androidx.lifecycle.ViewModel
import com.example.passwordless.analytics.AnalyticsLogger
import com.example.passwordless.analytics.TimberAnalyticsLogger
import com.example.passwordless.data.OtpManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AuthViewModel(
    private val otpManager: OtpManager = OtpManager(),
    private val analyticsLogger: AnalyticsLogger = TimberAnalyticsLogger()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun sendOtp(email: String) {
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(error = "Please enter a valid email address") }
            return
        }

        val otp = otpManager.generateOtp(email)
        analyticsLogger.logOtpGenerated(email)
        
        _uiState.update {
            it.copy(
                step = AuthStep.Otp(email),
                error = null,
                otpMessage = "Your OTP is: $otp (for demo purposes)"
            )
        }
    }

    fun verifyOtp(email: String, otp: String) {
        if (otp.length != 6) {
            _uiState.update { it.copy(error = "OTP must be 6 digits") }
            return
        }

        when (val result = otpManager.validateOtp(email, otp)) {
            is OtpManager.ValidationResult.Success -> {
                analyticsLogger.logOtpValidationSuccess(email)
                _uiState.update {
                    it.copy(
                        step = AuthStep.Session(email, System.currentTimeMillis()),
                        error = null,
                        otpMessage = null
                    )
                }
            }
            is OtpManager.ValidationResult.Expired -> {
                analyticsLogger.logOtpValidationFailure(email, "Expired")
                _uiState.update { it.copy(error = "OTP has expired. Please request a new one.") }
            }
            is OtpManager.ValidationResult.MaxAttemptsExceeded -> {
                analyticsLogger.logOtpValidationFailure(email, "Max attempts exceeded")
                _uiState.update { it.copy(error = "Maximum attempts exceeded. Please request a new OTP.") }
            }
            is OtpManager.ValidationResult.Invalid -> {
                analyticsLogger.logOtpValidationFailure(email, "Invalid")
                _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun logout() {
        val currentStep = _uiState.value.step
        if (currentStep is AuthStep.Session) {
            analyticsLogger.logLogout(currentStep.email)
        }
        _uiState.update { AuthUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}