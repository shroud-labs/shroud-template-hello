package com.shroudlabs.hello.di

import com.shroudlabs.hello.data.BitcoinPriceRepository
import com.shroudlabs.hello.data.GreetingRepository
import com.shroudlabs.hello.home.HomeViewModel
import com.shroudlabs.hello.main.MainViewModel
import com.shroudlabs.hello.stats.StatsViewModel
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    // OkHttp on Android, Darwin on iOS: picked automatically from the platform dependencies.
    single { HttpClient { expectSuccess = true } }
    singleOf(::GreetingRepository)
    singleOf(::BitcoinPriceRepository)
    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::StatsViewModel)
}
