package com.shroudlabs.hello.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shroudlabs.hello.shroud.shroudId

// Shroud previews this file with its interpreter: keep it inside the subset in CLAUDE.md.

@Composable
fun StatsContent(title: String) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp).shroudId("stats/root")) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.shroudId("stats/title"),
        )
        Spacer(modifier = Modifier.height(8.dp).shroudId("stats/title_spacing"))
        Text(
            "Your stats will show up here.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.shroudId("stats/empty_message"),
        )
    }
}

@Composable
fun StatsPreview() {
    StatsContent(title = "Stats")
}
