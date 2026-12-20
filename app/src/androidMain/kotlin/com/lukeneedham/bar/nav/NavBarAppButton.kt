package com.lukeneedham.bar.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The button of one app on the bar. [saturation] is how much colour the icon has: 0 is grey scale, as the default bar draws it, and 1 keeps the
 * colours, as the search results do; between is the opening of the search. [marked] puts it on the lighter plate of the best match.
 * Nothing animates here: this is drawn for every app of a long list.
 */
@Composable
internal fun NavBarAppButton(
    app: NavBarApp,
    saturation: Float,
    marked: Boolean,
    onClick: () -> Unit,
    onLongPress: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filter = when {
        saturation <= 0f -> GrayScale
        saturation >= 1f -> null
        else -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(saturation) })
    }
    NavBarButton(onClick = onClick, onLongPress = onLongPress, description = app.label, plate = marked, modifier = modifier) {
        Image(app.icon, app.label, colorFilter = filter, modifier = Modifier.padding(8.dp).fillMaxSize())
    }
}

/** One filter for every grey icon: a colour filter is not state of an image, so sharing it cannot colour one app's icon with another's. */
private val GrayScale = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) {
            NavBarAppButton(NavBarMockData.maps, saturation = 0f, marked = false, onClick = {}, onLongPress = {})
        }
    }
}

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun PreviewColour() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) {
            NavBarAppButton(NavBarMockData.maps, saturation = 1f, marked = true, onClick = {}, onLongPress = {})
        }
    }
}
