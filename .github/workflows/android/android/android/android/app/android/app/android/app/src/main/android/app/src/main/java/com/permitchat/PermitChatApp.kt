package com.permitchat

import android.app.Application

class PermitChatApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        @Volatile
        lateinit var instance: PermitChatApp
            private set
    }
}
