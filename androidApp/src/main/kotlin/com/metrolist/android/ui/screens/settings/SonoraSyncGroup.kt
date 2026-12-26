package com.metrolist.android.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.metrolist.android.backup.SonoraImport
import com.metrolist.android.backup.SonoraLibrary
import com.metrolist.shared.backup.importForeignLibrary
import com.metrolist.shared.backup.previewForeignImport
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.sonora_sync_code
import com.metrolist.shared.generated.resources.sonora_sync_error
import com.metrolist.shared.generated.resources.sonora_sync_failed
import com.metrolist.shared.generated.resources.sonora_sync_info
import com.metrolist.shared.generated.resources.sonora_sync_link
import com.metrolist.shared.generated.resources.sonora_sync_merge
import com.metrolist.shared.generated.resources.sonora_sync_note
import com.metrolist.shared.generated.resources.sonora_sync_offline
import com.metrolist.shared.generated.resources.sonora_sync_preview
import com.metrolist.shared.generated.resources.sonora_sync_result
import com.metrolist.shared.generated.resources.sonora_sync_summary
import com.metrolist.shared.generated.resources.sonora_sync_title
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import java.io.IOException

@Composable
internal fun SonoraSyncGroup(
    database: MusicDatabase,
    enabled: Boolean,
) {
    var open by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var plan by remember { mutableStateOf<SonoraImport?>(null) }
    var existing by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val invalid = stringResource(Res.string.sonora_sync_failed)
    val offline = stringResource(Res.string.sonora_sync_offline)
    val failure = stringResource(Res.string.sonora_sync_error)
    val title = stringResource(Res.string.sonora_sync_title)
    SettingsSubScreenGroup(
        title = title,
        description = stringResource(Res.string.sonora_sync_info),
        items =
            listOf(
                SettingsSubScreenItem(
                    title = stringResource(Res.string.sonora_sync_link),
                    enabled = enabled && !busy,
                    onClick = {
                        message = null
                        plan = null
                        result = null
                        open = true
                    },
                ),
            ),
    )
    if (!open) return
    // Never put a linking key into saved state, preferences or diagnostics.
    var code by remember { mutableStateOf("") }
    val current = plan
    val done = result
    val close = {
        if (!busy) {
            code = ""
            plan = null
            open = false
        }
    }
    AlertDialog(
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        onDismissRequest = close,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    busy -> {
                        CircularProgressIndicator()
                    }

                    done != null -> {
                        Text(stringResource(Res.string.sonora_sync_result, done.first, done.second))
                    }

                    current != null -> {
                        Text(
                            stringResource(
                                Res.string.sonora_sync_summary,
                                current.library.songs.count {
                                    it.liked
                                },
                                current.library.playlists.size,
                                existing,
                                current.skipped,
                            ),
                        )
                        Text(stringResource(Res.string.sonora_sync_note))
                    }

                    else -> {
                        OutlinedTextField(
                            value = code,
                            onValueChange = { if (it.length <= 128) code = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(stringResource(Res.string.sonora_sync_code)) },
                            placeholder = { Text("SONORA1.…") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                    }
                }
                message?.let { Text(it) }
            }
        },
        confirmButton = {
            if (done != null) {
                TextButton(onClick = close) {
                    Text(
                        androidx.compose.ui.res
                            .stringResource(android.R.string.ok),
                    )
                }
            } else {
                TextButton(
                    enabled = enabled && !busy && (current?.library?.songs?.isNotEmpty() ?: code.isNotBlank()),
                    onClick = {
                        if (busy) return@TextButton
                        busy = true
                        message = null
                        val input = code
                        code = ""
                        scope.launch {
                            try {
                                if (current == null) {
                                    val (prepared, count) =
                                        withContext(Dispatchers.IO) {
                                            val data = SonoraLibrary.receive(input)
                                            data to database.previewForeignImport(data.library).existing
                                        }
                                    existing = count
                                    plan = prepared
                                } else {
                                    val summary = withContext(Dispatchers.IO) { database.importForeignLibrary(current.library) }
                                    result = summary.likes to summary.playlists
                                    plan = null
                                }
                            } catch (cancel: CancellationException) {
                                throw cancel
                            } catch (error: Exception) {
                                message =
                                    when {
                                        current != null -> failure
                                        error is IOException -> offline
                                        else -> invalid
                                    }
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Text(stringResource(if (current == null) Res.string.sonora_sync_preview else Res.string.sonora_sync_merge)) }
            }
        },
        dismissButton = {
            if (!busy && done == null) {
                TextButton(onClick = close) {
                    Text(
                        androidx.compose.ui.res
                            .stringResource(android.R.string.cancel),
                    )
                }
            }
        },
    )
}
