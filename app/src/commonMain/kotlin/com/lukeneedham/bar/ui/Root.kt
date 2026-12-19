package com.lukeneedham.bar.ui

import androidx.compose.runtime.Composable
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.ui.theme.toDebugTheme
import com.lukeneedham.common.ui.ProvideDebugSettings

/**
 * The one composable `MainActivity` calls: everything the UI sits in, then the navigation. [nicknamesRequest] is the package of an app
 * whose nicknames page is to be opened, with its field in focus.
 */
@Composable
fun Root(nicknamesRequest: String? = null, onNicknamesRequestHandled: () -> Unit = {}) {
    AppTheme {
        ProvideDebugSettings(theme = AppTheme.current.toDebugTheme()) {
            AppNavigation(nicknamesRequest, onNicknamesRequestHandled)
        }
    }
}
