/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.content.Context
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.metrolist.android.R
import com.metrolist.android.utils.AppFontManager
import com.metrolist.android.utils.QuickFontManager
import com.metrolist.shared.settings.FontOption
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.MetrolistTypography
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val sonoraText by lazy {
    FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
    )
}

private val sonoraHeadings by lazy {
    FontFamily(
        Font(R.font.space_grotesk_semibold, FontWeight.SemiBold),
        Font(R.font.space_grotesk_bold, FontWeight.Bold),
    )
}

@Composable
fun getAppTypography(): Typography {
    val context = LocalContext.current
    val appFont = Settings.shared.appFont
    val customFontFile = Settings.shared.androidCustomFontFile
    val activeFontId = Settings.shared.androidActiveFontId
    val font by produceState<FontFamily>(FontFamily.Default, appFont, customFontFile, activeFontId) {
        value = withContext(Dispatchers.IO) { resolveFontFamily(context, appFont, customFontFile, activeFontId) }
    }
    val typography = MetrolistTypography()
    val useSonora = activeFontId.isEmpty() && appFont == FontOption.SYSTEM
    val headings = if (useSonora) sonoraHeadings else font
    val body = if (useSonora) sonoraText else font

    return Typography(
        fontFamily = body,
        displayLarge = typography.displayLarge.copy(fontFamily = headings, fontWeight = FontWeight.Bold),
        displayMedium = typography.displayMedium.copy(fontFamily = headings, fontWeight = FontWeight.Bold),
        displaySmall = typography.displaySmall.copy(fontFamily = headings, fontWeight = FontWeight.Bold),
        headlineLarge = typography.headlineLarge.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
        headlineMedium = typography.headlineMedium.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
        headlineSmall = typography.headlineSmall.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
        titleLarge = typography.titleLarge.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
        titleMedium = typography.titleMedium.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
        titleSmall = typography.titleSmall.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
        bodyLarge = typography.bodyLarge.copy(fontFamily = body),
        bodyMedium = typography.bodyMedium.copy(fontFamily = body),
        bodySmall = typography.bodySmall.copy(fontFamily = body),
        labelLarge = typography.labelLarge.copy(fontFamily = body),
        labelMedium = typography.labelMedium.copy(fontFamily = body),
        labelSmall = typography.labelSmall.copy(fontFamily = body),
    )
}

private fun resolveFontFamily(
    context: Context,
    appFont: FontOption,
    customFontFile: String,
    activeFontId: String,
): FontFamily {
    when (activeFontId) {
        QuickFontManager.SYSTEM_ID -> {
            return FontFamily.Default
        }

        QuickFontManager.CUSTOM_ID -> {
            return AppFontManager.loadFontFamily(context, customFontFile)
        }

        else -> {
            if (QuickFontManager.isSupportedId(activeFontId)) {
                return QuickFontManager.loadFontFamily(context, activeFontId)
            }
        }
    }

    if (activeFontId.isNotEmpty()) return FontFamily.Default

    if (appFont == FontOption.GOOGLE_SANS) {
        return QuickFontManager.loadFontFamily(context, QuickFontManager.GOOGLE_SANS_ID)
    }

    if (customFontFile.isNotBlank()) {
        val customFont = AppFontManager.loadFontFamily(context, customFontFile)
        if (customFont != FontFamily.Default) return customFont
    }

    return FontFamily.Default
}
