package com.shroudlabs.hello.di

import com.shroudlabs.hello.data.GreetingRepository
import com.shroudlabs.hello.home.HomeViewModel
import com.shroudlabs.hello.main.MainViewModel
import com.shroudlabs.hello.stats.StatsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    singleOf(::GreetingRepository)
    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::StatsViewModel)
}
