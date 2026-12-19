package com.lukeneedham.bar.nav

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.VoiceSessionState

/**
 * The bar drawn over the system's navigation bar: the most recent apps other than the one on screen, from the left edge, and the
 * search button (the circle) on the right. While searching, the whole bar is one scrolling line of the matching apps instead.
 * Stateless: [state] in, [callbacks] out. It is black and white whatever the app theme, since it stands in for the system's bar.
 */
@Composable
fun NavBarContent(state: NavBarState, callbacks: NavBarCallbacks, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.nav_bar_background)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val results = state.results
        if (results == null) {
            Row(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.apps.forEach { app ->
                    AppButton(app, grayscale = true, marked = false, onClick = { callbacks.onApp(app) }, onLongPress = { callbacks.onAppLongPress(app, it) })
                }
            }
        } else {
            Row(
                modifier = Modifier.weight(1f).fillMaxHeight().horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                results.forEachIndexed { index, app ->
                    AppButton(
                        app,
                        grayscale = false,
                        marked = state.markFirst && index == 0,
                        onClick = { callbacks.onResult(app) },
                        onLongPress = { callbacks.onResultLongPress(app, it) },
                    )
                }
            }
        }
        if (state.callOngoing) {
            BarButton(onClick = callbacks.onCall, description = stringResource(R.string.nav_call)) {
                Image(painterResource(R.drawable.ic_nav_call), null, colorFilter = ColorFilter.tint(CallGreen), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
        val circleTint = if (state.voice == VoiceSessionState.Listening || state.voice == VoiceSessionState.Recording) Color.Red else Color.White
        BarButton(
            onClick = callbacks.onCircleTap,
            onLongPress = { callbacks.onCircleLongPress() },
            description = stringResource(R.string.nav_search),
            modifier = Modifier.alpha(if (state.voice == VoiceSessionState.Working) 0.5f else 1f),
        ) {
            Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(circleTint), modifier = Modifier.padding(10.dp).fillMaxSize())
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BarButton(
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    onLongPress: ((Int) -> Unit)? = null,
    plate: Boolean = false,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val left = remember { intArrayOf(0) }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = ButtonSize, minHeight = ButtonSize)
            .width(ButtonSize)
            .fillMaxHeight()
            .onGloballyPositioned { left[0] = it.positionInWindow().x.toInt() + windowLeft(view) }
            .clip(RoundedCornerShape(12.dp))
            .background(if (plate) Color.White.copy(alpha = 0.18f) else Color.Transparent)
            .background(if (pressed) Color.White.copy(alpha = 0.25f) else Color.Transparent, CircleShape)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = description,
                onClick = { Haptics.tap(view); onClick() },
                onLongClick = onLongPress?.let { { Haptics.longPress(view); it(left[0]) } },
            ),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun AppButton(app: RecentApps.App, grayscale: Boolean, marked: Boolean, onClick: () -> Unit, onLongPress: (Int) -> Unit) {
    val sizePx = with(LocalDensity.current) { 32.dp.roundToPx() }
    val icon = remember(app, sizePx) { app.icon.toImageBitmap(sizePx) }
    // Each image has its own colour filter, so one app's icon can never colour another's.
    val filter = if (grayscale) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    BarButton(onClick = onClick, onLongPress = onLongPress, description = app.label, plate = marked) {
        Image(icon, app.label, colorFilter = filter, modifier = Modifier.padding(8.dp).fillMaxSize())
    }
}

private fun windowLeft(view: android.view.View): Int {
    val location = IntArray(2)
    view.getLocationOnScreen(location)
    return location[0]
}

private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val copy = constantState?.newDrawable()?.mutate() ?: this
    copy.setBounds(0, 0, sizePx, sizePx)
    copy.draw(canvas)
    return bitmap.asImageBitmap()
}

/** The smallest touch target: 48dp by 48dp. */
private val ButtonSize = 48.dp
private val CallGreen = Color(76, 217, 100)

// ---- Previews ----

private fun sampleApp(label: String, color: Int) = RecentApps.App(
    packageName = "sample.$label",
    label = label,
    icon = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) },
)

private val sampleApps = listOf(
    sampleApp("Maps", 0xFF4CAF50.toInt()),
    sampleApp("Mail", 0xFFF44336.toInt()),
    sampleApp("Music", 0xFF2196F3.toInt()),
)

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun Preview() = AppTheme { NavBarContent(NavBarState(apps = sampleApps), NavBarCallbacks()) }

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewSearching() =
    AppTheme { NavBarContent(NavBarState(results = sampleApps.reversed(), markFirst = true), NavBarCallbacks()) }

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewVoice() =
    AppTheme { NavBarContent(NavBarState(apps = sampleApps, voice = VoiceSessionState.Listening, callOngoing = true), NavBarCallbacks()) }
