package com.lukeneedham.bar.ui

import androidx.compose.runtime.Composable
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.ui.theme.toDebugTheme
import com.lukeneedham.common.ui.DebugRoot

/**
 * The one composable `MainActivity` calls: everything the UI sits in, then the navigation. [appSettingsRequest] is the package of an app
 * whose settings page is to be opened.
 */
@Composable
fun Root(appSettingsRequest: String? = null, onAppSettingsRequestHandled: () -> Unit = {}) {
    AppTheme {
        DebugRoot(theme = AppTheme.current.toDebugTheme()) {
            AppNavigation(appSettingsRequest, onAppSettingsRequestHandled)
        }
    }
}
