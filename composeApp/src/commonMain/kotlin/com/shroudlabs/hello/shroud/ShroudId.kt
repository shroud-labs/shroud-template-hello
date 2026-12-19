package com.shroudlabs.hello.shroud

import androidx.compose.ui.Modifier

/**
 * Stable ID that lets Shroud map a tap in its preview to this node's source.
 * Shroud's interpreter reads it; in the compiled app (debug and release) it does nothing.
 */
@Suppress("UnusedParameter")
fun Modifier.shroudId(id: String): Modifier = this
