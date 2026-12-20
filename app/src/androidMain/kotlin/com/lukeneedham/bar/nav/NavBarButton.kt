package com.lukeneedham.bar.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * A touch target of the bar: 48dp wide and as high as the bar, with a light circle while pressed. A long press hands [onLongPress] the
 * left edge of the button in its window, in px, which the menu it opens lines up with. [plate] puts it on a lighter plate.
 * Pure UI: it knows nothing of views, windows or haptics. Whoever hosts it turns these callbacks into feedback and screen positions.
 *
 * Made light on purpose, because a long list of these is scrolled and each one is composed as it comes into view: one touch handler, one
 * drawing step for the plate and the pressed circle (the pressed state is only read when drawing, so a press recomposes nothing), no
 * indication, no interaction source and no clip. The window position is only worked out when it is asked for, at a long press.
 */
@Composable
internal fun NavBarButton(
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    onLongPress: ((Int) -> Unit)? = null,
    plate: Boolean = false,
    content: @Composable () -> Unit,
) {
    val onNavBar = AppTheme.current.colors.navBar.content
    val placed = remember { arrayOfNulls<LayoutCoordinates>(1) }
    var pressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    fun leftInWindow() = placed[0]?.takeIf { it.isAttached }?.positionInWindow()?.x?.toInt() ?: 0
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = ButtonSize, minHeight = ButtonSize)
            .width(ButtonSize)
            .fillMaxHeight()
            .onGloballyPositioned { placed[0] = it }
            .semantics {
                role = Role.Button
                contentDescription = description
                onClick(label = description) {
                    currentOnClick()
                    true
                }
                if (onLongPress != null) {
                    onLongClick(label = description) {
                        currentOnLongPress?.invoke(leftInWindow())
                        true
                    }
                }
            }
            .drawBehind {
                if (plate) drawRoundRect(onNavBar.copy(alpha = PlateAlpha), cornerRadius = CornerRadius(PlateRadius.toPx()))
                if (pressed) drawCircle(onNavBar.copy(alpha = PressedAlpha))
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
                    onLongPress = { currentOnLongPress?.invoke(leftInWindow()) },
                    onTap = { currentOnClick() },
                )
            },
        contentAlignment = Alignment.Center,
    ) { content() }
}

private const val PlateAlpha = 0.18f
private const val PressedAlpha = 0.25f
private val PlateRadius = 12.dp

/** The smallest touch target: 48dp by 48dp. */
private val ButtonSize = 48.dp

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) {
            NavBarButton(onClick = {}, description = "Search") {
                Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(AppTheme.current.colors.navBar.content), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
    }
}

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun PreviewPlate() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) {
            NavBarButton(onClick = {}, description = "Search", plate = true) {
                Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(AppTheme.current.colors.navBar.content), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
    }
}
