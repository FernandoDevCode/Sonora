package com.metrolist.android.ui.theme

import androidx.compose.ui.graphics.Color
import com.metrolist.shared.ui.theme.isLegible
import com.metrolist.shared.ui.theme.pureBlack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SonoraPaletteTest {
    @Test
    fun staticSchemesKeepContrastAndBlackSurfaces() {
        assertTrue(SonoraLightScheme.isLegible(false))
        assertTrue(SonoraDarkScheme.isLegible(true))
        val black = SonoraDarkScheme.pureBlack()
        assertTrue(black.isLegible(true))
        assertEquals(Color.Black, black.surface)
        assertEquals(Color.Black, black.surfaceContainerHighest)
        assertEquals(SonoraDarkScheme.primary, black.primary)
    }
}
