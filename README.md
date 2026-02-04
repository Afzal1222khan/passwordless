# Passwordless Auth - Android Assignment

A passwordless authentication flow built with Jetpack Compose, tracking session duration.

## 1. OTP Logic and Expiry Handling
- **Generation**: A 6-digit random number is generated and stored in a `Map<String, OtpData>` where the key is the email.
- **Expiry**: Each OTP is assigned an `expiryTime` (current time + 60 seconds). During validation, we check if `System.currentTimeMillis()` has exceeded this time.
- **Attempts**: We track the number of failed attempts per email. If it reaches 3, the OTP is invalidated.
- **Resend**: Generating a new OTP for an email replaces the old entry in the map, effectively resetting the expiry and attempt count.

## 2. Data Structures Used
- **Map<String, OtpData>**: Used in `OtpManager` to store OTP details per user. This allows efficient lookup and ensures that only one OTP is active per email at a time.
- **Sealed Classes**: Used for `AuthStep` and `ValidationResult` to represent mutually exclusive states (Login vs OTP vs Session) and (Success vs Expired vs Invalid), ensuring exhaustive handling of states in the UI and ViewModel.
- **StateFlow**: Used in the `ViewModel` to provide a single source of truth for the UI, adhering to the Unidirectional Data Flow (UDF) pattern.

## 3. External SDK Choice
- **Timber**: Chosen for logging. It provides a clean, tag-based logging API that is easy to initialize and allows logging to different trees (e.g., DebugTree for local development).
- **Events Logged**:
    - OTP Generated
    - OTP Validation Success
    - OTP Validation Failure (with reason: Expired, Invalid, or Max Attempts)
    - Logout

## 4. AI Usage vs. Self Implementation
- **AI Usage**: Used for scaffolding the initial Gradle dependency list for Jetpack Compose and for generating the `SimpleDateFormat` pattern for the session start time.
- **Self Implementation**:
    - **Logic**: The state machine logic in `AuthViewModel` and the `OtpManager` validation logic were custom-built to strictly follow the "OTP Rules" provided in the prompt.
    - **UI**: Compose screens were built from scratch to demonstrate use of `LaunchedEffect` for timers, `remember` for local state, and state hoisting to the ViewModel.
    - **Architecture**: Implemented UDF where the UI emits events and the ViewModel updates state.

## How to Run
1. Open the project in Android Studio (Ladybug or newer recommended).
2. Sync Gradle.
3. Run the `app` module on an emulator or physical device.
4. Enter any valid email format and tap "Send OTP".
5. Use the OTP displayed in the message (for demo purposes) to log in.
