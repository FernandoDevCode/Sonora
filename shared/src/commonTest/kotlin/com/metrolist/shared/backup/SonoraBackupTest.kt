package com.metrolist.shared.backup

import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playlistimport.ImportProgressState
import com.metrolist.shared.playlistimport.PlaylistImportReport
import com.metrolist.shared.playlistimport.PlaylistImportStatusManager
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SonoraBackupTest {
    @Test
    fun onlyTheCurrentImportPublishesItsCounts() {
        val state = PlaylistImportStatusManager
        val old = state.startImport("Old", "file")
        val latest = state.startImport("New", "file")
        val result = ImportProgressState.Completed("List", 6, 5, 3, "Library")
        state.complete(old, result)
        assertNull(state.report.value)
        state.complete(latest, result)
        state.dismiss(latest)
        assertEquals(PlaylistImportReport(6, 5, 3), state.report.value)
        val next = state.startImport("Other", "file")
        assertNull(state.report.value)
        state.clear(next)
    }

    @Test
    fun acceptsLegacyLikesWithoutInferringACatalog() {
        val saved = SongItem("a5uQMwRMHcs", "Saved", null, emptyList(), null)
        val json = Json.encodeToString(listOf(saved, saved.copy(id = "4D7u5KF7SP8", catalog = SongCatalog.YOUTUBE)))
        validateLikedSongsBackup(json)
        assertEquals(listOf(null, SongCatalog.YOUTUBE), Json.decodeFromString<List<SongItem>>(json).map { it.catalog })
    }

    @Test
    fun rejectsDamagedLikesAndUnknownCatalogs() {
        val song = SongItem("a5uQMwRMHcs", "Saved", null, emptyList(), null, catalog = SongCatalog.YOUTUBE)
        val json = Json.encodeToString(listOf(song))
        for (broken in listOf(json.dropLast(1), json.replace("YOUTUBE", "INVALID"), json.replace(song.id, ""))) {
            assertFailsWith<IllegalArgumentException> { validateLikedSongsBackup(broken) }
        }
        validateLikedSongsBackup("[]")
    }
}
