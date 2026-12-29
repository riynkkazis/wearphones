package com.wearphones.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val WpBackground = Color(0xFF000000)
val WpCard = Color(0xFF1C1C1E)
val WpCardElevated = Color(0xFF2C2C2E)
val WpDock = Color(0xFF21211F)
val WpAccent = Color(0xFFCBB194)       // Champagne rim (ref 232278)
val WpSubPill = Color(0xFFEBE5DD)      // Active sub-pill (ref 232278)
val WpGreen = Color(0xFF30D158)        // Battery ring green (ref 232281)
val WpTextPrimary = Color(0xFFFFFFFF)
val WpTextSecondary = Color(0xFF8E8E93)
val WpDivider = Color(0xFF2C2C2E)

private val WearPhonesColorScheme = darkColorScheme(
    primary = WpAccent,
    onPrimary = Color.Black,
    secondary = WpGreen,
    onSecondary = Color.Black,
    background = WpBackground,
    onBackground = WpTextPrimary,
    surface = WpCard,
    onSurface = WpTextPrimary,
    surfaceVariant = WpCardElevated,
    onSurfaceVariant = WpTextSecondary
)

@Composable
fun WearPhonesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WearPhonesColorScheme,
        content = content
    )
}
