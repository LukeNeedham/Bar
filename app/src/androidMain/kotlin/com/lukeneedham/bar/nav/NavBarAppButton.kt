package com.lukeneedham.bar.nav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The button of one app on the bar. [grayscale] draws the icon in grey scale, as the default bar does, and the search results keep their
 * colours; changing it fades the colour in or out. [marked] puts it on the lighter plate of the best match. [slidesIn] makes it slide in
 * from the right when it first shows, as an app does that comes with the search.
 */
@Composable
internal fun NavBarAppButton(
    app: NavBarApp,
    grayscale: Boolean,
    marked: Boolean,
    onClick: () -> Unit,
    onLongPress: (Int) -> Unit,
    modifier: Modifier = Modifier,
    slidesIn: Boolean = false,
) {
    val saturation by animateFloatAsState(if (grayscale) 0f else 1f, tween(ColourMs), label = "saturation")
    // Only an app that slides in has an animation at all: a list of many apps being scrolled pays for nothing it does not use.
    val slide = remember { if (slidesIn) Animatable(1f) else null }
    if (slide != null) LaunchedEffect(Unit) { slide.animateTo(0f, tween(SlideMs, easing = FastOutSlowInEasing)) }
    val slideDistance = with(LocalDensity.current) { SlideDistance.toPx() }
    // Each image has its own colour filter, so one app's icon can never colour another's.
    val filter = if (saturation >= 1f) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(saturation) })
    NavBarButton(
        onClick = onClick,
        onLongPress = onLongPress,
        description = app.label,
        plate = marked,
        modifier = if (slide == null) modifier else modifier.graphicsLayer { translationX = slide.value * slideDistance },
    ) {
        Image(app.icon, app.label, colorFilter = filter, modifier = Modifier.padding(8.dp).fillMaxSize())
    }
}

private const val ColourMs = 300
private const val SlideMs = 300
private val SlideDistance = 96.dp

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
