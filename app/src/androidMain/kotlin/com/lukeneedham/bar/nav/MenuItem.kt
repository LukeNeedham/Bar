package com.lukeneedham.bar.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * A row of a menu: [label], at least 160dp by 48dp. Pure UI: it only reports the tap, and the host gives it its haptic feedback.
 * Light on purpose, like [NavBarButton]: one touch handler and one semantics node, no `combinedClickable`, no indication.
 */
@Composable
internal fun MenuItem(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val currentOnClick by rememberUpdatedState(onClick)
    Box(
        modifier = modifier
            .widthIn(min = 160.dp)
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick(label = label) {
                    currentOnClick()
                    true
                }
            }
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicText(
            text = label,
            style = TextStyle(color = AppTheme.current.colors.navBar.content, fontSize = 16.sp, fontFamily = AppTheme.current.typefaces.body),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) { MenuItem(label = stringResource(R.string.nav_app_open), onClick = {}) }
    }
}
