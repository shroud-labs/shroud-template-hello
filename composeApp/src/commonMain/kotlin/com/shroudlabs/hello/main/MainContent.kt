package com.shroudlabs.hello.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shroudlabs.hello.shroud.shroudId

// Shroud previews this file with its interpreter: keep it inside the subset in CLAUDE.md.
// Tabs: 0 = Stats, 1 = Home (same as STATS_TAB and HOME_TAB in MainUiState.kt).

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().shroudId("main/root")) {
        TopAppBar(
            title = { Text("Hello", modifier = Modifier.shroudId("main/title")) },
            modifier = Modifier.shroudId("main/top_bar"),
        )
        Row(modifier = Modifier.fillMaxWidth().shroudId("main/tabs")) {
            Column(
                modifier = Modifier.weight(1f).clickable { onTabSelected(0) }.shroudId("main/tab_stats"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Stats",
                    color = if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(vertical = 12.dp).shroudId("main/tab_stats_label"),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(if (selectedTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .shroudId("main/tab_stats_indicator"),
                )
            }
            Column(
                modifier = Modifier.weight(1f).clickable { onTabSelected(1) }.shroudId("main/tab_home"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Home",
                    color = if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(vertical = 12.dp).shroudId("main/tab_home_label"),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(if (selectedTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .shroudId("main/tab_home_indicator"),
                )
            }
        }
    }
}

@Composable
fun MainPreview() {
    var selectedTab by remember { mutableStateOf(1) }
    Column(modifier = Modifier.fillMaxSize().shroudId("main/preview_root")) {
        MainContent(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
        // Stand-in for the Stats and Home screens, which are previewed from their own files.
        Text(
            if (selectedTab == 0) "Stats" else "Hello, World!",
            modifier = Modifier.padding(24.dp).shroudId("main/preview_body"),
        )
    }
}
