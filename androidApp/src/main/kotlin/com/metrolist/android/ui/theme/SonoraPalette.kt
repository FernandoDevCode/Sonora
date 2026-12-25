package com.metrolist.android.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.settings.ThemePaletteStyle
import com.metrolist.shared.ui.theme.themeColorScheme

// Sonora visual reference: N-Stop db8df335, core/ui/theme/{Color,Theme}.kt.
internal val SonoraDarkScheme by lazy { sonoraScheme(true) }
internal val SonoraLightScheme by lazy { sonoraScheme(false) }

private fun sonoraScheme(dark: Boolean): ColorScheme {
    val canvas = if (dark) Color(0xFF0E1115) else Color(0xFFF6F7F9)
    val card = if (dark) Color(0xFF191D23) else Color.White
    val raised = if (dark) Color(0xFF232831) else Color(0xFFE8EAEE)
    val text = if (dark) Color(0xFFF4F5F7) else Color(0xFF181C22)
    val accent = if (dark) text else Color(0xFF242A34)
    val inverse = if (dark) canvas else Color.White
    val container = if (dark) Color(0xFF343944) else Color(0xFFE0E4E9)
    val secondary = if (dark) Color(0xFFD4D8E0) else Color(0xFF424A57)
    return themeColorScheme(Color(0xFF343944), dark, ThemePaletteStyle.NEUTRAL).copy(
        background = canvas,
        onBackground = text,
        surface = card,
        surfaceTint = accent,
        onSurface = text,
        surfaceVariant = raised,
        onSurfaceVariant = if (dark) Color(0xFFB4B8C4) else Color(0xFF505866),
        surfaceContainerLowest = if (dark) canvas else card,
        surfaceContainerLow = if (dark) card else canvas,
        surfaceContainer = if (dark) card else canvas,
        surfaceContainerHigh = raised,
        surfaceContainerHighest = raised,
        primary = accent,
        onPrimary = inverse,
        primaryContainer = container,
        onPrimaryContainer = if (dark) secondary else text,
        secondary = secondary,
        onSecondary = inverse,
        secondaryContainer = if (dark) container else Color(0xFFF4F5F7),
        onSecondaryContainer = text,
        tertiary = if (dark) secondary else Color(0xFF343944),
        onTertiary = inverse,
    )
}
