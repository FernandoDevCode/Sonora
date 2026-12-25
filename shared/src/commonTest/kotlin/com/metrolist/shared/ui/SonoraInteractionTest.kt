package com.metrolist.shared.ui

import com.metrolist.shared.ui.screens.SearchQuerySync
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SonoraInteractionTest {
    @Test
    fun delayedEchoNeverReplacesNewerInput() {
        val sync = SearchQuerySync("")
        assertFalse(sync.edited(""))
        assertTrue(sync.edited("Da"))
        assertTrue(sync.edited("Daft"))
        assertFalse(sync.receive("Da"))
        assertTrue(sync.edited("Daft Punk"))
        assertFalse(sync.receive("Daft Punk"))
        assertTrue(sync.receive("Daft"))
        assertFalse(sync.edited("Daft"))
    }

    @Test
    fun backspaceCanReturnToOriginalQueryBeforeRecomposition() {
        val sync = SearchQuerySync("a")
        assertTrue(sync.edited("ab"))
        assertTrue(sync.edited("a"))
        assertFalse(sync.receive("a"))
        assertTrue(sync.receive("ab"))
    }

    @Test
    fun clearAndHistoryAreAppliedWithoutRestartingSearch() {
        val sync = SearchQuerySync("test")
        assertTrue(sync.edited("test1"))
        assertTrue(sync.receive(""))
        assertFalse(sync.edited(""))
        assertTrue(sync.receive("test1"))
        assertFalse(sync.edited("test1"))
    }
}
