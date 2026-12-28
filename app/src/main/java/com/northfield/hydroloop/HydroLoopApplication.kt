package com.northfield.hydroloop

import android.app.Application
import com.google.firebase.FirebaseApp

class HydroLoopApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
