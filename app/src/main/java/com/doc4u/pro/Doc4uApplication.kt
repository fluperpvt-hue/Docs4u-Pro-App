package com.doc4u.pro

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class Doc4uApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
