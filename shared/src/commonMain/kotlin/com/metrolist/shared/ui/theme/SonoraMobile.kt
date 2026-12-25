package com.metrolist.shared.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Only the touch Android host opts into the v252 visual treatment.
val LocalSonoraMobile = staticCompositionLocalOf { false }

@Composable
internal fun sonoraHeading(fallback: TextStyle): TextStyle =
    if (LocalSonoraMobile.current) {
        MaterialTheme.typography.headlineSmall.copy(
            fontSize = 21.sp,
            lineHeight = 27.sp,
            letterSpacing = (-0.45).sp,
            fontWeight = FontWeight.SemiBold,
        )
    } else {
        fallback
    }

@Composable
internal fun sonoraTitle(fallback: TextStyle): TextStyle =
    if (LocalSonoraMobile.current) {
        MaterialTheme.typography.displayMedium.copy(
            fontSize = 24.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.6).sp,
            fontWeight = FontWeight.Bold,
        )
    } else {
        fallback
    }

internal fun artistNameSize(length: Int): Int =
    when {
        length <= 3 -> 56
        length <= 12 -> 37
        length <= 19 -> 30
        else -> 24
    }
