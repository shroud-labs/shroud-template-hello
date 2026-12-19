package com.shroudlabs.hello

import android.app.Application
import com.shroudlabs.hello.di.initKoin

class HelloApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
