package com.lukeneedham.bar.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicText
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * A key of the search panel. Pure UI: it only reports the tap, and the host gives it its haptic feedback.
 *
 * Light on purpose, like [NavBarButton], because the keyboard is typed on fast: one touch handler, one semantics node and one drawing step for
 * the [plate] and the pressed highlight (the pressed state is only read when drawing, so a press recomposes nothing). No `combinedClickable`,
 * no interaction source, no indication and no clip. [description] is for a key with no text of its own (an icon).
 */
@Composable
internal fun SearchKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    plate: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val onNavBar = AppTheme.current.colors.navBar.content
    var pressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    Box(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (description != null) contentDescription = description
                onClick(label = description) {
                    currentOnClick()
                    true
                }
            }
            .drawBehind {
                if (plate) drawRoundRect(onNavBar.copy(alpha = PlateAlpha), cornerRadius = CornerRadius(PlateRadius.toPx()))
                if (pressed) drawRoundRect(onNavBar.copy(alpha = PressedAlpha), cornerRadius = CornerRadius(PlateRadius.toPx()))
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressed = false
                        }
                    },
                    onTap = { currentOnClick() },
                )
            },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** The height of every key, the query box included, and the size of the square keys (close, app, spacebar and backspace). */
internal val SearchKeySize = 50.dp

private const val PlateAlpha = 0.235f
private const val PressedAlpha = 0.25f
private val PlateRadius = 8.dp

@Preview(widthDp = 50, heightDp = 50)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) {
            SearchKey(onClick = {}, modifier = Modifier.size(SearchKeySize), plate = true) {
                BasicText("q", style = TextStyle(color = AppTheme.current.colors.navBar.content, fontSize = 18.sp, fontFamily = FontFamily.Default))
            }
        }
    }
}
