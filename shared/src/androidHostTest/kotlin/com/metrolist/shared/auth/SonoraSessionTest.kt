package com.metrolist.shared.auth

import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class SonoraSessionTest {
    private val guest = SongItem("guest", "Clip", null, emptyList(), null, catalog = SongCatalog.YOUTUBE)
    private val remote = guest.copy(id = "remote", catalog = null)

    @Before
    fun setup() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        SongLikeState.refreshFromSettings()
    }

    @After
    fun cleanup() {
        Settings.replaceSharedForTest(null)
    }

    @Test
    fun removedGuestLikeStaysRemovedAcrossReturnToSameAccount() {
        val other = guest.copy(id = "other", catalog = SongCatalog.YT_MUSIC)
        SongLikeState.replaceLikesLocally(listOf(guest, other))
        Settings.shared.dataSyncId = "account-a"
        SongLikeState.activateCurrentAccount()
        SongLikeState.refreshFromSettings()
        SongLikeState.replaceLikesLocally(listOf(other, remote))
        Settings.shared.dataSyncId = ""
        SongLikeState.activateCurrentAccount()
        assertEquals(listOf(other), SongLikeState.likedSongs.value)
        assertEquals("[]", Settings.shared.likedSongsBeforeLoginJson)

        Settings.shared.dataSyncId = "account-a"
        SongLikeState.activateCurrentAccount()
        SongLikeState.replaceLikesFromRemote(listOf(remote, other.copy(catalog = null)))
        Settings.shared.dataSyncId = ""
        SongLikeState.activateCurrentAccount()
        assertEquals(listOf(other), SongLikeState.likedSongs.value)
    }

    @Test
    fun switchingAccountsDoesNotApplyPreviousGuestIdsToAnotherAccount() {
        SongLikeState.replaceLikesLocally(listOf(guest))
        Settings.shared.dataSyncId = "account-a"
        SongLikeState.activateCurrentAccount()
        Settings.shared.dataSyncId = "account-b"
        SongLikeState.activateCurrentAccount()
        assertTrue(SongLikeState.likedSongs.value.isEmpty())
        SongLikeState.replaceLikesFromRemote(listOf(guest.copy(catalog = null)))
        Settings.shared.dataSyncId = ""
        SongLikeState.activateCurrentAccount()
        assertTrue(SongLikeState.likedSongs.value.isEmpty())
    }

    @Test
    fun oldSettingsWithoutGuestIdsKeepExistingLibraryPolicy() {
        Settings.shared.dataSyncId = "account-a"
        val saved = guest.copy(libraryAddedAt = 1L)
        SongLikeState.replaceLikesLocally(listOf(remote, saved))
        Settings.shared.dataSyncId = ""
        SongLikeState.activateCurrentAccount()
        assertEquals(listOf(saved), SongLikeState.likedSongs.value)
    }

    @Test
    fun guestSelectionSurvivesSyncAndLogoutWithoutKeepingRemoteOnlyLikes() =
        runBlocking {
            SongLikeState.replaceLikesLocally(listOf(guest))
            Settings.shared.dataSyncId = "test-channel"
            Settings.shared.accountName = "test"
            SongLikeState.activateCurrentAccount()
            SongLikeState.replaceLikesFromRemote(listOf(remote, guest.copy(catalog = null)))
            assertEquals(setOf(guest.id, remote.id), SongLikeState.likedSongIds.value)
            var cleared = false
            AuthManager().clearAllCredentials { cleared = true }.getOrThrow()
            assertTrue(cleared)
            assertEquals("", Settings.shared.dataSyncId)
            assertEquals("", Settings.shared.accountName)
            assertEquals(listOf(guest), SongLikeState.likedSongs.value)
            assertEquals(listOf(guest), Json.decodeFromString<List<SongItem>>(Settings.shared.likedSongsJson))
        }
}
