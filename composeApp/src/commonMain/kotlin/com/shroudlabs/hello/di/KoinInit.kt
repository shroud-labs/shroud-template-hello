package com.shroudlabs.hello.di

import org.koin.core.context.startKoin

// Called once per process: from the Android Application and from the iOS app's init.
fun initKoin() {
    startKoin {
        modules(appModule)
    }
}
