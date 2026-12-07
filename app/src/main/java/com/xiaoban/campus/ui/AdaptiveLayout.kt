package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** Keep reading widths usable on tablets and landscape without scaling text or touch targets. */
@Composable
fun ResponsiveAppFrame(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Canvas), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 720.dp).fillMaxSize()) { content() }
    }
}

/** Use the actual available width, including split-screen, and the user's font scale. */
@Composable
fun AdaptivePair(
    modifier: Modifier = Modifier,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit
) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth / fontScale < 280.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                first(Modifier.fillMaxWidth())
                second(Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                first(Modifier.weight(1f))
                second(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ActionPair(secondary: String, onSecondary: () -> Unit, primary: String, onPrimary: () -> Unit) {
    AdaptivePair(
        first = { SecondaryAction(secondary, onSecondary, it) },
        second = { PrimaryAction(primary, onPrimary, it) }
    )
}
