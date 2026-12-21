package com.lukeneedham.bar.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The menu of the long press on the circle: Command, Dictate and Tasks, on a [MenuCard]. Stateless, and it does not know where it is: the host places it over
 * the circle and closes it on a tap outside.
 */
@Composable
internal fun CircleMenuContent(callbacks: CircleMenuCallbacks, modifier: Modifier = Modifier) {
    MenuCard(modifier) {
        MenuItem(stringResource(R.string.nav_menu_command), callbacks.onCommand)
        MenuItem(stringResource(R.string.nav_menu_dictate), callbacks.onDictate)
        MenuItem(stringResource(R.string.nav_menu_tasks), callbacks.onTasks)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { CircleMenuContent(MenuMockData.circleCallbacks) }
}
