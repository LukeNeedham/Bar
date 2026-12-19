package com.lukeneedham.bar.nav

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * A touch target of the bar: 48dp wide and as high as the bar, with a light circle while pressed. A long press hands [onLongPress] the
 * left edge of the button in its window, in px, which the menu it opens lines up with. [plate] puts it on a lighter plate.
 * Pure UI: it knows nothing of views, windows or haptics. Whoever hosts it turns these callbacks into feedback and screen positions.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun NavBarButton(
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    onLongPress: ((Int) -> Unit)? = null,
    plate: Boolean = false,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val onNavBar = AppTheme.current.onNavBar
    val plateColour by animateColorAsState(if (plate) onNavBar.copy(alpha = 0.18f) else Color.Transparent, label = "plate")
    val left = remember { intArrayOf(0) }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = ButtonSize, minHeight = ButtonSize)
            .width(ButtonSize)
            .fillMaxHeight()
            .onGloballyPositioned { left[0] = it.positionInWindow().x.toInt() }
            .clip(RoundedCornerShape(12.dp))
            .background(plateColour)
            .background(if (pressed) onNavBar.copy(alpha = 0.25f) else Color.Transparent, CircleShape)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = description,
                onClick = onClick,
                onLongClick = onLongPress?.let { { it(left[0]) } },
            ),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** The smallest touch target: 48dp by 48dp. */
private val ButtonSize = 48.dp

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.navBar)) {
            NavBarButton(onClick = {}, description = "Search") {
                Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(AppTheme.current.onNavBar), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
    }
}

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun PreviewPlate() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.navBar)) {
            NavBarButton(onClick = {}, description = "Search", plate = true) {
                Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(AppTheme.current.onNavBar), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
    }
}
