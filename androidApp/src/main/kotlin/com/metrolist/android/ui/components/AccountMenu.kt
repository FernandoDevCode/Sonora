package com.metrolist.android.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.metrolist.shared.auth.AuthManager
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.backup_restore_title
import com.metrolist.shared.ui.components.AccountPopupDialog
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.tv.RequestTvFocus
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountMenu(
    onClose: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToTokenLogin: () -> Unit,
    onNavigateToSwitchChannel: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToIntegrations: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val authManager = remember(context) { AuthManager() }
    val initialFocusRequester = remember { FocusRequester() }
    var logoutAfterClose by remember { mutableStateOf(false) }
    RequestTvFocus(initialFocusRequester)

    AccountPopupDialog(
        isSignedIn = authManager.isLoggedIn,
        accountName = authManager.accountName.takeIf { it.isNotBlank() },
        accountSubtitle =
            authManager.accountChannelHandle
                .ifBlank { authManager.accountEmail }
                .takeIf { it.isNotBlank() },
        accountImageUrl = authManager.accountThumbnail.takeIf { it.isNotBlank() },
        onDismiss = {
            onClose()
            if (logoutAfterClose) onLogout()
        },
        onSignIn = onNavigateToLogin,
        onTokenLogin = onNavigateToTokenLogin,
        onSwitchChannel = onNavigateToSwitchChannel,
        onNavigateToStatistics = onNavigateToStatistics,
        onNavigateToIntegrations = onNavigateToIntegrations,
        onNavigateToSettings = onNavigateToSettings,
        onLogout = { onSuccess ->
            logoutAfterClose = true
            onSuccess()
        },
        afterMenuContent = { dismiss ->
            TextButton(
                modifier = Modifier.fillMaxWidth().tvFocusHighlight(CircleShape),
                onClick = { dismiss(onNavigateToBackup) },
            ) {
                Icon(MetrolistIcons.Outlined.SettingsBackupRestore, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.backup_restore_title))
            }
        },
        initialFocusRequester = initialFocusRequester,
        focusModifier = { shape -> Modifier.tvFocusHighlight(shape) },
    )
}
