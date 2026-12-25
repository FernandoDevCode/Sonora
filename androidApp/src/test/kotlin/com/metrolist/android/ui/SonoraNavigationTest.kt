package com.metrolist.android.ui

import com.metrolist.shared.ui.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Test

class SonoraNavigationTest {
    @Test
    fun phoneTabsFollowSonoraOrder() {
        assertEquals(
            listOf(Screen.Home, Screen.Browse("FEmusic_explore"), Screen.Radio, Screen.Search, Screen.Library, Screen.Liked),
            visibleNavigationItems(true, true, true, true),
        )
    }

    @Test
    fun hiddenGroupsAndAlternateLayoutsRemainUsable() {
        assertEquals(listOf(Screen.Search), visibleNavigationItems(true, false, true, false))
        assertEquals(listOf(Screen.EasterEgg), visibleNavigationItems(true, false, false, false))
        assertEquals(listOf(Screen.Home, Screen.Search, Screen.Library), visibleNavigationItems(false, true, true, true))
    }
}
