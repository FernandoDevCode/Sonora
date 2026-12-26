@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens.settings

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.metrolist.android.R
import com.metrolist.android.playlistimport.AmazonMusicLoginScreen
import com.metrolist.android.playlistimport.AndroidPlaylistImportTransfer
import com.metrolist.android.playlistimport.AppleMusicLoginScreen
import com.metrolist.android.playlistimport.DeezerLoginScreen
import com.metrolist.android.playlistimport.PlaylistImportPreparationType
import com.metrolist.android.playlistimport.TidalLoginScreen
import com.metrolist.android.playlistimport.containsAndroidInaccessibleReference
import com.metrolist.android.playlistimport.preparePlaylistBatch
import com.metrolist.android.playlistimport.preparePlaylistPreview
import com.metrolist.android.playlistimport.readPlaylistFile
import com.metrolist.android.spotifyimport.SpotifyLoginScreen
import com.metrolist.android.spotifyimport.SpotifyPlaylistPickerSheet
import com.metrolist.android.spotifyimport.SpotifyPlaylistPreviewSheet
import com.metrolist.android.spotifyimport.androidSpotifyImportManager
import com.metrolist.android.ui.component.TaskBottomSheet
import com.metrolist.android.utils.displayName
import com.metrolist.android.utils.launchSafely
import com.metrolist.shared.amazonmusicimport.AmazonMusicImportManager
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.PlaylistEntity
import com.metrolist.shared.deezerimport.DeezerImportManager
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.backup_restore_title
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.import_action_start
import com.metrolist.shared.generated.resources.import_apple_music_account_playlists
import com.metrolist.shared.generated.resources.import_choose_single_playlist
import com.metrolist.shared.generated.resources.import_connect_amazon_music_account
import com.metrolist.shared.generated.resources.import_connect_apple_music_account
import com.metrolist.shared.generated.resources.import_connect_deezer_account
import com.metrolist.shared.generated.resources.import_connect_spotify_account
import com.metrolist.shared.generated.resources.import_connect_tidal_account
import com.metrolist.shared.generated.resources.import_destination_favorites
import com.metrolist.shared.generated.resources.import_duplicate_playlist_import_anyway
import com.metrolist.shared.generated.resources.import_duplicate_playlist_message
import com.metrolist.shared.generated.resources.import_duplicate_playlist_skip
import com.metrolist.shared.generated.resources.import_duplicate_playlist_title
import com.metrolist.shared.generated.resources.import_error_details_title
import com.metrolist.shared.generated.resources.import_error_empty_playlist
import com.metrolist.shared.generated.resources.import_paste_amazon_hint
import com.metrolist.shared.generated.resources.import_paste_amazon_prompt
import com.metrolist.shared.generated.resources.import_paste_apple_music_hint
import com.metrolist.shared.generated.resources.import_paste_apple_music_link
import com.metrolist.shared.generated.resources.import_paste_deezer_hint
import com.metrolist.shared.generated.resources.import_paste_deezer_link
import com.metrolist.shared.generated.resources.import_paste_spotify_hint
import com.metrolist.shared.generated.resources.import_paste_spotify_link
import com.metrolist.shared.generated.resources.import_paste_tidal_hint
import com.metrolist.shared.generated.resources.import_paste_tidal_prompt
import com.metrolist.shared.generated.resources.import_paste_youtube_hint
import com.metrolist.shared.generated.resources.import_paste_youtube_link
import com.metrolist.shared.generated.resources.import_playlists
import com.metrolist.shared.generated.resources.import_playlists_notice
import com.metrolist.shared.generated.resources.import_provider_amazon
import com.metrolist.shared.generated.resources.import_provider_amazon_desc
import com.metrolist.shared.generated.resources.import_provider_apple_music
import com.metrolist.shared.generated.resources.import_provider_apple_music_desc
import com.metrolist.shared.generated.resources.import_provider_deezer
import com.metrolist.shared.generated.resources.import_provider_deezer_desc
import com.metrolist.shared.generated.resources.import_provider_file
import com.metrolist.shared.generated.resources.import_provider_file_desc
import com.metrolist.shared.generated.resources.import_provider_spotify
import com.metrolist.shared.generated.resources.import_provider_spotify_desc
import com.metrolist.shared.generated.resources.import_provider_tidal
import com.metrolist.shared.generated.resources.import_provider_tidal_desc
import com.metrolist.shared.generated.resources.import_provider_youtube
import com.metrolist.shared.generated.resources.import_provider_youtube_desc
import com.metrolist.shared.generated.resources.import_review_playlists
import com.metrolist.shared.generated.resources.import_spotify_account_playlists
import com.metrolist.shared.generated.resources.imported_playlist
import com.metrolist.shared.generated.resources.liked_songs
import com.metrolist.shared.generated.resources.local_playlist
import com.metrolist.shared.generated.resources.n_song
import com.metrolist.shared.generated.resources.or_choose_existing_playlist
import com.metrolist.shared.generated.resources.playlist
import com.metrolist.shared.generated.resources.playlist_imports_title
import com.metrolist.shared.generated.resources.playlist_name
import com.metrolist.shared.generated.resources.sonora_playlist_report
import com.metrolist.shared.generated.resources.spotify_import_skipped_playlists
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.generated.resources.youtube_music
import com.metrolist.shared.playlistimport.AppleMusicPlaylistImporter
import com.metrolist.shared.playlistimport.CsvColumnMapping
import com.metrolist.shared.playlistimport.ImportErrorKey
import com.metrolist.shared.playlistimport.ImportException
import com.metrolist.shared.playlistimport.ImportProgressState
import com.metrolist.shared.playlistimport.ImportSourceType
import com.metrolist.shared.playlistimport.ImportedPlaylistData
import com.metrolist.shared.playlistimport.PlaylistImportManager
import com.metrolist.shared.playlistimport.PlaylistImportStatusManager
import com.metrolist.shared.playlistimport.UnifiedPlaylistImporter
import com.metrolist.shared.playlistimport.importErrorMessage
import com.metrolist.shared.spotifyimport.SpotifyImportManager
import com.metrolist.shared.spotifyimport.toLoadedPlaylist
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.tidalimport.TidalImportManager
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.ExpressiveFilterChip
import com.metrolist.shared.ui.components.PopupContent
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.menu.CsvColumnMappingDialog
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.tv.tvFocusHighlight
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import meow.nyx.spotlib.PlaylistMeta
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import timber.log.Timber
import androidx.compose.ui.res.stringResource as androidStringResource
import com.metrolist.android.ui.component.DensityAwareDialog as Dialog

enum class DestinationType {
    LOCAL,
    FAVORITES,
    SYNCED,
}

private data class AccountPlaylistChoice(
    val id: String,
    val title: String,
    val load: suspend ((Int, Int?) -> Unit) -> ImportedPlaylistData,
)

