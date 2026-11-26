package com.hmxos.home.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// HMX identity tokens from plan.md section 6 (Phase 1 uses the dark scheme only).
val Obsidian = Color(0xFF08090B)
val Porcelain = Color(0xFFF2F3F5)
val Graphite = Color(0xFF1B1D21)
val GlacierTeal = Color(0xFF2FD4C4)

private val HmxDarkColorScheme = darkColorScheme(
    primary = GlacierTeal,
    onPrimary = Obsidian,
    secondary = GlacierTeal,
    background = Obsidian,
    onBackground = Porcelain,
    surface = Graphite,
    onSurface = Porcelain,
    surfaceVariant = Graphite,
    onSurfaceVariant = Porcelain,
)

@Composable
fun HmxHomeTheme(content: @Composable () -> Unit) {
    // No dynamic color, no blur, no expensive effects: tuned for low-memory devices.
    MaterialTheme(colorScheme = HmxDarkColorScheme, content = content)
}
