package com.example.passwordless

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.passwordless.ui.LoginScreen
import com.example.passwordless.ui.OtpScreen
import com.example.passwordless.ui.SessionScreen
import com.example.passwordless.viewmodel.AuthStep
import com.example.passwordless.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: AuthViewModel = viewModel()
                    val uiState by viewModel.uiState.collectAsState()

                    when (val step = uiState.step) {
                        is AuthStep.Login -> {
                            LoginScreen(
                                onSendOtp = { viewModel.sendOtp(it) },
                                error = uiState.error,
                                onErrorDismiss = { viewModel.clearError() }
                            )
                        }
                        is AuthStep.Otp -> {
                            OtpScreen(
                                email = step.email,
                                otpMessage = uiState.otpMessage,
                                error = uiState.error,
                                onVerifyOtp = { otp -> viewModel.verifyOtp(step.email, otp) },
                                onResendOtp = { viewModel.sendOtp(step.email) },
                                onBack = { viewModel.logout() }
                            )
                        }
                        is AuthStep.Session -> {
                            SessionScreen(
                                email = step.email,
                                startTime = step.startTime,
                                onLogout = { viewModel.logout() }
                            )
                        }
                    }
                }
            }
        }
    }
}