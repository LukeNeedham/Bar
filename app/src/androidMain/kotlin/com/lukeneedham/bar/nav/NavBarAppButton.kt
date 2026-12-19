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
 * The button of one app on the bar. [grayscale] draws the icon in grey scale, as the default bar does, and the search results keep their
 * colours; [marked] puts it on the lighter plate of the best match. Nothing animates: this is drawn for every app of a long list.
 */
@Composable
internal fun NavBarAppButton(
    app: NavBarApp,
    grayscale: Boolean,
    marked: Boolean,
    onClick: () -> Unit,
    onLongPress: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavBarButton(onClick = onClick, onLongPress = onLongPress, description = app.label, plate = marked, modifier = modifier) {
        Image(app.icon, app.label, colorFilter = if (grayscale) GrayScale else null, modifier = Modifier.padding(8.dp).fillMaxSize())
    }
}

/** One filter for every icon: a colour filter is not state of an image, so sharing it cannot colour one app's icon with another's. */
private val GrayScale = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.navBar)) {
            NavBarAppButton(NavBarMockData.maps, grayscale = true, marked = false, onClick = {}, onLongPress = {})
        }
    }
}

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun PreviewColour() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.navBar)) {
            NavBarAppButton(NavBarMockData.maps, grayscale = false, marked = true, onClick = {}, onLongPress = {})
        }
    }
}
