package com.permitchat

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class PermitChatApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Follow system Light/Dark mode by default
        AppCompatDelegate.setDefaultNightMode(
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
    }

    companion object {
        @Volatile
        lateinit var instance: PermitChatApp
            private set
    }
}
