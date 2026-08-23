package com.example.leobank

import android.app.Application
import com.google.firebase.FirebaseApp

class LeoBankApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
