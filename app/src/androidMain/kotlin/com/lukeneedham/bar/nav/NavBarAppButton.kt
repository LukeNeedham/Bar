package com.lukeneedham.bar.nav

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The button of one app on the bar. [grayscale] draws the icon in grey scale, as the default bar does, and the search results keep their
 * colours; [marked] puts it on the lighter plate of the best match.
 */
@Composable
internal fun NavBarAppButton(
    app: RecentApps.App,
    grayscale: Boolean,
    marked: Boolean,
    onClick: () -> Unit,
    onLongPress: (Int) -> Unit,
) {
    val sizePx = with(LocalDensity.current) { 32.dp.roundToPx() }
    val icon = remember(app, sizePx) { app.icon.toImageBitmap(sizePx) }
    // Each image has its own colour filter, so one app's icon can never colour another's.
    val filter = if (grayscale) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    NavBarButton(onClick = onClick, onLongPress = onLongPress, description = app.label, plate = marked) {
        Image(icon, app.label, colorFilter = filter, modifier = Modifier.padding(8.dp).fillMaxSize())
    }
}

private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val copy = constantState?.newDrawable()?.mutate() ?: this
    copy.setBounds(0, 0, sizePx, sizePx)
    copy.draw(canvas)
    return bitmap.asImageBitmap()
}

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(Color.Black)) {
            NavBarAppButton(NavBarMockData.maps, grayscale = true, marked = false, onClick = {}, onLongPress = {})
        }
    }
}

@Preview(widthDp = 48, heightDp = 48)
@Composable
private fun PreviewColour() {
    AppTheme {
        Box(Modifier.background(Color.Black)) {
            NavBarAppButton(NavBarMockData.maps, grayscale = false, marked = true, onClick = {}, onLongPress = {})
        }
    }
}
