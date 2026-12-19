package com.shroudlabs.hello

import androidx.compose.runtime.Composable
import com.shroudlabs.hello.designsystem.HelloTheme
import com.shroudlabs.hello.home.HomeRoute

@Composable
fun App() {
    HelloTheme {
        HomeRoute()
    }
}
