package com.example.passwordless.data

import java.util.concurrent.TimeUnit

data class OtpData(
    val otp: String,
    val expiryTime: Long,
    val attempts: Int = 0
)

class OtpManager {
    private val otpStore = mutableMapOf<String, OtpData>()
    private val OTP_EXPIRY_MS = TimeUnit.SECONDS.toMillis(60)
    private val MAX_ATTEMPTS = 3

    fun generateOtp(email: String): String {
        val otp = (100000..999999).random().toString()
        val expiryTime = System.currentTimeMillis() + OTP_EXPIRY_MS
        otpStore[email] = OtpData(otp, expiryTime, 0)
        return otp
    }

    fun validateOtp(email: String, inputOtp: String): ValidationResult {
        val data = otpStore[email] ?: return ValidationResult.Invalid("No OTP generated for this email")

        if (System.currentTimeMillis() > data.expiryTime) {
            otpStore.remove(email)
            return ValidationResult.Expired
        }

        if (data.attempts >= MAX_ATTEMPTS) {
            return ValidationResult.MaxAttemptsExceeded
        }

        if (data.otp == inputOtp) {
            otpStore.remove(email)
            return ValidationResult.Success
        } else {
            val newData = data.copy(attempts = data.attempts + 1)
            otpStore[email] = newData
            return if (newData.attempts >= MAX_ATTEMPTS) {
                ValidationResult.MaxAttemptsExceeded
            } else {
                ValidationResult.Invalid("Incorrect OTP. Attempts left: ${MAX_ATTEMPTS - newData.attempts}")
            }
        }
    }

    sealed class ValidationResult {
        object Success : ValidationResult()
        object Expired : ValidationResult()
        object MaxAttemptsExceeded : ValidationResult()
        data class Invalid(val message: String) : ValidationResult()
    }
}