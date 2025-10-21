package com.langx.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LangXApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
    }
}
