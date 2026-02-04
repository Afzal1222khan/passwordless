package com.example.passwordless.analytics

import timber.log.Timber

interface AnalyticsLogger {
    fun logOtpGenerated(email: String)
    fun logOtpValidationSuccess(email: String)
    fun logOtpValidationFailure(email: String, reason: String)
    fun logLogout(email: String)
}

class TimberAnalyticsLogger : AnalyticsLogger {
    override fun logOtpGenerated(email: String) {
        Timber.i("OTP generated for: $email")
    }

    override fun logOtpValidationSuccess(email: String) {
        Timber.i("OTP validation success for: $email")
    }

    override fun logOtpValidationFailure(email: String, reason: String) {
        Timber.w("OTP validation failed for: $email. Reason: $reason")
    }

    override fun logLogout(email: String) {
        Timber.i("User logged out: $email")
    }
}