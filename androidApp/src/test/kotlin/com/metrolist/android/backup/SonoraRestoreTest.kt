package com.metrolist.android.backup

import android.app.Application
import android.net.Uri
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.metrolist.android.BuildConfig
import com.metrolist.shared.backup.BACKUP_DATABASE_ENTRY
import com.metrolist.shared.backup.BACKUP_MANIFEST_ENTRY
import com.metrolist.shared.backup.BACKUP_SETTINGS_ENTRY
import com.metrolist.shared.backup.ForeignLibrary
import com.metrolist.shared.backup.ForeignLibraryFamily
import com.metrolist.shared.backup.ForeignPlay
import com.metrolist.shared.backup.ForeignPlaylist
import com.metrolist.shared.backup.ForeignSong
import com.metrolist.shared.backup.LIKED_SONGS_SETTING_KEY
import com.metrolist.shared.backup.importForeignLibrary
import com.metrolist.shared.backup.previewForeignImport
import com.metrolist.shared.db.entities.Event
import com.metrolist.shared.db.entities.PlaylistEntity
import com.metrolist.shared.db.entities.PlaylistSongMap
import com.metrolist.shared.db.entities.SongEntity
import com.metrolist.shared.db.getDatabaseBuilder
import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.PortableSetting
import com.metrolist.shared.settings.PortableSettings
import com.metrolist.shared.settings.SettingType
import com.metrolist.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, application = Application::class, sdk = [26, 34])
class SonoraRestoreTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val id = "a5uQMwRMHcs"

    @Before
    fun setup() {
        context.deleteDatabase(BACKUP_DATABASE_ENTRY)
        Settings.replaceSharedForTest(Settings(MapSettings()))
    }

    @After
    fun cleanup() {
        Settings.replaceSharedForTest(null)
        context.deleteDatabase(BACKUP_DATABASE_ENTRY)
    }

    // Synthetic v1 archive produced independently with Node zlib and AES-256-GCM.
    private val sampleCode = "SONORA1.AQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQE"

    private fun sampleArchive() =
        java.util.Base64.getDecoder().decode(
            "U05SAQICAgICAgICAgICAhhdwUlKV8H908YxWA3MAIK2MC6lU37w2dOYFLbklUYkphF9B6fnlWx89fTNKPJ+hkVW76IK1mzdXTAgwd2oft42jQXb6hLdC1Fka6ppJ/nD8PTdKDCXN9vD2UAL2IHTgXq1VDR9/r7QE3aG9VjA8wjxVCxXFGEf/5brJNYGWq3omsvZOhim8yD7EHKRAc8fFUDcMv+OKg/SerclolJH72QiLvT6T/Y9X+ow4ieW5BDtzy1fNrBBFC0pWBlIg1YhpHGjijPmDvE1WN7pB1QDB1A2f/AD7kZ3558rZNskuX5nTds+yUBprHkvZRTPOA9ToJisvh3PJ1NhWkRrC05dwMWavgPL/KCjpFS3ruk5avQTu40KkaJ0e95Mp7tNxKNAiKG5FUqHpaPw9DCEU9Ko6VZJU7tBbNoWUXrT",
        )

    @Test
    fun linkingCodeMergesExactLikesAndRepeatedPlaylistEntriesOnce() =
        runBlocking {
            val db = getDatabaseBuilder(context).build()
            try {
                val plan = SonoraLibrary.receive(sampleCode) { sampleArchive() }
                assertEquals(2, plan.skipped)
                assertEquals(
                    listOf(id, "jNQXAC9IVRw", id),
                    plan.library.playlists
                        .single()
                        .songIds,
                )
                assertEquals(0, db.previewForeignImport(plan.library).existing)
                val imported = mutableListOf<SongItem>()
                val first = db.importForeignLibrary(plan.library) { imported.addAll(it) }
                assertEquals(2, first.likes)
                assertEquals(listOf(id, "jNQXAC9IVRw"), imported.map { it.id })
                assertTrue(imported.all { it.catalog == SongCatalog.YOUTUBE })
                assertEquals(0, db.importForeignLibrary(plan.library) {}.likes)
                val maps = db.dao().playlistSongMaps(id)
                assertEquals(2, maps.size)
                assertTrue(maps.all { it.catalog == SongCatalog.YOUTUBE })
            } finally {
                db.close()
            }
        }

    @Test
    fun rejectsBadCodesBeforeNetworkAndModifiedArchivesBeforeImport() {
        var called = false
        assertTrue(
            runCatching {
                SonoraLibrary.receive("invalid") {
                    called = true
                    sampleArchive()
                }
            }.isFailure,
        )
        assertTrue(!called)
        assertTrue(runCatching { SonoraLibrary.receive(sampleCode.replace("AQEB", "BQEB")) { sampleArchive() } }.isFailure)
        val damaged = sampleArchive()
        damaged[17] = (damaged[17].toInt() xor 1).toByte()
        assertTrue(runCatching { SonoraLibrary.receive(sampleCode) { damaged } }.isFailure)
    }

    @Test
    fun malformedLikesCannotOverwriteLocalSettings() {
        val settings = Settings.shared
        val saved = SongItem(id, "Video", null, emptyList(), null, catalog = SongCatalog.YOUTUBE)
        val original = Json.encodeToString(listOf(saved))
        settings.likedSongsJson = original
        settings.accountName = "Local"
        val malformed =
            PortableSettings(
                entries =
                    listOf(
                        PortableSetting("accountName", SettingType.STRING, "Other"),
                        PortableSetting(LIKED_SONGS_SETTING_KEY, SettingType.STRING, original.dropLast(1)),
                    ),
            )
        assertTrue(runCatching { settings.importBackupSettings(malformed) }.exceptionOrNull() is IllegalArgumentException)
        assertEquals(original, settings.likedSongsJson)
        assertEquals("Local", settings.accountName)
    }

    @Test
    fun upstreamUpdatesDisabled() {
        assertFalse(BuildConfig.UPDATER_ENABLED)
    }

    @Test
    fun previewDoesNotWriteAndReimportReportsExistingAndSkippedIds() =
        runBlocking {
            val db = getDatabaseBuilder(context).build()
            try {
                val library =
                    ForeignLibrary(
                        family = ForeignLibraryFamily.INNERTUNE,
                        songs = listOf(ForeignSong(id, "Song", liked = true), ForeignSong("local", "Local", liked = true, isLocal = true)),
                        playlists = listOf(ForeignPlaylist("List", null, listOf(id, id, "missing"))),
                        plays = listOf(ForeignPlay(id, 123000, 5000)),
                        artists = emptyList(),
                        albums = emptyList(),
                    )
                val preview = db.previewForeignImport(library)
                assertEquals(1, preview.eligible)
                assertEquals(2, preview.skipped)
                assertEquals(0, preview.existing)
                assertTrue(db.dao().songEntitiesByIds(listOf(id)).isEmpty())
                val first = db.importForeignLibrary(preview.library) {}
                assertEquals(1, first.likes)
                assertEquals(1, first.plays)
                assertEquals(1, db.previewForeignImport(library).existing)
                val second = db.importForeignLibrary(library) {}
                assertEquals(1, second.existingSongs)
                assertEquals(2, second.skippedSongs)
                assertEquals(0, second.likes)
                assertEquals(1, second.skippedPlays)
                assertEquals(2, db.dao().playlistSongMaps(id).size)
            } finally {
                db.close()
            }
        }

    @Test
    fun androidArchivePreservesLikesHistoryAndPlaylistOccurrences() =
        runBlocking {
            val archive = File(context.cacheDir, "sonora.zip")
            val db = getDatabaseBuilder(context).build()
            val saved = SongItem(id, "Video", null, emptyList(), null, catalog = SongCatalog.YOUTUBE)
            val origins = listOf(SongCatalog.YOUTUBE, SongCatalog.YT_MUSIC, null)
            try {
                Settings.shared.likedSongsJson = Json.encodeToString(listOf(saved))
                Settings.shared.likedSongIds = id
                val dao = db.dao()
                dao.upsert(SongEntity(id = id, title = saved.title, liked = true))
                dao.insert(PlaylistEntity(id = "mix", name = "Mix", isLocal = true))
                origins.forEachIndexed { index, origin ->
                    dao.insert(PlaylistSongMap(playlistId = "mix", songId = id, position = index, catalog = origin))
                    dao.insert(Event(songId = id, timestamp = LocalDateTime(2026, 1, 1, 0, index), playTime = 5000, catalog = origin))
                }
                val manager = BackupRestoreManager(context, db)
                // Exercise the document export path used by the manual backup screen.
                manager.backup(Uri.fromFile(archive)).getOrThrow()
                assertTrue(archive.length() > 0L)
                val broken = File(context.cacheDir, "truncated.zip")
                ZipFile(archive).use { source ->
                    ZipOutputStream(broken.outputStream()).use { output ->
                        for (key in listOf(BACKUP_MANIFEST_ENTRY, BACKUP_SETTINGS_ENTRY)) {
                            output.putNextEntry(ZipEntry(key))
                            source.getInputStream(source.getEntry(key)).use { it.copyTo(output) }
                            output.closeEntry()
                        }
                    }
                }
                assertTrue(manager.stageRestore { broken.inputStream() }.isFailure)
                assertFalse(BackupRestoreManager.hasPendingRestore(context))
                assertEquals(origins, dao.playlistSongMaps("mix", 0).map { it.catalog })
                dao.upsert(SongEntity(id = "later", title = "Not in archive"))
                Settings.shared.likedSongsJson = "[]"
                manager.stageRestore { archive.inputStream() }.getOrThrow()
                assertTrue(BackupRestoreManager.hasPendingRestore(context))
            } finally {
                db.close()
            }
            BackupRestoreManager.applyPendingRestore(context)
            assertFalse(BackupRestoreManager.hasPendingRestore(context))
            assertEquals(listOf(saved), Json.decodeFromString<List<SongItem>>(Settings.shared.likedSongsJson))
            val restored = getDatabaseBuilder(context).build()
            try {
                assertEquals(listOf(id), restored.dao().songEntitiesByIds(listOf(id, "later")).map { it.id })
                assertEquals(origins, restored.dao().playlistSongMaps("mix", 0).map { it.catalog })
            } finally {
                restored.close()
            }
            AndroidSQLiteDriver().open(context.getDatabasePath(BACKUP_DATABASE_ENTRY).path).use { connection ->
                connection.prepare("SELECT songId, catalog FROM event ORDER BY id").use { rows ->
                    for (origin in origins) {
                        assertTrue(rows.step())
                        assertEquals(id, rows.getText(0))
                        assertEquals(origin?.name, if (rows.isNull(1)) null else rows.getText(1))
                    }
                    assertFalse(rows.step())
                }
            }
        }
}
