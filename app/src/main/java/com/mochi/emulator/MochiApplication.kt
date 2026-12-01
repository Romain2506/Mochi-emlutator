package com.mochi.emulator

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MochiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any global configuration here
    }
}