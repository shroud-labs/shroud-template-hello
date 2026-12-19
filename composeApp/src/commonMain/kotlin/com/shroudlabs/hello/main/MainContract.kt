package com.shroudlabs.hello.main

// User actions on the main frame (top bar with tabs). MainViewModel implements them.
interface MainContract {
    fun onTabSelected(tab: Int)
}
