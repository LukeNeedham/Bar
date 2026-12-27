package com.lukeneedham.bar.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The menu of the long press on an app icon: the app's name above Open, App info, App settings, Force stop and Uninstall, on a [MenuCard]. Stateless,
 * and it does not know where it is: the host lines it up with the icon and closes it on a tap outside.
 */
@Composable
internal fun AppMenuContent(state: AppMenuState, callbacks: AppMenuCallbacks, modifier: Modifier = Modifier) {
    MenuCard(modifier) {
        BasicText(
            text = state.title,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp),
            style = TextStyle(color = AppTheme.current.colors.navBar.content.copy(alpha = titleAlpha), fontSize = 13.sp, fontFamily = AppTheme.current.typefaces.body),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        MenuItem(stringResource(R.string.nav_app_open), callbacks.onOpen)
        MenuItem(stringResource(R.string.nav_app_info), callbacks.onAppInfo)
        MenuItem(stringResource(R.string.nav_app_settings), callbacks.onAppSettings)
        MenuItem(stringResource(R.string.nav_app_force_stop), callbacks.onForceStop)
        MenuItem(stringResource(R.string.nav_app_uninstall), callbacks.onUninstall)
    }
}

private const val titleAlpha = 160 / 255f

@Preview
@Composable
private fun Preview() {
    AppTheme { AppMenuContent(MenuMockData.appMenu, MenuMockData.appCallbacks) }
}

@Preview
@Composable
private fun PreviewLongTitle() {
    AppTheme { AppMenuContent(MenuMockData.longAppMenu, MenuMockData.appCallbacks) }
}
