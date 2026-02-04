package com.example.passwordless

import android.app.Application
import timber.log.Timber

class PasswordlessApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}