package com.lukeneedham.bar.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme

/** The card both menus are drawn on: black like the bar, with rounded corners and a thin white outline. Pure UI; the host places it. */
@Composable
internal fun MenuCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .background(theme.navBar, shape)
            .border(1.dp, theme.onNavBar.copy(alpha = OutlineAlpha), shape)
            .padding(4.dp),
        content = content,
    )
}

private const val OutlineAlpha = 80 / 255f

@Preview
@Composable
private fun Preview() {
    AppTheme {
        MenuCard {
            MenuItem(label = "Speak", onClick = {})
            MenuItem(label = "Tasks", onClick = {})
        }
    }
}