private data class AccountPlaylistPreparation(
    val source: String,
    val provider: ImportSourceType,
    val playlists: List<AccountPlaylistChoice>,
    val onClose: () -> Unit,
) : AutoCloseable {
    override fun close() = onClose()
}

private data class ApplePlaylistPreparation(
    val token: String,
    val playlists: List<PlaylistMeta>,
)

@Composable
@Suppress("FunctionName")
fun BackupRestoreScreen(onNavigateBack: () -> Unit) {
    val importedPlaylistText = stringResource(Res.string.imported_playlist)
    val playlistText = stringResource(Res.string.playlist)
    val unknownText = stringResource(Res.string.unknown)
    val importProviderSpotifyText = stringResource(Res.string.import_provider_spotify)
    val importProviderAppleMusicText = stringResource(Res.string.import_provider_apple_music)

    val context = LocalContext.current
    val database: MusicDatabase = koinInject()
    val applicationScope: CoroutineScope = koinInject()
    val scope = rememberCoroutineScope()

    val playlistImportManager =
        remember(database) {
            PlaylistImportManager(database, GlobalYouTubeRepository.instance)
        }
    val spotifyImportManager = androidSpotifyImportManager
    LaunchedEffect(spotifyImportManager) {
        withContext(Dispatchers.IO) { spotifyImportManager.restorePersistedSession() }
    }

    var playlists by remember { mutableStateOf(emptyList<PlaylistEntity>()) }
    LaunchedEffect(database) {
        database.dao().allPlaylists().collect { playlists = it }
    }
    val editablePlaylists = remember(playlists) { playlists.filter { it.isEditable } }

    var isBusy by remember { mutableStateOf(false) }
    val activeImport by PlaylistImportStatusManager.activeImport.collectAsState()
    val playlistReport by PlaylistImportStatusManager.report.collectAsState()
    val controlsEnabled = !isBusy && activeImport?.isRunning != true

    var showInputDialog by remember { mutableStateOf(false) }
    var inputDialogTitle by remember { mutableStateOf<String?>(null) }
    var inputDialogPrompt by remember { mutableStateOf<String?>(null) }
    var inputDialogHint by remember { mutableStateOf<String?>(null) }
    val inputDialogValue = remember { TextFieldState() }
    var inputDialogIsMultiline by remember { mutableStateOf(false) }
    var onInputSubmitted by remember { mutableStateOf<((String) -> Unit)?>(null) }

    var pendingImportData by remember { mutableStateOf<ImportedPlaylistData?>(null) }
    var retainedPreparationRequestId by remember { mutableStateOf<String?>(null) }
    var showDestinationPicker by remember { mutableStateOf(false) }
    var csvMapping by remember { mutableStateOf<CsvColumnMapping?>(null) }
    var returnToImportInput by remember { mutableStateOf<(() -> Unit)?>(null) }
    var destinationType by remember { mutableStateOf(DestinationType.LOCAL) }
    var selectedDestinationPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
    val customPlaylistTitle = remember { TextFieldState() }

    var errorDetails by remember { mutableStateOf<Pair<String, List<PlaylistImportManager.CsvTrack>>?>(null) }

    var duplicateWarning by remember { mutableStateOf<ImportProgressState.DuplicateDetected?>(null) }
    var pendingDuplicateDestination by remember { mutableStateOf<PlaylistImportManager.Destination?>(null) }

    var showSpotifyProviderDialog by remember { mutableStateOf(false) }
    val spotifyInputUrl = remember { TextFieldState() }
    var showSpotifyLogin by remember { mutableStateOf(false) }
    var isSpotifyAuthenticating by remember { mutableStateOf(false) }
    var spotifyAuthenticationError by remember { mutableStateOf<String?>(null) }
    var showSpotifyPlaylistPicker by remember { mutableStateOf(false) }
    var spotifyPlaylistMetas by remember { mutableStateOf<List<PlaylistMeta>?>(null) }
    var selectedSpotifyPlaylistUris by remember { mutableStateOf(emptySet<String>()) }
    var showSpotifyPreviewSheet by remember { mutableStateOf(false) }
    var accountPlaylists by remember { mutableStateOf<AccountPlaylistPreparation?>(null) }
    var spotifyLoadWarning by remember { mutableStateOf<String?>(null) }
    var loadedSpotifyPlaylists by remember { mutableStateOf<List<SpotifyImportManager.LoadedPlaylist>?>(null) }
    var previewSelectedUri by remember { mutableStateOf<String?>(null) }

    var showAppleMusicProviderDialog by remember { mutableStateOf(false) }
    val appleMusicInputUrl = remember { TextFieldState() }
    var showAppleMusicLogin by remember { mutableStateOf(false) }
    var isAppleMusicAuthenticating by remember { mutableStateOf(false) }
    var appleMusicAuthenticationError by remember { mutableStateOf<String?>(null) }
    var appleMusicUserToken by remember { mutableStateOf<String?>(null) }
    var showAppleMusicPlaylistPicker by remember { mutableStateOf(false) }
    var appleMusicPlaylistMetas by remember { mutableStateOf<List<PlaylistMeta>?>(null) }
    var selectedAppleMusicPlaylistUris by remember { mutableStateOf(emptySet<String>()) }
    var showAppleMusicPreviewSheet by remember { mutableStateOf(false) }
    var loadedAppleMusicPlaylists by remember { mutableStateOf<List<SpotifyImportManager.LoadedPlaylist>?>(null) }
    var appleMusicPreviewSelectedUri by remember { mutableStateOf<String?>(null) }

    var showDeezerProviderDialog by remember { mutableStateOf(false) }
    val deezerInputUrl = remember { TextFieldState() }
    var showDeezerLogin by remember { mutableStateOf(false) }
    var isDeezerAuthenticating by remember { mutableStateOf(false) }
    var deezerAuthenticationError by remember { mutableStateOf<String?>(null) }
    var showTidalProviderDialog by remember { mutableStateOf(false) }
    val tidalInputUrl = remember { TextFieldState() }
    var showTidalLogin by remember { mutableStateOf(false) }
    var isTidalAuthenticating by remember { mutableStateOf(false) }
    var tidalAuthenticationError by remember { mutableStateOf<String?>(null) }
    var showAmazonProviderDialog by remember { mutableStateOf(false) }
    val amazonInputUrl = remember { TextFieldState() }
    var showAmazonLogin by remember { mutableStateOf(false) }
    var isAmazonAuthenticating by remember { mutableStateOf(false) }
    var amazonAuthenticationError by remember { mutableStateOf<String?>(null) }

    val fileSource = stringResource(Res.string.import_provider_file)
    val spotifySource = stringResource(Res.string.import_provider_spotify)
    val appleMusicSource = stringResource(Res.string.import_provider_apple_music)
    val youtubeSource = stringResource(Res.string.import_provider_youtube)
    val deezerSource = stringResource(Res.string.import_provider_deezer)
    val tidalSource = stringResource(Res.string.import_provider_tidal)
    val amazonSource = stringResource(Res.string.import_provider_amazon)

    fun clearRetainedPreparationResult() {
        retainedPreparationRequestId?.let(AndroidPlaylistImportTransfer::clearPreparationResult)
        retainedPreparationRequestId = null
        returnToImportInput = null
        csvMapping = null
    }

    fun reportPreparationStartFailure(
        result: Result<String>,
        showError: Boolean = true,
        onFailure: suspend (Throwable) -> Unit = {},
    ) {
        result.exceptionOrNull()?.let { error ->
            scope.launch {
                onFailure(error)
                if (showError) errorDetails = importErrorMessage(error) to emptyList()
            }
        }
    }

    suspend fun importPlaylistFile(
        uri: Uri,
        fullFileName: String?,
    ) {
        val baseName =
            fullFileName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
                ?: importedPlaylistText
        reportPreparationStartFailure(
            AndroidPlaylistImportTransfer.prepareForeground(
                context = context,
                playlistTitle = baseName,
                source = fileSource,
                type = PlaylistImportPreparationType.IMPORT_DATA,
            ) {
                readPlaylistFile(context, uri, fullFileName.orEmpty(), baseName, fileSource).getOrThrow()
            },
        )
    }

    val playlistFileTypes =
        arrayOf(
            "text/csv",
            "text/comma-separated-values",
            "text/tab-separated-values",
            "text/plain",
            "application/json",
            "audio/x-mpegurl",
            "audio/mpegurl",
            "*/*",
        )

    val filePickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                scope.launch { importPlaylistFile(uri, context.displayNameOf(uri)) }
            }
        }

    fun openPlaylistFile() {
        returnToImportInput = ::openPlaylistFile
        filePickerLauncher.launchSafely(context, playlistFileTypes)
    }

    fun startUnifiedImport(
        data: ImportedPlaylistData,
        destination: PlaylistImportManager.Destination,
        ignoreDuplicate: Boolean = false,
    ) {
        val targetTitle = customPlaylistTitle.text.toString().ifBlank { data.title }
        applicationScope.launch(Dispatchers.Main.immediate) {
            isBusy = true
            try {
                if (!ignoreDuplicate) {
                    val dup = UnifiedPlaylistImporter.checkForDuplicate(database, targetTitle, destination)
                    if (dup != null) {
                        duplicateWarning = dup
                        pendingDuplicateDestination = destination
                        return@launch
                    }
                }
                pendingImportData = null
                PlaylistImportStatusManager.activeImport.value
                    ?.id
                    ?.let(PlaylistImportStatusManager::dismiss)
                clearRetainedPreparationResult()
                AndroidPlaylistImportTransfer
                    .start(context, playlistImportManager, data, targetTitle, destination)
                    .onFailure { error ->
                        val message = importErrorMessage(error)
                        errorDetails = message to emptyList()
                    }
            } finally {
                isBusy = false
            }
        }
    }

    fun startBatchImport(
        loaded: List<SpotifyImportManager.LoadedPlaylist>,
        source: String,
        provider: ImportSourceType,
    ) {
        val imports = preparePlaylistBatch(loaded, source, provider)
        applicationScope.launch(Dispatchers.Main.immediate) {
            isBusy = true
            try {
                clearRetainedPreparationResult()
                AndroidPlaylistImportTransfer
                    .startBatch(context, playlistImportManager, imports)
                    .onFailure { error -> errorDetails = importErrorMessage(error) to emptyList() }
            } finally {
                isBusy = false
            }
        }
    }

    fun openLinkOrTextInput(
        titleRes: StringResource,
        promptRes: StringResource,
        hintRes: StringResource,
        isMultiline: Boolean = false,
        onSubmit: (String) -> Unit,
    ) {
        scope.launch {
            inputDialogTitle = getString(titleRes)
            inputDialogPrompt = getString(promptRes)
            inputDialogHint = getString(hintRes)
            inputDialogIsMultiline = isMultiline
            inputDialogValue.clearText()
            onInputSubmitted = onSubmit
            showInputDialog = true
        }
    }

    fun loadSpotifyLibrary() {
        reportPreparationStartFailure(
            AndroidPlaylistImportTransfer.prepareForeground(
                context = context,
                playlistTitle = spotifySource,
                source = spotifySource,
                type = PlaylistImportPreparationType.SPOTIFY_PLAYLISTS,
            ) { spotifyImportManager.loadPlaylists() },
        )
    }

    fun loadAppleMusicLibrary(token: String) {
        reportPreparationStartFailure(
            AndroidPlaylistImportTransfer.prepareForeground(
                context = context,
                playlistTitle = appleMusicSource,
                source = appleMusicSource,
                type = PlaylistImportPreparationType.APPLE_PLAYLISTS,
            ) {
                ApplePlaylistPreparation(token, AppleMusicPlaylistImporter.loadUserPlaylists(token).getOrThrow())
            },
        )
    }

    fun handleLinkOrTextSubmitted(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return

        if (trimmed.contains("collection/tracks")) {
            if (spotifyImportManager.isAuthenticated) {
                loadSpotifyLibrary()
            } else {
                showSpotifyLogin = true
            }
            return
        }

        val sourceType = UnifiedPlaylistImporter.detectSource(trimmed)
        val initialSource =
            when (sourceType) {
                ImportSourceType.SPOTIFY -> spotifySource
                ImportSourceType.APPLE_MUSIC -> appleMusicSource
                ImportSourceType.YOUTUBE -> youtubeSource
                ImportSourceType.DEEZER -> deezerSource
                ImportSourceType.TIDAL -> tidalSource
                ImportSourceType.AMAZON -> amazonSource
                else -> fileSource
            }
        val guessedTitle =
            trimmed
                .substringAfterLast('/')
                .substringBefore('?')
                .take(30)
                .ifBlank { playlistText }
        reportPreparationStartFailure(
            AndroidPlaylistImportTransfer.prepareForeground(
                context = context,
                playlistTitle = guessedTitle,
                source = initialSource,
                type = PlaylistImportPreparationType.IMPORT_DATA,
            ) { update ->
                playlistImportManager
                    .prepareFromInput(trimmed) { loaded, total ->
                        update(ImportProgressState.LoadingTracks(initialSource, loaded, total))
                    }.getOrThrow()
            },
        )
    }

    LaunchedEffect(Unit) {
        AndroidPlaylistImportTransfer.preparationResult.collect { available ->
            if (available == null) {
                retainedPreparationRequestId = null
                return@collect
            }
            val outcome =
                AndroidPlaylistImportTransfer.currentPreparationResult(available.requestId)
                    ?: return@collect
            retainedPreparationRequestId = outcome.requestId
            isSpotifyAuthenticating = false
            isAppleMusicAuthenticating = false
            isDeezerAuthenticating = false
            isTidalAuthenticating = false
            isAmazonAuthenticating = false
            showSpotifyLogin = false
            showAppleMusicLogin = false
            showDeezerLogin = false
            showTidalLogin = false
            showAmazonLogin = false
            outcome.result.exceptionOrNull()?.let { error ->
                Timber.e(error, "Playlist import preparation failed")
                errorDetails = importErrorMessage(error) to emptyList()
                return@collect
            }
            pendingImportData = null
            showDestinationPicker = false
            csvMapping = outcome.csvMapping
            when (outcome.type) {
                PlaylistImportPreparationType.IMPORT_DATA -> {
                    val data = outcome.result.getOrThrow() as ImportedPlaylistData
                    if (data.tracks.size > PlaylistImportManager.MAX_PLAYLIST_TRACKS) {
                        errorDetails = importErrorMessage(ImportException(ImportErrorKey.TooManyTracks)) to emptyList()
                    } else if (data.csv == null && data.tracks.isEmpty()) {
                        errorDetails = getString(Res.string.import_error_empty_playlist) to emptyList()
                    } else {
                        customPlaylistTitle.setTextAndPlaceCursorAtEnd(data.title)
                        pendingImportData = data
                        showDestinationPicker = true
                    }
                }

                PlaylistImportPreparationType.ACCOUNT_PLAYLISTS -> {
                    accountPlaylists = outcome.result.getOrThrow() as AccountPlaylistPreparation
                }

                PlaylistImportPreparationType.SPOTIFY_PLAYLISTS -> {
                    @Suppress("UNCHECKED_CAST")
                    val playlists = outcome.result.getOrThrow() as List<PlaylistMeta>
                    if (spotifyPlaylistMetas !== playlists) selectedSpotifyPlaylistUris = emptySet()
                    spotifyPlaylistMetas = playlists
                    showSpotifyLogin = false
                    showSpotifyPlaylistPicker = true
                }

                PlaylistImportPreparationType.SPOTIFY_TRACKS -> {
                    val result = outcome.result.getOrThrow() as SpotifyImportManager.LoadedPlaylists
                    val loaded = result.playlists
                    if (loadedSpotifyPlaylists !== loaded) {
                        spotifyLoadWarning =
                            if (result.failedCount > 0) {
                                getPluralString(Res.plurals.spotify_import_skipped_playlists, result.failedCount, result.failedCount) +
                                    "\n\n" + result.failures.joinToString("\n") { it.playlistName }
                            } else {
                                null
                            }
                        previewSelectedUri = loaded.firstOrNull()?.uri
                    }
                    loadedSpotifyPlaylists = loaded
                    showSpotifyPreviewSheet = true
                }

                PlaylistImportPreparationType.APPLE_PLAYLISTS -> {
                    val preparation = outcome.result.getOrThrow() as ApplePlaylistPreparation
                    appleMusicUserToken = preparation.token
                    if (appleMusicPlaylistMetas !== preparation.playlists) selectedAppleMusicPlaylistUris = emptySet()
                    appleMusicPlaylistMetas = preparation.playlists
                    showAppleMusicLogin = false
                    showAppleMusicPlaylistPicker = true
                }

                PlaylistImportPreparationType.APPLE_TRACKS -> {
                    @Suppress("UNCHECKED_CAST")
                    val loaded = outcome.result.getOrThrow() as List<SpotifyImportManager.LoadedPlaylist>
                    if (loaded.sumOf { it.tracks.size } > PlaylistImportManager.MAX_PLAYLIST_TRACKS) {
                        errorDetails = importErrorMessage(ImportException(ImportErrorKey.TooManyTracks)) to emptyList()
                        return@collect
                    }
                    if (loadedAppleMusicPlaylists !== loaded) appleMusicPreviewSelectedUri = loaded.firstOrNull()?.uri
                    loadedAppleMusicPlaylists = loaded
                    showAppleMusicPreviewSheet = true
                }
            }
        }
    }

    if (showInputDialog && inputDialogTitle != null && onInputSubmitted != null) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        AlertDialog(
            onDismissRequest = {
                showInputDialog = false
            },
            title = { Text(inputDialogTitle.orEmpty()) },
            text = {
                Column {
                    inputDialogPrompt?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    OutlinedTextField(
                        state = inputDialogValue,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .then(if (inputDialogIsMultiline) Modifier.heightIn(min = 120.dp, max = 240.dp) else Modifier),
                        placeholder = { Text(inputDialogHint.orEmpty()) },
                        lineLimits =
                            if (inputDialogIsMultiline) {
                                TextFieldLineLimits.MultiLine(maxHeightInLines = 12)
                            } else {
                                TextFieldLineLimits.SingleLine
                            },
                    )
                    if (clipboard?.hasPrimaryClip() == true) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                val item = clipboard.primaryClip?.getItemAt(0)
                                val text = item?.text?.toString()
                                if (!text.isNullOrBlank()) {
                                    inputDialogValue.setTextAndPlaceCursorAtEnd(text)
                                }
                            },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(androidStringResource(android.R.string.paste))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    modifier = Modifier.navigationPopupSource(),
                    enabled = inputDialogValue.text.isNotBlank(),
                    onClick = {
                        val callback = onInputSubmitted
                        val value = inputDialogValue.text.toString()
                        showInputDialog = false
                        returnToImportInput = { showInputDialog = true }
                        callback?.invoke(value)
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.import_action_start))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showInputDialog = false
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(androidStringResource(android.R.string.cancel))
                }
            },
        )
    }

    PopupVisibility(visible = showSpotifyProviderDialog) {
        ProviderChoiceDialog(
            titleRes = Res.string.import_provider_spotify,
            accountActionRes =
                if (spotifyImportManager.isAuthenticated) {
                    Res.string.import_spotify_account_playlists
                } else {
                    Res.string.import_connect_spotify_account
                },
            descriptionRes =
                if (spotifyImportManager.isAuthenticated) {
                    Res.string.import_spotify_account_playlists
                } else {
                    Res.string.import_provider_spotify_desc
                },
            linkPromptRes = Res.string.import_paste_spotify_link,
            linkHintRes = Res.string.import_paste_spotify_hint,
            input = spotifyInputUrl,
            onConnect = {
                if (spotifyImportManager.isAuthenticated) loadSpotifyLibrary() else showSpotifyLogin = true
            },
            onImportLink = { input ->
                returnToImportInput = { showSpotifyProviderDialog = true }
                handleLinkOrTextSubmitted(input)
            },
            onDismiss = { showSpotifyProviderDialog = false },
        )
    }

    PopupVisibility(visible = showAppleMusicProviderDialog) {
        ProviderChoiceDialog(
            titleRes = Res.string.import_provider_apple_music,
            accountActionRes =
                if (appleMusicUserToken != null) {
                    Res.string.import_apple_music_account_playlists
                } else {
                    Res.string.import_connect_apple_music_account
                },
            descriptionRes = Res.string.import_provider_apple_music_desc,
            linkPromptRes = Res.string.import_paste_apple_music_link,
            linkHintRes = Res.string.import_paste_apple_music_hint,
            input = appleMusicInputUrl,
            onConnect = {
                val token = appleMusicUserToken
                if (token != null) loadAppleMusicLibrary(token) else showAppleMusicLogin = true
            },
            onImportLink = { input ->
                returnToImportInput = { showAppleMusicProviderDialog = true }
                handleLinkOrTextSubmitted(input)
            },
            onDismiss = { showAppleMusicProviderDialog = false },
        )
    }

    pendingImportData?.let { data ->
        val csv = data.csv
        if (csv != null) {
            CsvColumnMappingDialog(
                csv = csv,
                initialMapping = csvMapping ?: csv.guessMapping(),
                onDismiss = {
                    pendingImportData = null
                    showDestinationPicker = false
                    clearRetainedPreparationResult()
                },
                onConfirm = { mapping ->
                    scope.launch {
                        val result =
                            withContext(Dispatchers.Default) {
                                runCatching {
                                    val tracks = csv.tracks(mapping)
                                    if (containsAndroidInaccessibleReference(tracks)) {
                                        throw ImportException(ImportErrorKey.UnsupportedPlaylistEntries)
                                    }
                                    if (tracks.isEmpty()) throw ImportException(ImportErrorKey.NoTracksRecognized)
                                    data.copy(tracks = tracks, csv = null)
                                }
                            }
                        result
                            .onSuccess { mapped ->
                                pendingImportData = mapped
                                AndroidPlaylistImportTransfer.replacePreparationResult(mapped, mapping)
                            }.onFailure { error ->
                                pendingImportData = null
                                showDestinationPicker = false
                                clearRetainedPreparationResult()
                                errorDetails = importErrorMessage(error) to emptyList()
                            }
                    }
                },
            )
        } else if (showDestinationPicker) {
            val canManagePlaylists = GlobalYouTubeRepository.instance.canManagePlaylists()
            val onBack = {
                showDestinationPicker = false
                if (!AndroidPlaylistImportTransfer.restorePreviousPreparation()) {
                    val returnToInput = returnToImportInput
                    pendingImportData = null
                    PlaylistImportStatusManager.activeImport.value
                        ?.id
                        ?.let(PlaylistImportStatusManager::dismiss)
                    clearRetainedPreparationResult()
                    returnToInput?.invoke()
                }
            }
            TaskBottomSheet(
                title = pluralStringResource(Res.plurals.import_playlists, data.sourcePlaylistCount),
                onDismissRequest = onBack,
                modifier = Modifier.imePadding(),
            ) {
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            pluralStringResource(
                                Res.plurals.import_playlists_notice,
                                data.sourcePlaylistCount,
                                pluralStringResource(Res.plurals.n_song, data.tracks.size, data.tracks.size),
                                data.sourcePlaylistCount,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    item {
                        OutlinedTextField(
                            state =
                                if (destinationType == DestinationType.FAVORITES) {
                                    val title = stringResource(Res.string.import_destination_favorites)
                                    remember(title) { TextFieldState(title) }
                                } else {
                                    customPlaylistTitle
                                },
                            label = { Text(stringResource(Res.string.playlist_name)) },
                            enabled = selectedDestinationPlaylist == null && destinationType != DestinationType.FAVORITES,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExpressiveFilterChip(
                                selected = selectedDestinationPlaylist == null && destinationType == DestinationType.LOCAL,
                                onClick = {
                                    selectedDestinationPlaylist = null
                                    destinationType = DestinationType.LOCAL
                                },
                                label = { Text(stringResource(Res.string.local_playlist)) },
                            )
                            ExpressiveFilterChip(
                                selected = selectedDestinationPlaylist == null && destinationType == DestinationType.FAVORITES,
                                onClick = {
                                    selectedDestinationPlaylist = null
                                    destinationType = DestinationType.FAVORITES
                                },
                                label = { Text(stringResource(Res.string.import_destination_favorites)) },
                            )
                            if (canManagePlaylists) {
                                ExpressiveFilterChip(
                                    selected = selectedDestinationPlaylist == null && destinationType == DestinationType.SYNCED,
                                    onClick = {
                                        selectedDestinationPlaylist = null
                                        destinationType = DestinationType.SYNCED
                                    },
                                    label = { Text(stringResource(Res.string.youtube_music)) },
                                )
                            }
                        }
                    }
                    if (editablePlaylists.isNotEmpty()) {
                        item {
                            Text(
                                stringResource(Res.string.or_choose_existing_playlist),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(editablePlaylists) { playlist ->
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = selectedDestinationPlaylist?.id == playlist.id,
                                            onClick = { selectedDestinationPlaylist = playlist },
                                            role = Role.RadioButton,
                                        ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = selectedDestinationPlaylist?.id == playlist.id,
                                    onClick = null,
                                )
                                Text(playlist.name, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(onClick = onBack, modifier = Modifier.tvFocusHighlight(CircleShape), shapes = ButtonDefaults.shapes()) {
                        Text(stringResource(Res.string.back))
                    }
                    Spacer(Modifier.weight(1f))
                    Button(
                        modifier = Modifier.tvFocusHighlight(CircleShape),
                        enabled =

                            selectedDestinationPlaylist != null ||
                                destinationType == DestinationType.FAVORITES ||
                                customPlaylistTitle.text.isNotBlank(),
                        onClick = {
                            val destination =
                                when {
                                    selectedDestinationPlaylist != null -> {
                                        PlaylistImportManager.Destination.EXISTING(selectedDestinationPlaylist!!)
                                    }

                                    destinationType == DestinationType.FAVORITES -> {
                                        PlaylistImportManager.Destination.Favorites
                                    }

                                    destinationType == DestinationType.SYNCED -> {
                                        PlaylistImportManager.Destination.NewSynced
                                    }

                                    else -> {
                                        PlaylistImportManager.Destination.NewLocal
                                    }
                                }
                            showDestinationPicker = false
                            startUnifiedImport(data, destination)
                        },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(stringResource(Res.string.import_action_start))
                    }
                }
            }
        }
    }

    errorDetails?.let { (message, unimported) ->
        AlertDialog(
            onDismissRequest = {
                errorDetails = null
                clearRetainedPreparationResult()
            },
            title = { Text(stringResource(Res.string.import_error_details_title)) },
            text = {
                Column {
                    Text(message, style = MaterialTheme.typography.bodyMedium)
                    if (unimported.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 260.dp),
                        ) {
                            items(unimported) { track ->
                                Text(
                                    text = "• ${track.artist.ifBlank { unknownText }} -\u00a0${track.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        errorDetails = null
                        clearRetainedPreparationResult()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.close))
                }
            },
        )
    }

    PopupContent(duplicateWarning) { dup ->
        AlertDialog(
            onDismissRequest = {
                duplicateWarning = null
                pendingDuplicateDestination = null
                pendingImportData = null
                clearRetainedPreparationResult()
            },
            title = { Text(stringResource(Res.string.import_duplicate_playlist_title)) },
            text = {
                Text(
                    stringResource(Res.string.import_duplicate_playlist_message, dup.existingPlaylistName, dup.trackCount),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val dest = pendingDuplicateDestination ?: return@TextButton
                        val data = pendingImportData ?: return@TextButton
                        duplicateWarning = null
                        pendingDuplicateDestination = null
                        startUnifiedImport(data, dest, ignoreDuplicate = true)
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.import_duplicate_playlist_import_anyway))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        duplicateWarning = null
                        pendingDuplicateDestination = null
                        pendingImportData = null
                        clearRetainedPreparationResult()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.import_duplicate_playlist_skip))
                }
            },
        )
    }

    if (showSpotifyLogin) {
        SpotifyLoginScreen(
            isAuthenticating = isSpotifyAuthenticating,
            authenticationError = spotifyAuthenticationError,
            onClearAuthenticationError = { spotifyAuthenticationError = null },
            onSessionCookie = { cookie ->
                if (!isSpotifyAuthenticating) {
                    isSpotifyAuthenticating = true
                    spotifyAuthenticationError = null
                    reportPreparationStartFailure(
                        AndroidPlaylistImportTransfer.prepareForeground(
                            context = context,
                            playlistTitle = spotifySource,
                            source = spotifySource,
                            type = PlaylistImportPreparationType.SPOTIFY_PLAYLISTS,
                        ) {
                            spotifyImportManager.authenticate(cookie)
                            spotifyImportManager.loadPlaylists()
                        },
                        showError = false,
                    ) { error ->
                        isSpotifyAuthenticating = false
                        spotifyAuthenticationError = importErrorMessage(error)
                    }
                }
            },
            onNavigateBack = {
                showSpotifyLogin = false
                isSpotifyAuthenticating = false
                spotifyAuthenticationError = null
            },
        )
    }

    spotifyPlaylistMetas?.let { metas ->
        if (showSpotifyPlaylistPicker) {
            SpotifyPlaylistPickerSheet(
                playlists = metas,
                selectedUris = selectedSpotifyPlaylistUris,
                onSelectionChange = { selectedSpotifyPlaylistUris = it },
                onReview = {
                    showSpotifyPlaylistPicker = false
                    val selectedMetas = metas.filter { it.uri in selectedSpotifyPlaylistUris }
                    reportPreparationStartFailure(
                        AndroidPlaylistImportTransfer.prepareForeground(
                            context = context,
                            playlistTitle = spotifySource,
                            source = spotifySource,
                            type = PlaylistImportPreparationType.SPOTIFY_TRACKS,
                            replaceRetainedResult = true,
                        ) { update ->
                            spotifyImportManager.loadPlaylistsForImport(
                                playlists = selectedMetas,
                                onTrackProgress = { _, _, loaded, total ->
                                    update(ImportProgressState.LoadingTracks(spotifySource, loaded, total))
                                },
                            )
                        },
                    )
                },
                onDismiss = {
                    showSpotifyPlaylistPicker = false
                    clearRetainedPreparationResult()
                },
            )
        }
    }

    PopupContent(spotifyLoadWarning) { warning ->
        AlertDialog(
            onDismissRequest = { spotifyLoadWarning = null },
            title = { Text(stringResource(Res.string.import_error_details_title)) },
            text = { Text(warning) },
            confirmButton = {
                TextButton(
                    onClick = { spotifyLoadWarning = null },
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(Res.string.close)) }
            },
        )
    }

    loadedSpotifyPlaylists?.let { loaded ->
        if (showSpotifyPreviewSheet && spotifyLoadWarning == null) {
            SpotifyPlaylistPreviewSheet(
                playlists = loaded,
                selectedPlaylistUri = previewSelectedUri,
                onPlaylistSelected = { previewSelectedUri = it },
                onBack = {
                    showSpotifyPreviewSheet = false
                    AndroidPlaylistImportTransfer.restorePreviousPreparation()
                },
                onContinue = continueImport@{
                    showSpotifyPreviewSheet = false
                    if (loaded.size > 1) {
                        startBatchImport(loaded, spotifySource, ImportSourceType.SPOTIFY)
                        return@continueImport
                    }
                    val data =
                        preparePlaylistPreview(loaded.singleOrNull(), importProviderSpotifyText, spotifySource, ImportSourceType.SPOTIFY)
                    customPlaylistTitle.setTextAndPlaceCursorAtEnd(data.title)
                    pendingImportData = data
                    AndroidPlaylistImportTransfer.replacePreparationResult(data)
                    showDestinationPicker = true
                },
            )
        }
    }

    if (showAppleMusicLogin) {
        AppleMusicLoginScreen(
            isAuthenticating = isAppleMusicAuthenticating,
            authenticationError = appleMusicAuthenticationError,
            onClearAuthenticationError = { appleMusicAuthenticationError = null },
            onSessionToken = { token ->
                showAppleMusicLogin = false
                loadAppleMusicLibrary(token)
            },
            onNavigateBack = {
                showAppleMusicLogin = false
                isAppleMusicAuthenticating = false
                appleMusicAuthenticationError = null
            },
        )
    }

    appleMusicPlaylistMetas?.let { metas ->
        if (showAppleMusicPlaylistPicker) {
            SpotifyPlaylistPickerSheet(
                title = stringResource(Res.string.import_provider_apple_music),
                playlists = metas,
                selectedUris = selectedAppleMusicPlaylistUris,
                onSelectionChange = { selectedAppleMusicPlaylistUris = it },
                onReview = {
                    showAppleMusicPlaylistPicker = false
                    val token = appleMusicUserToken ?: return@SpotifyPlaylistPickerSheet
                    val selectedMetas = metas.filter { it.uri in selectedAppleMusicPlaylistUris }
                    reportPreparationStartFailure(
                        AndroidPlaylistImportTransfer.prepareForeground(
                            context = context,
                            playlistTitle = appleMusicSource,
                            source = appleMusicSource,
                            type = PlaylistImportPreparationType.APPLE_TRACKS,
                            replaceRetainedResult = true,
                        ) { update ->
                            selectedMetas.mapIndexed { index, meta ->
                                update(ImportProgressState.LoadingTracks(appleMusicSource, index + 1, selectedMetas.size))
                                val importedData =
                                    AppleMusicPlaylistImporter
                                        .loadUserPlaylistTracks(
                                            userToken = token,
                                            playlistUriOrId = meta.uri,
                                            playlistName = meta.name,
                                            onProgress = { current, total ->
                                                update(
                                                    ImportProgressState.LoadingTracks(
                                                        appleMusicSource,
                                                        current,
                                                        total,
                                                    ),
                                                )
                                            },
                                        ).getOrThrow()
                                importedData.toLoadedPlaylist(meta.uri, meta.name, meta.image)
                            }
                        },
                    )
                },
                onDismiss = {
                    showAppleMusicPlaylistPicker = false
                    clearRetainedPreparationResult()
                },
            )
        }
    }

    loadedAppleMusicPlaylists?.let { loaded ->
        if (showAppleMusicPreviewSheet) {
            val appleMusicDefaultName = importProviderAppleMusicText
            SpotifyPlaylistPreviewSheet(
                title = pluralStringResource(Res.plurals.import_review_playlists, loaded.size, appleMusicDefaultName),
                playlists = loaded,
                selectedPlaylistUri = appleMusicPreviewSelectedUri,
                onPlaylistSelected = { appleMusicPreviewSelectedUri = it },
                onBack = {
                    showAppleMusicPreviewSheet = false
                    AndroidPlaylistImportTransfer.restorePreviousPreparation()
                },
                onContinue = continueImport@{
                    showAppleMusicPreviewSheet = false
                    if (loaded.size > 1) {
                        startBatchImport(loaded, appleMusicSource, ImportSourceType.APPLE_MUSIC)
                        return@continueImport
                    }
                    val data =
                        preparePlaylistPreview(loaded.singleOrNull(), appleMusicDefaultName, appleMusicSource, ImportSourceType.APPLE_MUSIC)
                    customPlaylistTitle.setTextAndPlaceCursorAtEnd(data.title)
                    pendingImportData = data
                    AndroidPlaylistImportTransfer.replacePreparationResult(data)
                    showDestinationPicker = true
                },
            )
        }
    }

    PopupContent(accountPlaylists) { preparation ->
        AlertDialog(
            onDismissRequest = {
                accountPlaylists = null
                clearRetainedPreparationResult()
            },
            title = { Text(preparation.source) },
            text = {
                LazyColumn {
                    item { Text(stringResource(Res.string.import_choose_single_playlist)) }
                    items(preparation.playlists, key = { it.id }) { playlist ->
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                reportPreparationStartFailure(
                                    AndroidPlaylistImportTransfer
                                        .prepareForeground(
                                            context = context,
                                            playlistTitle = playlist.title,
                                            source = preparation.source,
                                            type = PlaylistImportPreparationType.IMPORT_DATA,
                                            replaceRetainedResult = true,
                                        ) { update ->
                                            playlist
                                                .load { loaded, total ->
                                                    update(ImportProgressState.LoadingTracks(preparation.source, loaded, total))
                                                }.copy(provider = preparation.provider)
                                        },
                                )
                                accountPlaylists = null
                            },
                            shapes = ButtonDefaults.shapes(),
                        ) { Text(playlist.title) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    accountPlaylists = null
                    clearRetainedPreparationResult()
                }, shapes = ButtonDefaults.shapes()) { Text(stringResource(Res.string.close)) }
            },
        )
    }

    PopupVisibility(visible = showDeezerProviderDialog) {
        ProviderChoiceDialog(
            titleRes = Res.string.import_provider_deezer,
            accountActionRes = Res.string.import_connect_deezer_account,
            descriptionRes = Res.string.import_provider_deezer_desc,
            linkPromptRes = Res.string.import_paste_deezer_link,
            linkHintRes = Res.string.import_paste_deezer_hint,
            input = deezerInputUrl,
            onConnect = { showDeezerLogin = true },
            onImportLink = { input ->
                returnToImportInput = { showDeezerProviderDialog = true }
                handleLinkOrTextSubmitted(input)
            },
            onDismiss = { showDeezerProviderDialog = false },
        )
    }

    if (showDeezerLogin) {
        DeezerLoginScreen(
            isAuthenticating = isDeezerAuthenticating,
            authenticationError = deezerAuthenticationError,
            onClearAuthenticationError = { deezerAuthenticationError = null },
            onSessionToken = { arl ->
                if (!isDeezerAuthenticating) {
                    isDeezerAuthenticating = true
                    deezerAuthenticationError = null
                    reportPreparationStartFailure(
                        AndroidPlaylistImportTransfer.prepareForeground(
                            context = context,
                            playlistTitle = deezerSource,
                            source = deezerSource,
                            type = PlaylistImportPreparationType.ACCOUNT_PLAYLISTS,
                        ) { _ ->
                            val manager = DeezerImportManager()
                            try {
                                manager.authenticate(arl)
                                val likedSongsName = getString(Res.string.liked_songs)
                                val playlists = manager.loadPlaylists(likedSongsName = likedSongsName)
                                AccountPlaylistPreparation(
                                    source = deezerSource,
                                    provider = ImportSourceType.DEEZER,
                                    playlists =
                                        playlists.map { playlist ->
                                            AccountPlaylistChoice(playlist.id, playlist.name) { progress ->
                                                manager.loadPlaylist(playlist, likedSongsName, progress)
                                            }
                                        },
                                    onClose = manager::close,
                                )
                            } catch (error: Throwable) {
                                manager.close()
                                throw error
                            }
                        },
                        showError = false,
                    ) { error ->
                        isDeezerAuthenticating = false
                        deezerAuthenticationError = importErrorMessage(error)
                    }
                }
            },
            onNavigateBack = {
                showDeezerLogin = false
                isDeezerAuthenticating = false
                deezerAuthenticationError = null
            },
        )
    }

    PopupVisibility(visible = showTidalProviderDialog) {
        ProviderChoiceDialog(
            titleRes = Res.string.import_provider_tidal,
            accountActionRes = Res.string.import_connect_tidal_account,
            descriptionRes = Res.string.import_provider_tidal_desc,
            linkPromptRes = Res.string.import_paste_tidal_prompt,
            linkHintRes = Res.string.import_paste_tidal_hint,
            input = tidalInputUrl,
            onConnect = { showTidalLogin = true },
            onImportLink = { input ->
                returnToImportInput = { showTidalProviderDialog = true }
                handleLinkOrTextSubmitted(input)
            },
            onDismiss = { showTidalProviderDialog = false },
        )
    }

    if (showTidalLogin) {
        TidalLoginScreen(
            isAuthenticating = isTidalAuthenticating,
            authenticationError = tidalAuthenticationError,
            onClearAuthenticationError = { tidalAuthenticationError = null },
            onSessionAuthenticated = { sid, uid ->
                if (!isTidalAuthenticating) {
                    isTidalAuthenticating = true
                    tidalAuthenticationError = null
                    reportPreparationStartFailure(
                        AndroidPlaylistImportTransfer.prepareForeground(
                            context = context,
                            playlistTitle = tidalSource,
                            source = tidalSource,
                            type = PlaylistImportPreparationType.ACCOUNT_PLAYLISTS,
                        ) { _ ->
                            val manager = TidalImportManager()
                            try {
                                manager.authenticate(sid, uid)
                                val likedSongsName = getString(Res.string.liked_songs)
                                val playlists = manager.loadPlaylists(likedSongsName = likedSongsName)
                                AccountPlaylistPreparation(
                                    source = tidalSource,
                                    provider = ImportSourceType.TIDAL,
                                    playlists =
                                        playlists.map { playlist ->
                                            AccountPlaylistChoice(playlist.id, playlist.name) { progress ->
                                                manager.loadPlaylist(playlist, likedSongsName, progress)
                                            }
                                        },
                                    onClose = manager::close,
                                )
                            } catch (error: Throwable) {
                                manager.close()
                                throw error
                            }
                        },
                        showError = false,
                    ) { error ->
                        isTidalAuthenticating = false
                        tidalAuthenticationError = importErrorMessage(error)
                    }
                }
            },
            onNavigateBack = {
                showTidalLogin = false
                isTidalAuthenticating = false
                tidalAuthenticationError = null
            },
        )
    }

    PopupVisibility(visible = showAmazonProviderDialog) {
        ProviderChoiceDialog(
            titleRes = Res.string.import_provider_amazon,
            accountActionRes = Res.string.import_connect_amazon_music_account,
            descriptionRes = Res.string.import_provider_amazon_desc,
            linkPromptRes = Res.string.import_paste_amazon_prompt,
            linkHintRes = Res.string.import_paste_amazon_hint,
            input = amazonInputUrl,
            onConnect = { showAmazonLogin = true },
            onImportLink = { input ->
                returnToImportInput = { showAmazonProviderDialog = true }
                handleLinkOrTextSubmitted(input)
            },
            onDismiss = { showAmazonProviderDialog = false },
        )
    }

    if (showAmazonLogin) {
        AmazonMusicLoginScreen(
            isAuthenticating = isAmazonAuthenticating,
            authenticationError = amazonAuthenticationError,
            onClearAuthenticationError = { amazonAuthenticationError = null },
            onSessionToken = { cookies, host ->
                if (!isAmazonAuthenticating) {
                    isAmazonAuthenticating = true
                    amazonAuthenticationError = null
                    reportPreparationStartFailure(
                        AndroidPlaylistImportTransfer.prepareForeground(
                            context = context,
                            playlistTitle = amazonSource,
                            source = amazonSource,
                            type = PlaylistImportPreparationType.ACCOUNT_PLAYLISTS,
                        ) { _ ->
                            val manager = AmazonMusicImportManager()
                            try {
                                manager.authenticate(cookies, host)
                                val likedSongsName = getString(Res.string.liked_songs)
                                val playlists = manager.loadPlaylists(likedSongsName = likedSongsName)
                                AccountPlaylistPreparation(
                                    source = amazonSource,
                                    provider = ImportSourceType.AMAZON,
                                    playlists =
                                        playlists.map { playlist ->
                                            AccountPlaylistChoice(playlist.id, playlist.name) { progress ->
                                                manager.loadPlaylist(playlist, likedSongsName, progress)
                                            }
                                        },
                                    onClose = manager::close,
                                )
                            } catch (error: Throwable) {
                                manager.close()
                                throw error
                            }
                        },
                        showError = false,
                    ) { error ->
                        isAmazonAuthenticating = false
                        amazonAuthenticationError = importErrorMessage(error)
                    }
                }
            },
            onNavigateBack = {
                showAmazonLogin = false
                isAmazonAuthenticating = false
                amazonAuthenticationError = null
            },
        )
    }

    SettingsSubScreen(
        title = stringResource(Res.string.backup_restore_title),
        onNavigateBack = onNavigateBack,
    ) {
        SonoraSyncGroup(database, controlsEnabled)
        SettingsSubScreenGroup(
            title = stringResource(Res.string.playlist_imports_title),
            description =
                playlistReport?.let {
                    stringResource(
                        Res.string.sonora_playlist_report,
                        it.requested,
                        it.matched,
                        it.added,
                        it.requested - it.matched,
                        it.matched - it.added,
                    )
                },
            items =
                listOf(
                    SettingsSubScreenItem(
                        title = stringResource(Res.string.import_provider_spotify),
                        description = stringResource(Res.string.import_provider_spotify_desc),
                        enabled = controlsEnabled,
                        onClick = {
                            spotifyInputUrl.clearText()
                            showSpotifyProviderDialog = true
                        },
                    ),
                    SettingsSubScreenItem(
                        title = stringResource(Res.string.import_provider_apple_music),
                        description = stringResource(Res.string.import_provider_apple_music_desc),
                        enabled = controlsEnabled,
                        onClick = {
                            appleMusicInputUrl.clearText()
                            showAppleMusicProviderDialog = true
                        },
                    ),
                    SettingsSubScreenItem(
                        title = stringResource(Res.string.import_provider_youtube),
                        description = stringResource(Res.string.import_provider_youtube_desc),
                        enabled = controlsEnabled,
                        onClick = {
                            openLinkOrTextInput(
                                titleRes = Res.string.import_provider_youtube,
                                promptRes = Res.string.import_paste_youtube_link,
                                hintRes = Res.string.import_paste_youtube_hint,
                                isMultiline = false,
                                onSubmit = ::handleLinkOrTextSubmitted,
                            )
                        },
                    ),
                    SettingsSubScreenItem(
                        title = stringResource(Res.string.import_provider_deezer),
                        description = stringResource(Res.string.import_provider_deezer_desc),
                        enabled = controlsEnabled,
                        onClick = {
                            deezerInputUrl.clearText()
                            showDeezerProviderDialog = true
                        },
                    ),
                    SettingsSubScreenItem(
                        title = stringResource(Res.string.import_provider_tidal),
                        description = stringResource(Res.string.import_provider_tidal_desc),
                        enabled = controlsEnabled,
                        onClick = {
                            tidalInputUrl.clearText()
                            showTidalProviderDialog = true
                        },
                    ),
                    SettingsSubScreenItem(
                        title = stringResource(Res.string.import_provider_amazon),
                        description = stringResource(Res.string.import_provider_amazon_desc),
                        enabled = controlsEnabled,
                        onClick = {
                            amazonInputUrl.clearText()
                            showAmazonProviderDialog = true
                        },
                    ),
                    SettingsSubScreenItem(
                        title = stringResource(Res.string.import_provider_file),
                        description = stringResource(Res.string.import_provider_file_desc),
                        enabled = controlsEnabled,
                        onClick = {
                            openPlaylistFile()
                        },
                    ),
                ),
        )
    }
}

private suspend fun Context.displayNameOf(uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching { displayName(uri) }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
    }
